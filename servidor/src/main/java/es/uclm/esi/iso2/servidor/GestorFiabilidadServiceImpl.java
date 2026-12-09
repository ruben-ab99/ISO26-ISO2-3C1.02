package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.fiabilidad.EstadoComponenteDTO;
import es.uclm.sescam.contratos.fiabilidad.IGestorFiabilidadService;
import es.uclm.sescam.contratos.roles.IGestorRolesService;
import es.uclm.sescam.contratos.roles.Rol;
import es.uclm.sescam.contratos.security.IAuditService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public class GestorFiabilidadServiceImpl implements IGestorFiabilidadService {

    private static final Set<String> COMPONENTES_CRITICOS = Set.of(
            "CITACION", "AGENDAS", "PACS_DICOM", "NOTIFICACIONES", "AUDITORIA"
    );
    private static final int UMBRAL_CIRCUITO_ABIERTO = 3;

    private final Map<String, EstadoComponenteDTO> estados = new LinkedHashMap<>();
    private final IGestorRolesService gestorRoles;
    private final IAuditService auditService;

    public GestorFiabilidadServiceImpl() {
        this(new GestorRolesServiceImpl(), new AuditServiceImpl());
    }

    public GestorFiabilidadServiceImpl(IGestorRolesService gestorRoles, IAuditService auditService) {
        if (gestorRoles == null || auditService == null) {
            throw new IllegalArgumentException("Los servicios de roles y auditoría son obligatorios");
        }
        this.gestorRoles = gestorRoles;
        this.auditService = auditService;
        inicializarComponentes();
    }

    private void inicializarComponentes() {
        for (String comp : List.of("CITACION", "AGENDAS", "PACS_DICOM", "NOTIFICACIONES", "AUDITORIA")) {
            estados.put(comp, new EstadoComponenteDTO(
                    comp, "OPERATIVO", 0, "Servicio funcionando con normalidad", LocalDateTime.now()
            ));
        }
    }

    private String validarYNormalizarComponente(String componente) {
        if (componente == null || componente.isBlank()) {
            throw new IllegalArgumentException("El nombre del componente es obligatorio");
        }
        String normalizado = componente.trim().toUpperCase();
        if (!COMPONENTES_CRITICOS.contains(normalizado)) {
            throw new IllegalArgumentException("Componente no reconocido en el sistema: " + componente);
        }
        return normalizado;
    }

    private void verificarPermisoAdministrador(String tokenSSO, String accion) {
        if (tokenSSO == null || tokenSSO.isBlank() || !gestorRoles.tieneAcceso(tokenSSO, Rol.ADMINISTRADOR)) {
            auditService.registrarEvento(
                    tokenSSO != null && !tokenSSO.isBlank() ? tokenSSO.trim() : "DESCONOCIDO",
                    "FIABILIDAD_ACCESO_DENEGADO_" + accion,
                    false,
                    "127.0.0.1"
            );
            throw new SecurityException("Acceso denegado: se requiere rol ADMINISTRADOR");
        }
    }

    @Override
    public <T> T ejecutarConResiliencia(String componente, Supplier<T> operacionPrincipal,
                                        Supplier<T> operacionRespaldo, int maxReintentos) {
        String comp = validarYNormalizarComponente(componente);
        if (operacionPrincipal == null) {
            throw new IllegalArgumentException("La operación principal no puede ser nula");
        }
        if (maxReintentos < 0 || maxReintentos > 5) {
            throw new IllegalArgumentException("El número de reintentos debe estar entre 0 y 5");
        }

        EstadoComponenteDTO actual = estados.get(comp);

        if ("CAIDO".equals(actual.getEstado())) {
            if (operacionRespaldo != null) {
                auditService.registrarEvento("SISTEMA_RESILIENCIA", "FALLBACK_CIRCUITO_ABIERTO:" + comp, true, "127.0.0.1");
                return operacionRespaldo.get();
            }
            throw new IllegalStateException("El subsistema " + comp + " se encuentra CAIDO y no dispone de respaldo");
        }

        RuntimeException ultimoError = null;
        int intentosTotales = maxReintentos + 1;

        for (int intento = 1; intento <= intentosTotales; intento++) {
            try {
                T resultado = operacionPrincipal.get();
                if (actual.getFallosConsecutivos() > 0 || !"OPERATIVO".equals(actual.getEstado())) {
                    actual.setEstado("OPERATIVO");
                    actual.setFallosConsecutivos(0);
                    actual.setUltimoMensaje("Recuperado automáticamente en intento " + intento);
                    actual.setUltimaActualizacion(LocalDateTime.now());
                    auditService.registrarEvento("SISTEMA_RESILIENCIA", "AUTO_RECUPERACION:" + comp, true, "127.0.0.1");
                }
                return resultado;
            } catch (RuntimeException ex) {
                ultimoError = ex;
                int fallos = actual.getFallosConsecutivos() + 1;
                actual.setFallosConsecutivos(fallos);
                actual.setUltimoMensaje("Fallo intento " + intento + ": " + ex.getMessage());
                actual.setUltimaActualizacion(LocalDateTime.now());

                if (fallos >= UMBRAL_CIRCUITO_ABIERTO) {
                    actual.setEstado("CAIDO");
                    auditService.registrarEvento("SISTEMA_RESILIENCIA", "CIRCUITO_ABIERTO_CAIDA:" + comp, false, "127.0.0.1");
                    break;
                } else {
                    actual.setEstado("DEGRADADO");
                }
            }
        }

        if (operacionRespaldo != null) {
            auditService.registrarEvento("SISTEMA_RESILIENCIA", "FALLBACK_ACTIVADO:" + comp, true, "127.0.0.1");
            return operacionRespaldo.get();
        }

        throw new IllegalStateException("Fallo definitivo en subsistema " + comp + " tras " + intentosTotales + " intentos", ultimoError);
    }

    @Override
    public void registrarCaidaComponente(String componente, String motivoFallo, String tokenSSO) {
        verificarPermisoAdministrador(tokenSSO, "REGISTRAR_CAIDA");
        String comp = validarYNormalizarComponente(componente);
        if (motivoFallo == null || motivoFallo.isBlank()) {
            throw new IllegalArgumentException("El motivo del fallo es obligatorio");
        }

        EstadoComponenteDTO actual = estados.get(comp);
        actual.setEstado("CAIDO");
        actual.setFallosConsecutivos(UMBRAL_CIRCUITO_ABIERTO);
        actual.setUltimoMensaje(motivoFallo.trim());
        actual.setUltimaActualizacion(LocalDateTime.now());

        auditService.registrarEvento(tokenSSO.trim(), "CAIDA_FORZADA_COMPONENTE:" + comp, false, "127.0.0.1");
    }

    @Override
    public EstadoComponenteDTO recuperarComponente(String componente, String tokenSSO) {
        verificarPermisoAdministrador(tokenSSO, "RECUPERAR_COMPONENTE");
        String comp = validarYNormalizarComponente(componente);

        EstadoComponenteDTO actual = estados.get(comp);
        actual.setEstado("OPERATIVO");
        actual.setFallosConsecutivos(0);
        actual.setUltimoMensaje("Subsistema restablecido y verificado por administrador");
        actual.setUltimaActualizacion(LocalDateTime.now());

        auditService.registrarEvento(tokenSSO.trim(), "RECUPERACION_COMPONENTE:" + comp, true, "127.0.0.1");
        return actual;
    }

    @Override
    public EstadoComponenteDTO consultarEstadoComponente(String componente) {
        String comp = validarYNormalizarComponente(componente);
        return estados.get(comp);
    }

    @Override
    public List<EstadoComponenteDTO> listarEstadoGlobalSistema() {
        return new ArrayList<>(estados.values());
    }

    @Override
    public double calcularDisponibilidadSistemaPorcentaje() {
        if (estados.isEmpty()) {
            return 0.0;
        }
        double puntos = 0.0;
        for (EstadoComponenteDTO dto : estados.values()) {
            if ("OPERATIVO".equals(dto.getEstado())) {
                puntos += 1.0;
            } else if ("DEGRADADO".equals(dto.getEstado())) {
                puntos += 0.5;
            }
        }
        return (puntos / estados.size()) * 100.0;
    }
}