package es.uclm.sescam.contratos.fiabilidad;

import java.time.LocalDateTime;

public class EstadoComponenteDTO {

    private String componente;
    private String estado; // OPERATIVO, DEGRADADO, CAIDO
    private int fallosConsecutivos;
    private String ultimoMensaje;
    private LocalDateTime ultimaActualizacion;

    public EstadoComponenteDTO() {}

    public EstadoComponenteDTO(String componente, String estado, int fallosConsecutivos,
                               String ultimoMensaje, LocalDateTime ultimaActualizacion) {
        this.componente = componente;
        this.estado = estado;
        this.fallosConsecutivos = fallosConsecutivos;
        this.ultimoMensaje = ultimoMensaje;
        this.ultimaActualizacion = ultimaActualizacion;
    }

    public String getComponente() { return componente; }
    public void setComponente(String componente) { this.componente = componente; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public int getFallosConsecutivos() { return fallosConsecutivos; }
    public void setFallosConsecutivos(int fallosConsecutivos) { this.fallosConsecutivos = fallosConsecutivos; }

    public String getUltimoMensaje() { return ultimoMensaje; }
    public void setUltimoMensaje(String ultimoMensaje) { this.ultimoMensaje = ultimoMensaje; }

    public LocalDateTime getUltimaActualizacion() { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime ultimaActualizacion) { this.ultimaActualizacion = ultimaActualizacion; }
}