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
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PortalPacienteServiciosControladorTest {

    @Test
    void delegaEnTodosLosServiciosDelPortalPaciente() {
        INotificacionesService notif = new INotificacionesService() {
            @Override public NotificacionDTO enviarNotificacion(String p, String t, String ti, String m, String r) { return new NotificacionDTO(); }
            @Override public List<NotificacionDTO> listarNotificacionesPaciente(String p) {
                return List.of(new NotificacionDTO("NOT-1", p, "CITA", "Aviso", "Mensaje", "CIT-1", false, LocalDateTime.now()));
            }
            @Override public NotificacionDTO marcarComoLeida(String id, String p) {
                return new NotificacionDTO(id, p, "CITA", "Aviso", "Mensaje", "CIT-1", true, LocalDateTime.now());
            }
        };
        IHistorialPruebasService hist = new IHistorialPruebasService() {
            @Override public List<HistorialPruebaDTO> consultarHistorial(String p) {
                return List.of(new HistorialPruebaDTO("REG-1", p, "MED-1", "RX", LocalDateTime.now(), "", false));
            }
            @Override public List<HistorialPruebaDTO> consultarHistorialPorTipo(String p, String t) { return consultarHistorial(p); }
            @Override public List<HistorialPruebaDTO> consultarHistorialPorFechas(String p, LocalDate d, LocalDate h) { return consultarHistorial(p); }
            @Override public HistorialPruebaDTO consultarDetallePrueba(String r, String p) { return new HistorialPruebaDTO(); }
        };
        IComunicacionPacienteService com = new IComunicacionPacienteService() {
            @Override public IncidenciaPacienteDTO registrarIncidencia(String p, String r, String c, String d) {
                return new IncidenciaPacienteDTO("INC-1", p, r, c, d, "ABIERTA", LocalDateTime.now());
            }
            @Override public List<IncidenciaPacienteDTO> listarMisIncidencias(String p) { return List.of(); }
            @Override public EncuestaSatisfaccionDTO responderEncuesta(String p, String c, int g, int a, String com) {
                return new EncuestaSatisfaccionDTO("ENC-1", p, c, g, a, com, LocalDateTime.now());
            }
            @Override public List<EncuestaSatisfaccionDTO> listarMisEncuestas(String p) { return List.of(); }
        };
        IPrescripcionSeguimientoService seg = new IPrescripcionSeguimientoService() {
            @Override public PrescripcionSeguimientoDTO prescribirSeguimiento(String p, String m, String c, int per, int rev, LocalDate f, String ind) { return new PrescripcionSeguimientoDTO(); }
            @Override public PrescripcionSeguimientoDTO consultarSeguimiento(String id) { return new PrescripcionSeguimientoDTO(); }
            @Override public List<PrescripcionSeguimientoDTO> listarSeguimientosPaciente(String p) { return List.of(new PrescripcionSeguimientoDTO()); }
            @Override public PrescripcionSeguimientoDTO cancelarSeguimiento(String id, String m) { return new PrescripcionSeguimientoDTO(); }
        };
        ICatalogoPruebasService cat = new ICatalogoPruebasService() {
            @Override public List<TipoPruebaDTO> listarCatalogoPruebas() {
                return List.of(new TipoPruebaDTO("RX-1", "Torax", "RX", "Sala 1", 15, "", false, false, "", true));
            }
            @Override public TipoPruebaDTO consultarDetallePrueba(String c) { return listarCatalogoPruebas().get(0); }
            @Override public List<TipoPruebaDTO> filtrarPorModalidad(String m) { return listarCatalogoPruebas(); }
        };

        PortalPacienteServiciosControlador ctrl = new PortalPacienteServiciosControlador(notif, hist, com, seg, cat, "PAC-01");

        assertEquals(1, ctrl.consultarNotificaciones().size());
        assertTrue(ctrl.marcarNotificacionLeida("NOT-1").isLeida());
        assertEquals(1, ctrl.consultarHistorialCompleto().size());
        assertEquals(1, ctrl.filtrarHistorialPorTipo("RX").size());
        assertEquals(1, ctrl.filtrarHistorialPorFechas(LocalDate.now().minusDays(1), LocalDate.now()).size());
        assertEquals("INC-1", ctrl.comunicarIncidencia("CIT-1", "CITA", "Retraso").getIncidenciaId());
        assertTrue(ctrl.consultarMisIncidencias().isEmpty());
        assertEquals("ENC-1", ctrl.enviarEncuestaSatisfaccion("CIT-1", 5, 5, "Genial").getEncuestaId());
        assertEquals(1, ctrl.consultarMisSeguimientos().size());
        assertEquals(1, ctrl.consultarCatalogoActivo().size());
        assertThrows(IllegalArgumentException.class, () ->
                new PortalPacienteServiciosControlador(null, hist, com, seg, cat, "PAC-01"));
        assertThrows(IllegalArgumentException.class, () ->
                new PortalPacienteServiciosControlador(notif, hist, com, seg, cat, " "));
    }
}