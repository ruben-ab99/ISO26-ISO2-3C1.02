package es.uclm.esi.iso2.cliente.medico;

import es.uclm.sescam.contratos.analitica.EstadisticasSolicitudesDTO;
import es.uclm.sescam.contratos.analitica.IEstadisticasSolicitudesService;
import es.uclm.sescam.contratos.informes.EstudioImagenDTO;
import es.uclm.sescam.contratos.informes.IInformesImagenesService;
import es.uclm.sescam.contratos.informes.IRegistroPruebaService;
import es.uclm.sescam.contratos.informes.InformeDTO;
import es.uclm.sescam.contratos.informes.RegistroPruebaDTO;
import es.uclm.sescam.contratos.prescripciones.IPrescripcionSeguimientoService;
import es.uclm.sescam.contratos.prescripciones.ISolicitudPruebaService;
import es.uclm.sescam.contratos.prescripciones.PrescripcionSeguimientoDTO;
import es.uclm.sescam.contratos.prescripciones.SolicitudPruebaDTO;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class MedicoClinicoControladorTest {

    @Test
    void delegaEnLosServiciosClinicos() {
        ISolicitudPruebaService sol = new ISolicitudPruebaService() {
            @Override public SolicitudPruebaDTO crearSolicitudPrueba(String p, String m, String c, int pr, String j) {
                return new SolicitudPruebaDTO("SOL-1", p, m, c, "TAC", pr, "URGENTE", j, "PENDIENTE", null, LocalDateTime.now());
            }
            @Override public SolicitudPruebaDTO consultarSolicitud(String id) { return new SolicitudPruebaDTO(); }
            @Override public List<SolicitudPruebaDTO> listarSolicitudesPaciente(String p) { return List.of(new SolicitudPruebaDTO()); }
            @Override public SolicitudPruebaDTO cancelarSolicitud(String id, String m) { return new SolicitudPruebaDTO(); }
        };
        IPrescripcionSeguimientoService seg = new IPrescripcionSeguimientoService() {
            @Override public PrescripcionSeguimientoDTO prescribirSeguimiento(String p, String m, String c, int per, int rev, LocalDate f, String ind) {
                return new PrescripcionSeguimientoDTO();
            }
            @Override public PrescripcionSeguimientoDTO consultarSeguimiento(String id) { return new PrescripcionSeguimientoDTO(); }
            @Override public List<PrescripcionSeguimientoDTO> listarSeguimientosPaciente(String p) { return List.of(); }
            @Override public PrescripcionSeguimientoDTO cancelarSeguimiento(String id, String m) { return new PrescripcionSeguimientoDTO(); }
        };
        IInformesImagenesService inf = new IInformesImagenesService() {
            @Override public InformeDTO crearInforme(String s, String p, String m, String c) {
                return new InformeDTO("INF-1", s, p, m, c, LocalDateTime.now(), List.of());
            }
            @Override public InformeDTO consultarInforme(String i, String u) { return new InformeDTO(); }
            @Override public List<EstudioImagenDTO> listarEstudiosPaciente(String p) { return List.of(); }
        };
        IRegistroPruebaService reg = new IRegistroPruebaService() {
            @Override public RegistroPruebaDTO registrarRealizacionPrueba(String c, String p, String m, String t, String o, String i) {
                return new RegistroPruebaDTO("REG-1", c, p, m, t, o, i, true, LocalDateTime.now());
            }
            @Override public RegistroPruebaDTO consultarRegistroPrueba(String r) { return new RegistroPruebaDTO(); }
            @Override public List<RegistroPruebaDTO> listarRegistrosPaciente(String p) { return List.of(); }
        };
        IEstadisticasSolicitudesService statsMed = (m, d, h, t) ->
                new EstadisticasSolicitudesDTO(m, d, h, 3, 3, 0, 2, 1, 1.5, 2.0, Map.of(), Map.of(), 1, 1, 1, 100.0);

        MedicoClinicoControlador medCtrl = new MedicoClinicoControlador(sol, seg, inf, reg, statsMed, "MED-01", "tok");
        assertEquals("SOL-1", medCtrl.solicitarPruebaDiagnostica("PAC-01", "TAC", 1, "Urgente").getSolicitudId());
        assertEquals(1, medCtrl.consultarSolicitudesPaciente("PAC-01").size());
        assertNotNull(medCtrl.prescribirSeguimientoPeriodico("PAC-01", "TAC", 90, 2, LocalDate.now(), "Control"));
        assertEquals("INF-1", medCtrl.redactarInformeRadiologico("SOL-1", "PAC-01", "Normal").getId());
        assertTrue(medCtrl.consultarEstudiosImagenPaciente("PAC-01").isEmpty());
        assertEquals("REG-1", medCtrl.registrarRealizacionPrueba("CIT-1", "PAC-01", "TAC", "OK", "").getRegistroId());
        assertEquals(3, medCtrl.consultarMisEstadisticas(LocalDate.now().minusDays(7), LocalDate.now()).getTotalSolicitudes());
        assertThrows(IllegalArgumentException.class, () -> new MedicoClinicoControlador(null, seg, inf, reg, statsMed, "MED-01", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new MedicoClinicoControlador(sol, seg, inf, reg, statsMed, "", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new MedicoClinicoControlador(sol, seg, inf, reg, statsMed, "MED-01", ""));
    }
}