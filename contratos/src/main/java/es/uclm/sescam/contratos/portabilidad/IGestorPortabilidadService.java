package es.uclm.sescam.contratos.portabilidad;

import es.uclm.sescam.contratos.roles.Rol;

import java.util.List;

public interface IGestorPortabilidadService {

    Plataforma detectarPlataformaActual();

    Plataforma resolverPlataformaEscritorio(String nombreSistemaOperativo);

    List<Plataforma> listarPlataformasSoportadas();

    ResultadoPortabilidadDTO verificarCasoUso(String casoUso, Rol actor, Plataforma plataforma);

    List<ResultadoPortabilidadDTO> ejecutarBateriaCompleta();

    List<ResultadoPortabilidadDTO> consultarResultadosPortabilidad();
}
