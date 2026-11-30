package es.uclm.esi.iso2.cliente.admin;

import es.uclm.sescam.contratos.analitica.EstadisticasGlobalesDTO;
import es.uclm.sescam.contratos.analitica.IEstadisticasGlobalesService;
import es.uclm.sescam.contratos.catalogo.IConfiguracionSistemaService;
import es.uclm.sescam.contratos.catalogo.ParametroSistemaDTO;
import es.uclm.sescam.contratos.security.AuditLogDTO;
import es.uclm.sescam.contratos.security.IGestorAuditoriaService;

import java.time.LocalDate;
import java.util.List;

public class AdminSistemaControlador {

    private final IConfiguracionSistemaService configuracionService;
    private final IGestorAuditoriaService auditoriaService;
    private final IEstadisticasGlobalesService estadisticasGlobalesService;
    private final String adminIdSesion;
    private final String tokenSesion;

    public AdminSistemaControlador(IConfiguracionSistemaService configuracionService,
                                   IGestorAuditoriaService auditoriaService,
                                   IEstadisticasGlobalesService estadisticasGlobalesService,
                                   String adminIdSesion,
                                   String tokenSesion) {
        if (configuracionService == null || auditoriaService == null || estadisticasGlobalesService == null) {
            throw new IllegalArgumentException("Todos los servicios de administración son obligatorios");
        }
        if (adminIdSesion == null || adminIdSesion.isBlank()) {
            throw new IllegalArgumentException("El identificador del administrador es obligatorio");
        }
        if (tokenSesion == null || tokenSesion.isBlank()) {
            throw new IllegalArgumentException("El token de sesión SSO es obligatorio");
        }
        this.configuracionService = configuracionService;
        this.auditoriaService = auditoriaService;
        this.estadisticasGlobalesService = estadisticasGlobalesService;
        this.adminIdSesion = adminIdSesion.trim();
        this.tokenSesion = tokenSesion.trim();
    }

    public ParametroSistemaDTO actualizarParametro(String clave, String valor, String categoria) {
        return configuracionService.guardarParametro(clave, valor, categoria, adminIdSesion);
    }

    public List<ParametroSistemaDTO> listarParametrosCategoria(String categoria) {
        return configuracionService.listarParametrosPorCategoria(categoria);
    }

    public List<AuditLogDTO> consultarTrazasAuditoria() {
        return auditoriaService.consultarHistorialCompleto(tokenSesion);
    }

    public List<AuditLogDTO> consultarAccesosFallidos() {
        return auditoriaService.consultarIntentosFallidos(tokenSesion);
    }

    public EstadisticasGlobalesDTO generarEstadisticasGlobales(LocalDate desde, LocalDate hasta) {
        return estadisticasGlobalesService.generarEstadisticasGlobales(desde, hasta, adminIdSesion, tokenSesion);
    }

    public String exportarEstadisticasCsv(LocalDate desde, LocalDate hasta) {
        return estadisticasGlobalesService.exportarInformeUsoCsv(desde, hasta, adminIdSesion, tokenSesion);
    }
}