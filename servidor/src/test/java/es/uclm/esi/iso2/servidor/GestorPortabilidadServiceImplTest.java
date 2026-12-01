package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.portabilidad.Plataforma;
import es.uclm.sescam.contratos.portabilidad.ResultadoPortabilidadDTO;
import es.uclm.sescam.contratos.roles.Rol;
import es.uclm.sescam.contratos.security.AuditLogDTO;
import es.uclm.sescam.contratos.security.IAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestorPortabilidadServiceImplTest {

    private List<AuditLogDTO> eventosAuditoria;
    private String sistemaOperativoSimulado;
    private GestorPortabilidadServiceImpl servicio;

    private class StubAudit implements IAuditService {
        @Override
        public void registrarEvento(String usuario, String accion, boolean exito, String ip) {
            eventosAuditoria.add(new AuditLogDTO(usuario, accion, exito, ip));
        }

        @Override
        public List<AuditLogDTO> obtenerTrazas() {
            return eventosAuditoria;
        }
    }

    @BeforeEach
    void setUp() {
        eventosAuditoria = new ArrayList<>();
        sistemaOperativoSimulado = "Linux";
        servicio = new GestorPortabilidadServiceImpl(() -> sistemaOperativoSimulado, new StubAudit());
    }

    // ---------- Constructor ----------

    @Test
    @DisplayName("El constructor rechaza dependencias nulas")
    void constructorConDependenciasNulasLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> new GestorPortabilidadServiceImpl(null, new StubAudit()));
        assertThrows(IllegalArgumentException.class,
                () -> new GestorPortabilidadServiceImpl(() -> "Linux", null));
    }

    @Test
    @DisplayName("El constructor por defecto detecta la plataforma real de la máquina")
    void constructorPorDefectoDetectaPlataformaReal() {
        Plataforma actual = new GestorPortabilidadServiceImpl().detectarPlataformaActual();
        assertTrue(actual == Plataforma.ESCRITORIO_WINDOWS
                || actual == Plataforma.ESCRITORIO_LINUX
                || actual == Plataforma.ESCRITORIO_MAC);
    }

    // ---------- Detección de plataforma ----------

    @Test
    @DisplayName("Detecta Windows, Linux y macOS a partir del sistema operativo")
    void detectarPlataformaActualSegunSistemaOperativo() {
        sistemaOperativoSimulado = "Windows 11";
        assertEquals(Plataforma.ESCRITORIO_WINDOWS, servicio.detectarPlataformaActual());

        sistemaOperativoSimulado = "Linux";
        assertEquals(Plataforma.ESCRITORIO_LINUX, servicio.detectarPlataformaActual());

        sistemaOperativoSimulado = "Mac OS X";
        assertEquals(Plataforma.ESCRITORIO_MAC, servicio.detectarPlataformaActual());
    }

    @Test
    @DisplayName("Reconoce variantes del nombre del sistema operativo")
    void resolverPlataformaVariantes() {
        assertEquals(Plataforma.ESCRITORIO_MAC, servicio.resolverPlataformaEscritorio("Darwin"));
        assertEquals(Plataforma.ESCRITORIO_LINUX, servicio.resolverPlataformaEscritorio("  GNU/Linux  "));
        assertEquals(Plataforma.ESCRITORIO_WINDOWS, servicio.resolverPlataformaEscritorio("WINDOWS SERVER 2022"));
    }

    @Test
    @DisplayName("Rechaza sistemas operativos vacíos o no soportados")
    void resolverPlataformaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> servicio.resolverPlataformaEscritorio(null));
        assertThrows(IllegalArgumentException.class, () -> servicio.resolverPlataformaEscritorio(" "));
        assertThrows(IllegalStateException.class, () -> servicio.resolverPlataformaEscritorio("Solaris"));
    }

    @Test
    @DisplayName("Lista las seis plataformas definidas (web, escritorio y móvil)")
    void listarPlataformasSoportadas() {
        List<Plataforma> plataformas = servicio.listarPlataformasSoportadas();

        assertEquals(6, plataformas.size());
        assertTrue(plataformas.contains(Plataforma.WEB));
        assertTrue(plataformas.contains(Plataforma.MOVIL_ANDROID));
        assertTrue(plataformas.contains(Plataforma.MOVIL_IOS));
    }

    // ---------- Verificación de un caso de uso ----------

    @Test
    @DisplayName("Un CU del actor es portable a la plataforma y queda auditado")
    void verificarCasoUsoDelActorEsPortable() {
        ResultadoPortabilidadDTO r = servicio.verificarCasoUso(" cu-03 ", Rol.PACIENTE, Plataforma.MOVIL_IOS);

        assertTrue(r.isPortable());
        assertEquals("CU-03", r.getCasoUso());
        assertEquals(Rol.PACIENTE, r.getActor());
        assertEquals(Plataforma.MOVIL_IOS, r.getPlataforma());
        assertNotNull(r.getFechaVerificacion());
        assertEquals(1, eventosAuditoria.size());
        assertTrue(eventosAuditoria.get(0).isExito());
        assertEquals("VERIFICAR_PORTABILIDAD:CU-03:PACIENTE:MOVIL_IOS", eventosAuditoria.get(0).getAccion());
    }

    @Test
    @DisplayName("Un CU que no corresponde al actor no es portable para él")
    void verificarCasoUsoDeOtroActorNoEsPortable() {
        ResultadoPortabilidadDTO r = servicio.verificarCasoUso("CU-17", Rol.PACIENTE, Plataforma.WEB);

        assertFalse(r.isPortable());
        assertTrue(r.getDetalle().contains("no corresponde al actor"));
        assertFalse(eventosAuditoria.get(0).isExito());
    }

    @Test
    @DisplayName("La verificación exige caso de uso, actor con rol y plataforma")
    void verificarCasoUsoConParametrosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.verificarCasoUso(null, Rol.MEDICO, Plataforma.WEB));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.verificarCasoUso(" ", Rol.MEDICO, Plataforma.WEB));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.verificarCasoUso("CU-06", null, Plataforma.WEB));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.verificarCasoUso("CU-06", Rol.SIN_ROL, Plataforma.WEB));
        assertThrows(IllegalArgumentException.class,
                () -> servicio.verificarCasoUso("CU-06", Rol.MEDICO, null));
    }

    // ---------- Batería completa ----------

    @Test
    @DisplayName("La batería completa verifica todos los CU de cada actor en todas las plataformas sin fallos")
    void ejecutarBateriaCompletaSinFallos() {
        List<ResultadoPortabilidadDTO> resultados = servicio.ejecutarBateriaCompleta();

        // 28 pares CU-actor x 6 plataformas
        assertEquals(168, resultados.size());
        assertTrue(resultados.stream().allMatch(ResultadoPortabilidadDTO::isPortable));
        for (Plataforma p : Plataforma.values()) {
            assertEquals(28L, resultados.stream().filter(r -> r.getPlataforma() == p).count());
        }
        for (Rol rol : List.of(Rol.PACIENTE, Rol.MEDICO, Rol.ADMISION, Rol.ADMINISTRADOR)) {
            assertTrue(resultados.stream().anyMatch(r -> r.getActor() == rol));
        }
    }

    @Test
    @DisplayName("Los resultados quedan en el historial y se devuelven como copia")
    void consultarResultadosDevuelveCopiaDelHistorial() {
        assertTrue(servicio.consultarResultadosPortabilidad().isEmpty());

        servicio.verificarCasoUso("CU-12", Rol.ADMISION, Plataforma.ESCRITORIO_WINDOWS);
        List<ResultadoPortabilidadDTO> historial = servicio.consultarResultadosPortabilidad();
        historial.clear();

        assertEquals(1, servicio.consultarResultadosPortabilidad().size());
    }
}
