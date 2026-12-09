package es.uclm.sescam.contratos.compatibilidad;

import java.util.List;

public interface IGestorCompatibilidadService {

    ResultadoCompatibilidadDTO ejecutarPruebaSimulador(String simulador, String protocolo,
                                                       String versionCliente, long latenciaSimuladaMs);

    List<ResultadoCompatibilidadDTO> ejecutarBateriaCompletaSimuladores();

    List<ResultadoCompatibilidadDTO> consultarResultadosCompatibilidad();

    boolean verificarVersionClienteSoportada(int versionMayorCliente);
}