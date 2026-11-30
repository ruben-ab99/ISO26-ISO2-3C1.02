package es.uclm.esi.iso2.cliente.portabilidad;

import es.uclm.sescam.contratos.portabilidad.IGestorPortabilidadService;
import es.uclm.sescam.contratos.portabilidad.Plataforma;
import es.uclm.sescam.contratos.portabilidad.ResultadoPortabilidadDTO;
import es.uclm.sescam.contratos.roles.Rol;

import java.util.List;

public class PortabilidadControlador {

    private final IGestorPortabilidadService gestorPortabilidad;

    public PortabilidadControlador(IGestorPortabilidadService gestorPortabilidad) {
        if (gestorPortabilidad == null) {
            throw new IllegalArgumentException("El servicio de portabilidad es obligatorio");
        }
        this.gestorPortabilidad = gestorPortabilidad;
    }

    public Plataforma consultarPlataformaActual() {
        return gestorPortabilidad.detectarPlataformaActual();
    }

    public List<ResultadoPortabilidadDTO> lanzarBateriaCompleta() {
        return gestorPortabilidad.ejecutarBateriaCompleta();
    }

    public ResultadoPortabilidadDTO comprobarCasoUso(String casoUso, Rol actor, Plataforma plataforma) {
        return gestorPortabilidad.verificarCasoUso(casoUso, actor, plataforma);
    }

    public String generarInformePortabilidadTexto() {
        List<ResultadoPortabilidadDTO> resultados = gestorPortabilidad.consultarResultadosPortabilidad();
        if (resultados.isEmpty()) {
            return "No se han ejecutado pruebas de portabilidad todavía.";
        }
        long portables = resultados.stream().filter(ResultadoPortabilidadDTO::isPortable).count();
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== INFORME DE PORTABILIDAD (%d/%d OK) ===%n", portables, resultados.size()));
        for (ResultadoPortabilidadDTO r : resultados) {
            sb.append(String.format("- %s [%s | %s]: %s -> %s%n",
                    r.getCasoUso(),
                    r.getActor(),
                    r.getPlataforma(),
                    r.isPortable() ? "PORTABLE" : "NO PORTABLE",
                    r.getDetalle()));
        }
        return sb.toString();
    }
}
