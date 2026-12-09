package es.uclm.esi.iso2.cliente.paciente;

import es.uclm.sescam.contratos.catalogo.ICatalogoPruebasService;
import es.uclm.sescam.contratos.catalogo.TipoPruebaDTO;
import es.uclm.sescam.contratos.citacion.INotificacionesService;
import es.uclm.sescam.contratos.citacion.NotificacionDTO;
import es.uclm.sescam.contratos.historial.HistorialPruebaDTO;
import es.uclm.sescam.contratos.historial.IHistorialPruebasService;
import es.uclm.sescam.contratos.portal.EncuestaSatisfaccionDTO;
import es.uclm.sescam.contratos.portal.IComunicacionPacienteService;
import es.uclm.sescam.contratos.portal.IncidenciaPacienteDTO;
import es.uclm.sescam.contratos.prescripciones.IPrescripcionSeguimientoService;
import es.uclm.sescam.contratos.prescripciones.PrescripcionSeguimientoDTO;

import java.time.LocalDate;
import java.util.List;

public class PortalPacienteServiciosControlador {

    private final INotificacionesService notificacionesService;
    private final IHistorialPruebasService historialService;
    private final IComunicacionPacienteService comunicacionService;
    private final IPrescripcionSeguimientoService seguimientoService;
    private final ICatalogoPruebasService catalogoService;
    private final String pacienteIdSesion;

    public PortalPacienteServiciosControlador(INotificacionesService notificacionesService,
                                              IHistorialPruebasService historialService,
                                              IComunicacionPacienteService comunicacionService,
                                              IPrescripcionSeguimientoService seguimientoService,
                                              ICatalogoPruebasService catalogoService,
                                              String pacienteIdSesion) {
        if (notificacionesService == null || historialService == null || comunicacionService == null
                || seguimientoService == null || catalogoService == null) {
            throw new IllegalArgumentException("Todos los servicios de contrato del portal paciente son obligatorios");
        }
        if (pacienteIdSesion == null || pacienteIdSesion.isBlank()) {
            throw new IllegalArgumentException("El identificador del paciente en sesión es obligatorio");
        }
        this.notificacionesService = notificacionesService;
        this.historialService = historialService;
        this.comunicacionService = comunicacionService;
        this.seguimientoService = seguimientoService;
        this.catalogoService = catalogoService;
        this.pacienteIdSesion = pacienteIdSesion.trim();
    }

    public List<NotificacionDTO> consultarNotificaciones() {
        return notificacionesService.listarNotificacionesPaciente(pacienteIdSesion);
    }

    public NotificacionDTO marcarNotificacionLeida(String notificacionId) {
        return notificacionesService.marcarComoLeida(notificacionId, pacienteIdSesion);
    }

    public List<HistorialPruebaDTO> consultarHistorialCompleto() {
        return historialService.consultarHistorial(pacienteIdSesion);
    }

    public List<HistorialPruebaDTO> filtrarHistorialPorTipo(String tipoPrueba) {
        return historialService.consultarHistorialPorTipo(pacienteIdSesion, tipoPrueba);
    }

    public List<HistorialPruebaDTO> filtrarHistorialPorFechas(LocalDate desde, LocalDate hasta) {
        return historialService.consultarHistorialPorFechas(pacienteIdSesion, desde, hasta);
    }

    public IncidenciaPacienteDTO comunicarIncidencia(String referenciaId, String categoria, String descripcion) {
        return comunicacionService.registrarIncidencia(pacienteIdSesion, referenciaId, categoria, descripcion);
    }

    public List<IncidenciaPacienteDTO> consultarMisIncidencias() {
        return comunicacionService.listarMisIncidencias(pacienteIdSesion);
    }

    public EncuestaSatisfaccionDTO enviarEncuestaSatisfaccion(String citaId, int global, int atencion, String comentarios) {
        return comunicacionService.responderEncuesta(pacienteIdSesion, citaId, global, atencion, comentarios);
    }

    public List<PrescripcionSeguimientoDTO> consultarMisSeguimientos() {
        return seguimientoService.listarSeguimientosPaciente(pacienteIdSesion);
    }

    public List<TipoPruebaDTO> consultarCatalogoActivo() {
        return catalogoService.listarCatalogoPruebas();
    }
}