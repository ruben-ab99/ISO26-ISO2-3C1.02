package es.uclm.esi.iso2.cliente.portabilidad;

import es.uclm.sescam.contratos.portabilidad.IGestorPortabilidadService;
import es.uclm.sescam.contratos.portabilidad.Plataforma;
import es.uclm.sescam.contratos.portabilidad.ResultadoPortabilidadDTO;
import es.uclm.sescam.contratos.roles.Rol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PortabilidadControladorTest {

    private List<ResultadoPortabilidadDTO> historial;
    private PortabilidadControlador controlador;

    @BeforeEach
    void setUp() {
        historial = new ArrayList<>();
        IGestorPortabilidadService stubServicio = new IGestorPortabilidadService() {
            @Override
            public Plataforma detectarPlataformaActual() {
                return Plataforma.ESCRITORIO_MAC;
            }

            @Override
            public Plataforma resolverPlataformaEscritorio(String nombreSistemaOperativo) {
                return Plataforma.ESCRITORIO_MAC;
            }

            @Override
            public List<Plataforma> listarPlataformasSoportadas() {
                return Arrays.asList(Plataforma.values());
            }

            @Override
            public ResultadoPortabilidadDTO verificarCasoUso(String casoUso, Rol actor, Plataforma plataforma) {
                boolean portable = !"CU-17".equals(casoUso);
                ResultadoPortabilidadDTO r = new ResultadoPortabilidadDTO(casoUso, actor, plataforma, portable,
                        portable ? "OK" : "No corresponde al actor", LocalDateTime.now());
                historial.add(r);
                return r;
            }

            @Override
            public List<ResultadoPortabilidadDTO> ejecutarBateriaCompleta() {
                verificarCasoUso("CU-03", Rol.PACIENTE, Plataforma.WEB);
                verificarCasoUso("CU-03", Rol.PACIENTE, Plataforma.MOVIL_ANDROID);
                return new ArrayList<>(historial);
            }

            @Override
            public List<ResultadoPortabilidadDTO> consultarResultadosPortabilidad() {
                return historial;
            }
        };
        controlador = new PortabilidadControlador(stubServicio);
    }

    @Test
    @DisplayName("El constructor rechaza un servicio nulo")
    void constructorConServicioNuloLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () -> new PortabilidadControlador(null));
    }

    @Test
    @DisplayName("Consulta la plataforma actual a través del contrato")
    void consultarPlataformaActual() {
        assertEquals(Plataforma.ESCRITORIO_MAC, controlador.consultarPlataformaActual());
    }

    @Test
    @DisplayName("Lanza la batería completa y devuelve sus resultados")
    void lanzarBateriaCompleta() {
        List<ResultadoPortabilidadDTO> resultados = controlador.lanzarBateriaCompleta();

        assertEquals(2, resultados.size());
        assertTrue(resultados.stream().allMatch(ResultadoPortabilidadDTO::isPortable));
    }

    @Test
    @DisplayName("Comprueba un caso de uso concreto en una plataforma")
    void comprobarCasoUso() {
        ResultadoPortabilidadDTO r = controlador.comprobarCasoUso("CU-17", Rol.PACIENTE, Plataforma.WEB);
        assertFalse(r.isPortable());
    }

    @Test
    @DisplayName("Sin pruebas ejecutadas el informe lo indica")
    void informeSinResultados() {
        assertEquals("No se han ejecutado pruebas de portabilidad todavía.",
                controlador.generarInformePortabilidadTexto());
    }

    @Test
    @DisplayName("El informe resume las pruebas portables y no portables")
    void informeConResultados() {
        controlador.lanzarBateriaCompleta();
        controlador.comprobarCasoUso("CU-17", Rol.PACIENTE, Plataforma.WEB);

        String informe = controlador.generarInformePortabilidadTexto();

        assertTrue(informe.contains("(2/3 OK)"));
        assertTrue(informe.contains("CU-03 [PACIENTE | MOVIL_ANDROID]: PORTABLE"));
        assertTrue(informe.contains("CU-17 [PACIENTE | WEB]: NO PORTABLE"));
    }
}
