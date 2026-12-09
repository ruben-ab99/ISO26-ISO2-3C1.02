package es.uclm.sescam.contratos.fiabilidad;

import java.util.List;
import java.util.function.Supplier;

public interface IGestorFiabilidadService {

    <T> T ejecutarConResiliencia(String componente, Supplier<T> operacionPrincipal,
                                 Supplier<T> operacionRespaldo, int maxReintentos);

    void registrarCaidaComponente(String componente, String motivoFallo, String tokenSSO);

    EstadoComponenteDTO recuperarComponente(String componente, String tokenSSO);

    EstadoComponenteDTO consultarEstadoComponente(String componente);

    List<EstadoComponenteDTO> listarEstadoGlobalSistema();

    double calcularDisponibilidadSistemaPorcentaje();
}