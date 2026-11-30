package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.fiabilidad.EstadoComponenteDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GestorFiabilidadServiceImplTest {

    private static final String TOKEN_ADMIN = "token-sso-adm01-ADMINISTRADOR-0001";
    private static final String TOKEN_MEDICO = "token-sso-med01-MEDICO-1111";

    private GestorRolesServiceImpl gestorRoles;
    private AuditServiceImpl auditService;
    private GestorFiabilidadServiceImpl gestorFiabilidad;

    @BeforeEach
    void setUp() {
        gestorRoles = new GestorRolesServiceImpl();
        auditService = new AuditServiceImpl();
        gestorFiabilidad = new GestorFiabilidadServiceImpl(gestorRoles, auditService);
    }

    @Test
    @DisplayName("CU-26: Validación de constructores y estado inicial operativo al 100%")
    void estadoInicialYConstructores() {
        assertDoesNotThrow(() -> new GestorFiabilidadServiceImpl());
        assertThrows(IllegalArgumentException.class, () -> new GestorFiabilidadServiceImpl(null, auditService));
        assertThrows(IllegalArgumentException.class, () -> new GestorFiabilidadServiceImpl(gestorRoles, null));

        assertEquals(5, gestorFiabilidad.listarEstadoGlobalSistema().size());
        assertEquals(100.0, gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje(), 0.01);
        assertEquals("OPERATIVO", gestorFiabilidad.consultarEstadoComponente("PACS_DICOM").getEstado());

        assertThrows(IllegalArgumentException.class, () -> gestorFiabilidad.consultarEstadoComponente(" "));
        assertThrows(IllegalArgumentException.class, () -> gestorFiabilidad.consultarEstadoComponente("DESCONOCIDO"));
    }

    @Test
    @DisplayName("CU-26: Recuperación automática ante fallo transitorio mediante reintentos")
    void recuperacionAutomaticaFalloTransitorio() {
        AtomicInteger intentos = new AtomicInteger(0);

        String resultado = gestorFiabilidad.ejecutarConResiliencia(
                "PACS_DICOM",
                () -> {
                    if (intentos.incrementAndGet() < 3) {
                        throw new RuntimeException("Timeout temporal servidor DICOM");
                    }
                    return "ESTUDIO_DICOM_OK";
                },
                () -> "MODO_CACHE_LOCAL",
                3
        );

        assertEquals("ESTUDIO_DICOM_OK", resultado);
        assertEquals(3, intentos.get());

        EstadoComponenteDTO estado = gestorFiabilidad.consultarEstadoComponente("PACS_DICOM");
        assertEquals("OPERATIVO", estado.getEstado());
        assertEquals(0, estado.getFallosConsecutivos());
        assertEquals(100.0, gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje(), 0.01);
    }

    @Test
    @DisplayName("CU-26: Degradación controlada (fallback) y apertura de circuito tras fallos consecutivos")
    void degradacionYCircuitoAbiertoPorFallosReiterados() {
        String respuesta1 = gestorFiabilidad.ejecutarConResiliencia(
                "NOTIFICACIONES",
                () -> { throw new RuntimeException("Servidor SMTP caído"); },
                () -> "ENCOLADO_EN_LOCAL",
                2
        );

        assertEquals("ENCOLADO_EN_LOCAL", respuesta1);
        EstadoComponenteDTO estadoCaido = gestorFiabilidad.consultarEstadoComponente("NOTIFICACIONES");
        assertEquals("CAIDO", estadoCaido.getEstado());
        assertEquals(3, estadoCaido.getFallosConsecutivos());
        assertEquals(80.0, gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje(), 0.01);

        AtomicInteger llamadasPrincipal = new AtomicInteger(0);
        String respuesta2 = gestorFiabilidad.ejecutarConResiliencia(
                "NOTIFICACIONES",
                () -> {
                    llamadasPrincipal.incrementAndGet();
                    return "NO_DEBERIA_EJECUTARSE";
                },
                () -> "RESPALDO_INMEDIATO",
                2
        );

        assertEquals("RESPALDO_INMEDIATO", respuesta2);
        assertEquals(0, llamadasPrincipal.get());

        assertThrows(IllegalStateException.class, () ->
                gestorFiabilidad.ejecutarConResiliencia("NOTIFICACIONES", () -> "OK", null, 1));
    }

    @Test
    @DisplayName("CU-26: Simulación de caída de subsistema, seguridad y recuperación completa")
    void simulacionCaidaYRecuperacionAdministrador() {
        assertThrows(SecurityException.class, () ->
                gestorFiabilidad.registrarCaidaComponente("CITACION", "Fallo BD", TOKEN_MEDICO));
        assertThrows(IllegalArgumentException.class, () ->
                gestorFiabilidad.registrarCaidaComponente("CITACION", " ", TOKEN_ADMIN));

        gestorFiabilidad.registrarCaidaComponente("CITACION", "Mantenimiento de emergencia BD", TOKEN_ADMIN);
        assertEquals("CAIDO", gestorFiabilidad.consultarEstadoComponente("CITACION").getEstado());
        assertEquals(80.0, gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje(), 0.01);

        assertThrows(SecurityException.class, () ->
                gestorFiabilidad.recuperarComponente("CITACION", TOKEN_MEDICO));

        EstadoComponenteDTO recuperado = gestorFiabilidad.recuperarComponente("CITACION", TOKEN_ADMIN);
        assertEquals("OPERATIVO", recuperado.getEstado());
        assertEquals(0, recuperado.getFallosConsecutivos());
        assertEquals(100.0, gestorFiabilidad.calcularDisponibilidadSistemaPorcentaje(), 0.01);

        assertThrows(IllegalArgumentException.class, () ->
                gestorFiabilidad.ejecutarConResiliencia("CITACION", null, null, 1));
        assertThrows(IllegalArgumentException.class, () ->
                gestorFiabilidad.ejecutarConResiliencia("CITACION", () -> "OK", null, -1));
        assertThrows(IllegalStateException.class, () ->
                gestorFiabilidad.ejecutarConResiliencia("AGENDAS", () -> { throw new RuntimeException("Error"); }, null, 0));
    }
}