package es.uclm.sescam.contratos.compatibilidad;

import java.time.LocalDateTime;

public class ResultadoCompatibilidadDTO {

    private String simulador;
    private String protocolo;
    private String versionCliente;
    private long latenciaMs;
    private boolean compatible;
    private String detalle;
    private LocalDateTime fechaPrueba;

    public ResultadoCompatibilidadDTO() {}

    public ResultadoCompatibilidadDTO(String simulador, String protocolo, String versionCliente,
                                      long latenciaMs, boolean compatible, String detalle,
                                      LocalDateTime fechaPrueba) {
        this.simulador = simulador;
        this.protocolo = protocolo;
        this.versionCliente = versionCliente;
        this.latenciaMs = latenciaMs;
        this.compatible = compatible;
        this.detalle = detalle;
        this.fechaPrueba = fechaPrueba;
    }

    public String getSimulador() { return simulador; }
    public void setSimulador(String simulador) { this.simulador = simulador; }

    public String getProtocolo() { return protocolo; }
    public void setProtocolo(String protocolo) { this.protocolo = protocolo; }

    public String getVersionCliente() { return versionCliente; }
    public void setVersionCliente(String versionCliente) { this.versionCliente = versionCliente; }

    public long getLatenciaMs() { return latenciaMs; }
    public void setLatenciaMs(long latenciaMs) { this.latenciaMs = latenciaMs; }

    public boolean isCompatible() { return compatible; }
    public void setCompatible(boolean compatible) { this.compatible = compatible; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public LocalDateTime getFechaPrueba() { return fechaPrueba; }
    public void setFechaPrueba(LocalDateTime fechaPrueba) { this.fechaPrueba = fechaPrueba; }
}