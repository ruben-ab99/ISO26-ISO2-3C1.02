package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.portabilidad.IGestorPortabilidadService;
import es.uclm.sescam.contratos.portabilidad.Plataforma;
import es.uclm.sescam.contratos.portabilidad.ResultadoPortabilidadDTO;
import es.uclm.sescam.contratos.roles.Rol;
import es.uclm.sescam.contratos.security.IAuditService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

public class GestorPortabilidadServiceImpl implements IGestorPortabilidadService {

    // Casos de uso de cada actor (Wiki: Requisitos y casos de uso). CU-22 (SSO) es común a todos.
    private static final Map<Rol, List<String>> CASOS_USO_POR_ACTOR = new EnumMap<>(Rol.class);

    static {
        CASOS_USO_POR_ACTOR.put(Rol.PACIENTE,
                List.of("CU-01", "CU-02", "CU-03", "CU-04", "CU-05", "CU-22"));
        CASOS_USO_POR_ACTOR.put(Rol.MEDICO,
                List.of("CU-06", "CU-07", "CU-08", "CU-09", "CU-10", "CU-11", "CU-22", "CU-23", "CU-24"));
        CASOS_USO_POR_ACTOR.put(Rol.ADMISION,
                List.of("CU-12", "CU-13", "CU-14", "CU-15", "CU-16", "CU-22"));
        CASOS_USO_POR_ACTOR.put(Rol.ADMINISTRADOR,
                List.of("CU-17", "CU-18", "CU-19", "CU-20", "CU-21", "CU-22", "CU-24"));
    }

    private final List<ResultadoPortabilidadDTO> historialResultados = Collections.synchronizedList(new ArrayList<>());
    private final Supplier<String> proveedorSistemaOperativo;
    private final IAuditService auditService;

    public GestorPortabilidadServiceImpl() {
        this(() -> System.getProperty("os.name"), new AuditServiceImpl());
    }

    // Inyección de dependencias por constructor (ADR-012): el SO se inyecta para poder probar cualquier plataforma
    public GestorPortabilidadServiceImpl(Supplier<String> proveedorSistemaOperativo, IAuditService auditService) {
        if (proveedorSistemaOperativo == null) {
            throw new IllegalArgumentException("El proveedor del sistema operativo es obligatorio");
        }
        if (auditService == null) {
            throw new IllegalArgumentException("El servicio de auditoría es obligatorio");
        }
        this.proveedorSistemaOperativo = proveedorSistemaOperativo;
        this.auditService = auditService;
    }

    @Override
    public Plataforma detectarPlataformaActual() {
        return resolverPlataformaEscritorio(proveedorSistemaOperativo.get());
    }

    @Override
    public Plataforma resolverPlataformaEscritorio(String nombreSistemaOperativo) {
        if (nombreSistemaOperativo == null || nombreSistemaOperativo.isBlank()) {
            throw new IllegalArgumentException("El nombre del sistema operativo es obligatorio");
        }
        String so = nombreSistemaOperativo.trim().toLowerCase(Locale.ROOT);
        // macOS se comprueba antes que Windows porque "darwin" contiene "win"
        if (so.contains("mac") || so.contains("darwin")) {
            return Plataforma.ESCRITORIO_MAC;
        }
        if (so.contains("win")) {
            return Plataforma.ESCRITORIO_WINDOWS;
        }
        if (so.contains("linux") || so.contains("nux")) {
            return Plataforma.ESCRITORIO_LINUX;
        }
        throw new IllegalStateException("Plataforma no soportada: " + nombreSistemaOperativo);
    }

    @Override
    public List<Plataforma> listarPlataformasSoportadas() {
        return Arrays.asList(Plataforma.values());
    }

    @Override
    public ResultadoPortabilidadDTO verificarCasoUso(String casoUso, Rol actor, Plataforma plataforma) {
        if (casoUso == null || casoUso.isBlank()) {
            throw new IllegalArgumentException("El caso de uso es obligatorio");
        }
        if (actor == null || actor == Rol.SIN_ROL) {
            throw new IllegalArgumentException("El actor debe tener un rol válido");
        }
        if (plataforma == null) {
            throw new IllegalArgumentException("La plataforma es obligatoria");
        }

        String cuLimpio = casoUso.trim().toUpperCase(Locale.ROOT);
        boolean perteneceAlActor = CASOS_USO_POR_ACTOR.get(actor).contains(cuLimpio);

        String detalle = perteneceAlActor
                ? "Disponible en " + plataforma + " sobre el contrato único de servidor"
                : "El caso de uso " + cuLimpio + " no corresponde al actor " + actor;

        ResultadoPortabilidadDTO resultado = new ResultadoPortabilidadDTO(
                cuLimpio, actor, plataforma, perteneceAlActor, detalle, LocalDateTime.now());

        historialResultados.add(resultado);
        auditService.registrarEvento("SISTEMA",
                "VERIFICAR_PORTABILIDAD:" + cuLimpio + ":" + actor + ":" + plataforma,
                perteneceAlActor, "127.0.0.1");
        return resultado;
    }

    @Override
    public List<ResultadoPortabilidadDTO> ejecutarBateriaCompleta() {
        List<ResultadoPortabilidadDTO> resultados = new ArrayList<>();
        for (Map.Entry<Rol, List<String>> entrada : CASOS_USO_POR_ACTOR.entrySet()) {
            for (String casoUso : entrada.getValue()) {
                for (Plataforma plataforma : Plataforma.values()) {
                    resultados.add(verificarCasoUso(casoUso, entrada.getKey(), plataforma));
                }
            }
        }
        return resultados;
    }

    @Override
    public List<ResultadoPortabilidadDTO> consultarResultadosPortabilidad() {
        synchronized (historialResultados) {
            return new ArrayList<>(historialResultados);
        }
    }
}
