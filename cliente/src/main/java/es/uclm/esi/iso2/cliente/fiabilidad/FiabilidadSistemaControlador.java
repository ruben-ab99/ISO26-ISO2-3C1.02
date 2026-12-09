package es.uclm.esi.iso2.cliente.fiabilidad;

import es.uclm.sescam.contratos.fiabilidad.EstadoComponenteDTO;
import es.uclm.sescam.contratos.fiabilidad.IGestorFiabilidadService;

import java.util.List;

public class FiabilidadSistemaControlador {

    private final IGestorFiabilidadService gestorFiabilidad;
    private final String tokenSesionAdmin;

    public FiabilidadSistemaControlador(IGestorFiabilidadService gestorFiabilidad, String tokenSesionAdmin) {
        if (gestorFiabilidad == null) {
            throw new IllegalArgumentException("El servicio de fiabilidad es obligatorio");
        }
        if (tokenSesionAdmin == null || tokenSesionAdmin.isBlank()) {
            throw new IllegalArgumentException("El token de sesión del administrador es obligatorio");
        }
        this.gestorFiabilidad = gestorFiabilidad;
        this.tokenSesionAdmin = tokenSesionAdmin.trim();
    }

    public List<EstadoComponenteDTO> obtenerPanelEstadoSistema() {
        return gestorFiabilidad.listarEstadoGlobalSistema();
    }

    public double obtenerPorcentajeDisponibilidad() {
        return gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje();
    }

    public void simularCaidaSubsistema(String componente, String motivo) {
        gestorFiabilidad.registrarCaidaComponente(componente, motivo, tokenSesionAdmin);
    }

    public EstadoComponenteDTO ejecutarRecuperacionSubsistema(String componente) {
        return gestorFiabilidad.recuperarComponente(componente, tokenSesionAdmin);
    }

    public String generarInformeFiabilidad() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== ESTADO DE FIABILIDAD DEL SISTEMA (Disponibilidad: %.1f%%) ===%n",
                obtenerPorcentajeDisponibilidad()));
        for (EstadoComponenteDTO dto : obtenerPanelEstadoSistema()) {
            sb.append(String.format("- %s: [%s] (Fallos: %d) -> %s%n",
                    dto.getComponente(),
                    dto.getEstado(),
                    dto.getFallosConsecutivos(),
                    dto.getUltimoMensaje()));
        }
        return sb.toString();
    }
}