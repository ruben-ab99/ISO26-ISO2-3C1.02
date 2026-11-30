package es.uclm.esi.iso2.cliente.admin;

import es.uclm.sescam.contratos.analitica.EstadisticasGlobalesDTO;
import es.uclm.sescam.contratos.analitica.IEstadisticasGlobalesService;
import es.uclm.sescam.contratos.catalogo.IConfiguracionSistemaService;
import es.uclm.sescam.contratos.catalogo.ParametroSistemaDTO;
import es.uclm.sescam.contratos.catalogo.TipoPruebaDTO;
import es.uclm.sescam.contratos.security.AuditLogDTO;
import es.uclm.sescam.contratos.security.IGestorAuditoriaService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdminSistemaControladorTest {

    @Test
    void delegaEnLosServiciosDeAdministracion() {
        IConfiguracionSistemaService cfg = new IConfiguracionSistemaService() {
            @Override public ParametroSistemaDTO guardarParametro(String k, String v, String c, String a) {
                return new ParametroSistemaDTO(k, v, c, a, LocalDateTime.now());
            }
            @Override public ParametroSistemaDTO consultarParametro(String k) { return new ParametroSistemaDTO(); }
            @Override public List<ParametroSistemaDTO> listarParametrosPorCategoria(String c) { return List.of(); }
            @Override public TipoPruebaDTO guardarOActualizarTipoPrueba(TipoPruebaDTO tp, String a) { return tp; }
        };
        IGestorAuditoriaService aud = new IGestorAuditoriaService() {
            @Override public void registrarActividad(String u, String a, boolean e, String ip, String t) {}
            @Override public List<AuditLogDTO> consultarHistorialCompleto(String t) { return List.of(); }
            @Override public List<AuditLogDTO> buscarTrazas(String u, String a, Boolean s, LocalDateTime d, LocalDateTime h, String t) { return List.of(); }
            @Override public List<AuditLogDTO> consultarIntentosFallidos(String t) { return List.of(); }
        };
        IEstadisticasGlobalesService glob = new IEstadisticasGlobalesService() {
            @Override public EstadisticasGlobalesDTO generarEstadisticasGlobales(LocalDate d, LocalDate h, String a, String t) { return new EstadisticasGlobalesDTO(); }
            @Override public String exportarInformeUsoCsv(LocalDate d, LocalDate h, String a, String t) { return "seccion;clave;valor"; }
        };

        AdminSistemaControlador adminCtrl = new AdminSistemaControlador(cfg, aud, glob, "ADMIN-01", "tok");
        assertEquals("SLA", adminCtrl.actualizarParametro("SLA", "24", "PRIORIDADES").getClave());
        assertTrue(adminCtrl.listarParametrosCategoria("PRIORIDADES").isEmpty());
        assertTrue(adminCtrl.consultarTrazasAuditoria().isEmpty());
        assertTrue(adminCtrl.consultarAccesosFallidos().isEmpty());
        assertNotNull(adminCtrl.generarEstadisticasGlobales(LocalDate.now().minusDays(7), LocalDate.now()));
        assertEquals("seccion;clave;valor", adminCtrl.exportarEstadisticasCsv(LocalDate.now().minusDays(7), LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> new AdminSistemaControlador(null, aud, glob, "ADMIN-01", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new AdminSistemaControlador(cfg, aud, glob, "", "tok"));
        assertThrows(IllegalArgumentException.class, () -> new AdminSistemaControlador(cfg, aud, glob, "ADMIN-01", ""));
    }
}