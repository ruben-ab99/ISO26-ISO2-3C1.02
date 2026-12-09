package es.uclm.sescam.contratos.portabilidad;

import es.uclm.sescam.contratos.roles.Rol;

import java.time.LocalDateTime;

public class ResultadoPortabilidadDTO {
    private String casoUso;
    private Rol actor;
    private Plataforma plataforma;
    private boolean portable;
    private String detalle;
    private LocalDateTime fechaVerificacion;

    public ResultadoPortabilidadDTO() {}

    public ResultadoPortabilidadDTO(String casoUso, Rol actor, Plataforma plataforma, boolean portable,
                                    String detalle, LocalDateTime fechaVerificacion) {
        this.casoUso = casoUso;
        this.actor = actor;
        this.plataforma = plataforma;
        this.portable = portable;
        this.detalle = detalle;
        this.fechaVerificacion = fechaVerificacion;
    }

    public String getCasoUso() { return casoUso; }
    public void setCasoUso(String casoUso) { this.casoUso = casoUso; }
    public Rol getActor() { return actor; }
    public void setActor(Rol actor) { this.actor = actor; }
    public Plataforma getPlataforma() { return plataforma; }
    public void setPlataforma(Plataforma plataforma) { this.plataforma = plataforma; }
    public boolean isPortable() { return portable; }
    public void setPortable(boolean portable) { this.portable = portable; }
    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }
    public LocalDateTime getFechaVerificacion() { return fechaVerificacion; }
    public void setFechaVerificacion(LocalDateTime fechaVerificacion) { this.fechaVerificacion = fechaVerificacion; }
}
