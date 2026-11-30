package es.uclm.esi.iso2.servidor;

import es.uclm.sescam.contratos.compatibilidad.IGestorCompatibilidadService;
import es.uclm.sescam.contratos.compatibilidad.ResultadoCompatibilidadDTO;
import es.uclm.sescam.contratos.security.IAuditService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

public class GestorCompatibilidadServiceImpl implements IGestorCompatibilidadService {

    public static final int VERSION_MINIMA_CLIENTE = 17; // Java 17+ / Navegador equivalente
    public static final int VERSION_MAXIMA_CLIENTE = 25;
    public static final long LATENCIA_MAXIMA_ACEPTABLE_MS = 2000L;

    private static final Set<String> SIMULADORES_VALIDOS = Set.of(
            "SIM_PACS_ORTHANC", "SIM_RIS_HL7", "SIM_SSO_SESCAM", "SIM_CLIENTE_WEB"
    );

    private static final Set<String> PROTOCOLOS_SOPORTADOS = Set.of(
            "DICOM_WEB", "HL7_FHIR", "SSO_OAUTH2", "HTTPS_JSON"
    );

    private final List<ResultadoCompatibilidadDTO> historialPruebas = Collections.synchronizedList(new ArrayList<>());
    private final IAuditService auditService;

    public GestorCompatibilidadServiceImpl() {
        this(new AuditServiceImpl());
    }

    public GestorCompatibilidadServiceImpl(IAuditService auditService) {
        if (auditService == null) {
            throw new IllegalArgumentException("El servicio de auditoría es obligatorio");
        }
        this.auditService = auditService;
    }

    @Override
    public boolean verificarVersionClienteSoportada(int versionMayorCliente) {
        return versionMayorCliente >= VERSION_MINIMA_CLIENTE && versionMayorCliente <= VERSION_MAXIMA_CLIENTE;
    }

    @Override
    public ResultadoCompatibilidadDTO ejecutarPruebaSimulador(String simulador, String protocolo,
                                                              String versionCliente, long latenciaSimuladaMs) {
        if (simulador == null || simulador.isBlank()) {
            throw new IllegalArgumentException("El identificador del simulador es obligatorio");
        }
        if (protocolo == null || protocolo.isBlank()) {
            throw new IllegalArgumentException("El protocolo de comunicación es obligatorio");
        }
        if (versionCliente == null || versionCliente.isBlank()) {
            throw new IllegalArgumentException("La versión del cliente es obligatoria");
        }
        if (latenciaSimuladaMs < 0) {
            throw new IllegalArgumentException("La latencia simulada no puede ser negativa");
        }

        String simNorm = simulador.trim().toUpperCase();
        String protNorm = protocolo.trim().toUpperCase();
        String verNorm = versionCliente.trim();

        if (!SIMULADORES_VALIDOS.contains(simNorm)) {
            throw new IllegalArgumentException("Simulador no homologado: " + simulador);
        }

        boolean protocoloValido = PROTOCOLOS_SOPORTADOS.contains(protNorm);
        boolean latenciaValida = latenciaSimuladaMs <= LATENCIA_MAXIMA_ACEPTABLE_MS;
        boolean versionValida = esFormatoVersionValido(verNorm);

        boolean compatible = protocoloValido && latenciaValida && versionValida;
        String detalle;
        if (!protocoloValido) {
            detalle = "Protocolo incompatible: " + protNorm + " no soportado";
        } else if (!versionValida) {
            detalle = "Versión de cliente no compatible: " + verNorm;
        } else if (!latenciaValida) {
            detalle = "Timeout de compatibilidad: latencia " + latenciaSimuladaMs + "ms supera el límite de " + LATENCIA_MAXIMA_ACEPTABLE_MS + "ms";
        } else {
            detalle = "Interoperabilidad verificada correctamente con " + simNorm;
        }

        ResultadoCompatibilidadDTO resultado = new ResultadoCompatibilidadDTO(
                simNorm, protNorm, verNorm, latenciaSimuladaMs, compatible, detalle, LocalDateTime.now()
        );
        historialPruebas.add(resultado);
        auditService.registrarEvento("QA_SIMULADOR", "PRUEBA_COMPATIBILIDAD:" + simNorm, compatible, "127.0.0.1");
        return resultado;
    }

    private boolean esFormatoVersionValido(String version) {
        if (!version.matches("\\d+\\.\\d+\\.\\d+")) {
            return false;
        }
        int major = Integer.parseInt(version.split("\\.")[0]);
        return verificarVersionClienteSoportada(major);
    }

    @Override
    public List<ResultadoCompatibilidadDTO> ejecutarBateriaCompletaSimuladores() {
        List<ResultadoCompatibilidadDTO> lote = new ArrayList<>();
        lote.add(ejecutarPruebaSimulador("SIM_PACS_ORTHANC", "DICOM_WEB", "21.0.0", 120L));
        lote.add(ejecutarPruebaSimulador("SIM_RIS_HL7", "HL7_FHIR", "21.0.0", 95L));
        lote.add(ejecutarPruebaSimulador("SIM_SSO_SESCAM", "SSO_OAUTH2", "21.0.0", 80L));
        lote.add(ejecutarPruebaSimulador("SIM_CLIENTE_WEB", "HTTPS_JSON", "21.0.0", 45L));
        return lote;
    }

    @Override
    public List<ResultadoCompatibilidadDTO> consultarResultadosCompatibilidad() {
        return new ArrayList<>(historialPruebas);
    }
}