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

import java.time.LocalDate;
import java.util.List;

public class MedicoClinicoControlador {

    private final ISolicitudPruebaService solicitudService;
    private final IPrescripcionSeguimientoService seguimientoService;
    private final IInformesImagenesService informesService;
    private final IRegistroPruebaService registroService;
    private final IEstadisticasSolicitudesService estadisticasService;
    private final String medicoIdSesion;
    private final String tokenSesion;

    public MedicoClinicoControlador(ISolicitudPruebaService solicitudService,
                                    IPrescripcionSeguimientoService seguimientoService,
                                    IInformesImagenesService informesService,
                                    IRegistroPruebaService registroService,
                                    IEstadisticasSolicitudesService estadisticasService,
                                    String medicoIdSesion,
                                    String tokenSesion) {
        if (solicitudService == null || seguimientoService == null || informesService == null
                || registroService == null || estadisticasService == null) {
            throw new IllegalArgumentException("Todos los servicios clínicos de contrato son obligatorios");
        }
        if (medicoIdSesion == null || medicoIdSesion.isBlank()) {
            throw new IllegalArgumentException("El identificador del médico en sesión es obligatorio");
        }
        if (tokenSesion == null || tokenSesion.isBlank()) {
            throw new IllegalArgumentException("El token de sesión SSO es obligatorio");
        }
        this.solicitudService = solicitudService;
        this.seguimientoService = seguimientoService;
        this.informesService = informesService;
        this.registroService = registroService;
        this.estadisticasService = estadisticasService;
        this.medicoIdSesion = medicoIdSesion.trim();
        this.tokenSesion = tokenSesion.trim();
    }

    public SolicitudPruebaDTO solicitarPruebaDiagnostica(String pacienteId, String codigoPrueba,
                                                         int prioridad, String justificacionClinica) {
        return solicitudService.crearSolicitudPrueba(pacienteId, medicoIdSesion, codigoPrueba, prioridad, justificacionClinica);
    }

    public List<SolicitudPruebaDTO> consultarSolicitudesPaciente(String pacienteId) {
        return solicitudService.listarSolicitudesPaciente(pacienteId);
    }

    public PrescripcionSeguimientoDTO prescribirSeguimientoPeriodico(String pacienteId, String codigoPrueba,
                                                                     int periodicidadDias, int numeroRevisiones,
                                                                     LocalDate fechaInicio, String indicaciones) {
        return seguimientoService.prescribirSeguimiento(
                pacienteId, medicoIdSesion, codigoPrueba, periodicidadDias, numeroRevisiones, fechaInicio, indicaciones
        );
    }

    public InformeDTO redactarInformeRadiologico(String solicitudId, String pacienteId, String contenidoClinico) {
        return informesService.crearInforme(solicitudId, pacienteId, medicoIdSesion, contenidoClinico);
    }

    public List<EstudioImagenDTO> consultarEstudiosImagenPaciente(String pacienteId) {
        return informesService.listarEstudiosPaciente(pacienteId);
    }

    public RegistroPruebaDTO registrarRealizacionPrueba(String citaId, String pacienteId, String tipoPrueba,
                                                        String observaciones, String incidencias) {
        return registroService.registrarRealizacionPrueba(
                citaId, pacienteId, medicoIdSesion, tipoPrueba, observaciones, incidencias
        );
    }

    public EstadisticasSolicitudesDTO consultarMisEstadisticas(LocalDate desde, LocalDate hasta) {
        return estadisticasService.consultarEstadisticasSolicitudes(medicoIdSesion, desde, hasta, tokenSesion);
    }
}