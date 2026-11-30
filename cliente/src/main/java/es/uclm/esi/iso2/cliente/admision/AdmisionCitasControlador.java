package es.uclm.esi.iso2.cliente.admision;

import es.uclm.sescam.contratos.agendas.AgendaDiariaDTO;
import es.uclm.sescam.contratos.agendas.IGestorAgendasService;
import es.uclm.sescam.contratos.analitica.IInformesOperativosService;
import es.uclm.sescam.contratos.analitica.InformeOperativoDTO;
import es.uclm.sescam.contratos.citacion.CitaDTO;
import es.uclm.sescam.contratos.citacion.IGestionCitasService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AdmisionCitasControlador {

    private final IGestionCitasService gestionCitasService;
    private final IGestorAgendasService gestorAgendasService;
    private final IInformesOperativosService informesOperativosService;
    private final String usuarioAdmisionId;
    private final String tokenSesion;

    public AdmisionCitasControlador(IGestionCitasService gestionCitasService,
                                    IGestorAgendasService gestorAgendasService,
                                    IInformesOperativosService informesOperativosService,
                                    String usuarioAdmisionId,
                                    String tokenSesion) {
        if (gestionCitasService == null || gestorAgendasService == null || informesOperativosService == null) {
            throw new IllegalArgumentException("Todos los servicios de admisión son obligatorios");
        }
        if (usuarioAdmisionId == null || usuarioAdmisionId.isBlank()) {
            throw new IllegalArgumentException("El identificador del administrativo es obligatorio");
        }
        if (tokenSesion == null || tokenSesion.isBlank()) {
            throw new IllegalArgumentException("El token de sesión SSO es obligatorio");
        }
        this.gestionCitasService = gestionCitasService;
        this.gestorAgendasService = gestorAgendasService;
        this.informesOperativosService = informesOperativosService;
        this.usuarioAdmisionId = usuarioAdmisionId.trim();
        this.tokenSesion = tokenSesion.trim();
    }

    public AgendaDiariaDTO configurarAgendaMedico(String medicoId, LocalDate fecha,
                                                  LocalTime horaInicio, LocalTime horaFin, int duracionMinutos) {
        return gestorAgendasService.configurarAgendaDiaria(
                medicoId, fecha, horaInicio, horaFin, duracionMinutos, tokenSesion
        );
    }

    public AgendaDiariaDTO consultarAgendaMedico(String medicoId, LocalDate fecha) {
        return gestorAgendasService.consultarAgendaMedico(medicoId, fecha, tokenSesion);
    }

    public CitaDTO asignarCita(String pacienteId, String medicoId, String codigoPrueba,
                               LocalDate fecha, String franjaHoraria) {
        return gestionCitasService.programarCita(pacienteId, medicoId, codigoPrueba, fecha, franjaHoraria);
    }

    public CitaDTO reprogramarCita(String citaId, LocalDate nuevaFecha, String nuevaFranja) {
        return gestionCitasService.reprogramarCita(citaId, nuevaFecha, nuevaFranja);
    }

    public CitaDTO cancelarCita(String citaId, String motivo) {
        return gestionCitasService.cancelarCita(citaId, motivo);
    }

    public List<CitaDTO> listarCitasDePaciente(String pacienteId) {
        return gestionCitasService.listarCitasPaciente(pacienteId);
    }

    public InformeOperativoDTO generarInformeOperativo(LocalDate desde, LocalDate hasta) {
        return informesOperativosService.generarInformeOperativo(desde, hasta, usuarioAdmisionId, tokenSesion);
    }
}
