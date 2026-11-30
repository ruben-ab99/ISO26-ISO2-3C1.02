package es.uclm.esi.iso2.cliente.compatibilidad;

import es.uclm.sescam.contratos.compatibilidad.IGestorCompatibilidadService;
import es.uclm.sescam.contratos.compatibilidad.ResultadoCompatibilidadDTO;

import java.util.List;

public class CompatibilidadSimuladoresControlador {

    private final IGestorCompatibilidadService gestorCompatibilidad;

    public CompatibilidadSimuladoresControlador(IGestorCompatibilidadService gestorCompatibilidad) {
        if (gestorCompatibilidad == null) {
            throw new IllegalArgumentException("El servicio de compatibilidad es obligatorio");
        }
        this.gestorCompatibilidad = gestorCompatibilidad;
    }

    public List<ResultadoCompatibilidadDTO> lanzarSuiteCompletaSimuladores() {
        return gestorCompatibilidad.ejecutarBateriaCompletaSimuladores();
    }

    public ResultadoCompatibilidadDTO probarEntornoEspecifico(String simulador, String protocolo,
                                                              String versionCliente, long latenciaMs) {
        return gestorCompatibilidad.ejecutarPruebaSimulador(simulador, protocolo, versionCliente, latenciaMs);
    }

    public String generarInformeCompatibilidadTexto() {
        List<ResultadoCompatibilidadDTO> resultados = gestorCompatibilidad.consultarResultadosCompatibilidad();
        if (resultados.isEmpty()) {
            return "No se han ejecutado pruebas de compatibilidad todavía.";
        }
        long exitosas = resultados.stream().filter(ResultadoCompatibilidadDTO::isCompatible).count();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== INFORME DE COMPATIBILIDAD CON SIMULADORES (%d/%d OK) ===%n",
                exitosas, resultados.size()));
        for (ResultadoCompatibilidadDTO r : resultados) {
            sb.append(String.format("- %s [%s | v%s | %dms]: %s -> %s%n",
                    r.getSimulador(),
                    r.getProtocolo(),
                    r.getVersionCliente(),
                    r.getLatenciaMs(),
                    r.isCompatible() ? "COMPATIBLE" : "INCOMPATIBLE",
                    r.getDetalle()));
        }
        return sb.toString();
    }
}