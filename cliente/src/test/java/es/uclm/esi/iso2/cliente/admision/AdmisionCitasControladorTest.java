package es.uclm.esi.iso2.cliente.admision;

import es.uclm.sescam.contratos.agendas.AgendaDiariaDTO;
import es.uclm.sescam.contratos.agendas.IGestorAgendasService;
import es.uclm.sescam.contratos.analitica.IInformesOperativosService;
import es.uclm.sescam.contratos.analitica.InformeOperativoDTO;
import es.uclm.sescam.contratos.citacion.CitaDTO;
import es.uclm.sescam.contratos.citacion.IGestionCitasService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdmisionCitasControladorTest {

    @Test
    void delegaEnLosServiciosDeAdmision() {
        IGestionCitasService citas = new IGestionCitasService() {
            @Override public CitaDTO programarCita(String p, String m, String c, LocalDate f, String fr) {
                return new CitaDTO("CIT-1", p, m, c, f, fr, "PROGRAMADA", null, LocalDateTime.now());
            }
            @Override public CitaDTO consultarCita(String id) { return new CitaDTO(); }
            @Override public List<CitaDTO> listarCitasPaciente(String p) { return List.of(); }
            @Override public CitaDTO reprogramarCita(String id, LocalDate f, String fr) {
                return new CitaDTO(id, "PAC-01", "MED-01", "RX", f, fr, "REPROGRAMADA", null, LocalDateTime.now());
            }
            @Override public CitaDTO cancelarCita(String id, String m) {
                return new CitaDTO(id, "PAC-01", "MED-01", "RX", LocalDate.now(), "09:00", "CANCELADA", m, LocalDateTime.now());
            }
        };
        IGestorAgendasService agendas = new IGestorAgendasService() {
            @Override public AgendaDiariaDTO configurarAgendaDiaria(String m, LocalDate f, LocalTime i, LocalTime fin, int d, String t) { return new AgendaDiariaDTO(); }
            @Override public AgendaDiariaDTO consultarAgendaMedico(String m, LocalDate f, String t) { return new AgendaDiariaDTO(); }
            @Override public boolean bloquearTramoAgenda(String a, LocalTime i, LocalTime fin, String m, String t) { return true; }
            @Override public boolean cerrarAgendaDiaria(String a, String t) { return true; }
        };
        IInformesOperativosService infOp = (d, h, u, t) -> new InformeOperativoDTO();

        AdmisionCitasControlador admCtrl = new AdmisionCitasControlador(citas, agendas, infOp, "ADM-01", "tok");
        assertNotNull(admCtrl.configurarAgendaMedico("MED-01", LocalDate.now(), LocalTime.of(8, 0), LocalTime.of(14, 0), 15));
        assertNotNull(admCtrl.consultarAgendaMedico("MED-01", LocalDate.now()));
        assertEquals("CIT-1", admCtrl.asignarCita("PAC-01", "MED-01", "RX", LocalDate.now(), "09:00").getCitaId());
        assertEquals("REPROGRAMADA", admCtrl.reprogramarCita("CIT-1", LocalDate.now().plusDays(1), "10:00").getEstado());
        assertEquals("CANCELADA", admCtrl.cancelarCita("CIT-1", "Paciente").getEstado());
        assertTrue(admCtrl.listarCitasDePaciente("PAC-01").isEmpty());
        assertNotNull(admCtrl.generarInformeOperativo(LocalDate.now().minusDays(7), LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> new AdmisionCitasControlador(null, agendas, infOp, "ADM-01", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new AdmisionCitasControlador(citas, agendas, infOp, "", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new AdmisionCitasControlador(citas, agendas, infOp, "ADM-01", ""));
    }
}