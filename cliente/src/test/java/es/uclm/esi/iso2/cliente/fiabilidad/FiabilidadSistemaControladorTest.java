package es.uclm.esi.iso2.cliente.fiabilidad;

import es.uclm.sescam.contratos.fiabilidad.EstadoComponenteDTO;
import es.uclm.sescam.contratos.fiabilidad.IGestorFiabilidadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;

class FiabilidadSistemaControladorTest {

    private EstadoComponenteDTO estadoSimulado;
    private FiabilidadSistemaControlador controlador;

    @BeforeEach
    void setUp() {
        estadoSimulado = new EstadoComponenteDTO("PACS_DICOM", "OPERATIVO", 0, "OK", LocalDateTime.now());
        IGestorFiabilidadService stubServicio = new IGestorFiabilidadService() {
            @Override
            public <T> T ejecutarConResiliencia(String componente, Supplier<T> op, Supplier<T> resp, int max) {
                return op.get();
            }

            @Override
            public void registrarCaidaComponente(String componente, String motivoFallo, String tokenSSO) {
                estadoSimulado.setEstado("CAIDO");
                estadoSimulado.setFallosConsecutivos(3);
                estadoSimulado.setUltimoMensaje(motivoFallo);
            }

            @Override
            public EstadoComponenteDTO recuperarComponente(String componente, String tokenSSO) {
                estadoSimulado.setEstado("OPERATIVO");
                estadoSimulado.setFallosConsecutivos(0);
                estadoSimulado.setUltimoMensaje("Recuperado");
                return estadoSimulado;
            }

            @Override
            public EstadoComponenteDTO consultarEstadoComponente(String componente) {
                return estadoSimulado;
            }

            @Override
            public List<EstadoComponenteDTO> listarEstadoGlobalSistema() {
                return List.of(estadoSimulado);
            }

            @Override
            public double calcularDisponibilidadSistemaPorcentaje() {
                return "OPERATIVO".equals(estadoSimulado.getEstado()) ? 100.0 : 0.0;
            }
        };

        controlador = new FiabilidadSistemaControlador(stubServicio, "token-sso-adm01-ADMINISTRADOR-0001");
    }

    @Test
    @DisplayName("Validación de constructor del controlador")
    void validarConstructor() {
        assertThrows(IllegalArgumentException.class, () -> new FiabilidadSistemaControlador(null, "tok"));
        assertThrows(IllegalArgumentException.class, () -> new FiabilidadSistemaControlador(
                new IGestorFiabilidadService() {
                    @Override public <T> T ejecutarConResiliencia(String c, Supplier<T> o, Supplier<T> r, int m) { return null; }
                    @Override public void registrarCaidaComponente(String c, String m, String t) {}
                    @Override public EstadoComponenteDTO recuperarComponente(String c, String t) { return null; }
                    @Override public EstadoComponenteDTO consultarEstadoComponente(String c) { return null; }
                    @Override public List<EstadoComponenteDTO> listarEstadoGlobalSistema() { return List.of(); }
                    @Override public double calcularDisponibilidadSistemaPorcentaje() { return 0; }
                }, " "));
    }

    @Test
    @DisplayName("Simulación de caída, recuperación y generación de informe de disponibilidad")
    void flujoCaidaYRecuperacionDesdeControlador() {
        assertEquals(100.0, controlador.obtenerPorcentajeDisponibilidad(), 0.01);

        controlador.simularCaidaSubsistema("PACS_DICOM", "Corte de red");
        assertEquals(0.0, controlador.obtenerPorcentajeDisponibilidad(), 0.01);
        assertTrue(controlador.generarInformeFiabilidad().contains("CAIDO"));

        EstadoComponenteDTO recuperado = controlador.ejecutarRecuperacionSubsistema("PACS_DICOM");
        assertEquals("OPERATIVO", recuperado.getEstado());
        assertEquals(100.0, controlador.obtenerPorcentajeDisponibilidad(), 0.01);
        assertTrue(controlador.generarInformeFiabilidad().contains("100,0%") || controlador.generarInformeFiabilidad().contains("100.0%"));
    }
}