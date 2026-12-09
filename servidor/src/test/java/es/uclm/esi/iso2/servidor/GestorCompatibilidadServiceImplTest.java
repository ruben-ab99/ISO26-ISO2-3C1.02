package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.compatibilidad.ResultadoCompatibilidadDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GestorCompatibilidadServiceImplTest {

    private AuditServiceImpl auditService;
    private GestorCompatibilidadServiceImpl gestorCompatibilidad;

    @BeforeEach
    void setUp() {
        auditService = new AuditServiceImpl();
        gestorCompatibilidad = new GestorCompatibilidadServiceImpl(auditService);
    }

    @Test
    @DisplayName("CE Válidas: Ejecución de batería completa con simuladores homologados")
    void clasesEquivalenciaValidasBateriaSimuladores() {
        assertDoesNotThrow(() -> new GestorCompatibilidadServiceImpl());

        List<ResultadoCompatibilidadDTO> resultados = gestorCompatibilidad.ejecutarBateriaCompletaSimuladores();
        assertEquals(4, resultados.size());
        assertTrue(resultados.stream().allMatch(ResultadoCompatibilidadDTO::isCompatible));
        assertEquals(4, gestorCompatibilidad.consultarResultadosCompatibilidad().size());
    }

    @Test
    @DisplayName("Valores Límite (VL): Fronteras de versión de cliente [17..25] y latencia máxima [0..2000ms]")
    void valoresLimiteVersionYLatencia() {
        // VL Versión: inferior (16 inválida, 17 válida) y superior (25 válida, 26 inválida)
        assertFalse(gestorCompatibilidad.verificarVersionClienteSoportada(16));
        assertTrue(gestorCompatibilidad.verificarVersionClienteSoportada(17));
        assertTrue(gestorCompatibilidad.verificarVersionClienteSoportada(25));
        assertFalse(gestorCompatibilidad.verificarVersionClienteSoportada(26));

        // VL Latencia: 0ms (límite inferior válido), 2000ms (límite superior válido), 2001ms (fuera de límite)
        ResultadoCompatibilidadDTO latenciaCero = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_PACS_ORTHANC", "DICOM_WEB", "17.0.0", 0L);
        assertTrue(latenciaCero.isCompatible());

        ResultadoCompatibilidadDTO latenciaLimite = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_RIS_HL7", "HL7_FHIR", "25.0.0", 2000L);
        assertTrue(latenciaLimite.isCompatible());

        ResultadoCompatibilidadDTO latenciaExcedida = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_SSO_SESCAM", "SSO_OAUTH2", "21.0.0", 2001L);
        assertFalse(latenciaExcedida.isCompatible());
        assertTrue(latenciaExcedida.getDetalle().contains("Timeout"));
    }

    @Test
    @DisplayName("CE Inválidas y Conjetura de Errores: Protocolos obsoletos, formatos malformados, nulos y latencia negativa")
    void clasesEquivalenciaInvalidasYConjeturaErrores() {
        // CE Inválida: Protocolo obsoleto no soportado (FTP/SOAP)
        ResultadoCompatibilidadDTO protInvalido = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_PACS_ORTHANC", "FTP_LEGACY", "21.0.0", 100L);
        assertFalse(protInvalido.isCompatible());
        assertTrue(protInvalido.getDetalle().contains("Protocolo incompatible"));

        // Conjetura de errores: Cadena de versión sin formato semántico X.Y.Z o versión antigua
        ResultadoCompatibilidadDTO verMalformada = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_CLIENTE_WEB", "HTTPS_JSON", "v21", 50L);
        assertFalse(verMalformada.isCompatible());

        ResultadoCompatibilidadDTO verObsoleta = gestorCompatibilidad.ejecutarPruebaSimulador(
                "SIM_CLIENTE_WEB", "HTTPS_JSON", "11.0.2", 50L);
        assertFalse(verObsoleta.isCompatible());

        // Conjetura de errores: Entradas nulas, vacías, simulador desconocido o latencia negativa
        assertThrows(IllegalArgumentException.class, () -> new GestorCompatibilidadServiceImpl(null));
        assertThrows(IllegalArgumentException.class, () ->
                gestorCompatibilidad.ejecutarPruebaSimulador(null, "DICOM_WEB", "21.0.0", 50L));
        assertThrows(IllegalArgumentException.class, () ->
                gestorCompatibilidad.ejecutarPruebaSimulador("SIM_INVENTADO", "DICOM_WEB", "21.0.0", 50L));
        assertThrows(IllegalArgumentException.class, () ->
                gestorCompatibilidad.ejecutarPruebaSimulador("SIM_PACS_ORTHANC", " ", "21.0.0", 50L));
        assertThrows(IllegalArgumentException.class, () ->
                gestorCompatibilidad.ejecutarPruebaSimulador("SIM_PACS_ORTHANC", "DICOM_WEB", "", 50L));
        assertThrows(IllegalArgumentException.class, () ->
                gestorCompatibilidad.ejecutarPruebaSimulador("SIM_PACS_ORTHANC", "DICOM_WEB", "21.0.0", -1L));
    }
}