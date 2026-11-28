package com.unisolve.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "solucion")
public class Solucion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solucion")
    private Integer idSolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_incidencia", nullable = false)
    private Incidencia incidencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "texto", nullable = false, length = 500)
    private String texto;

    @Column(name = "vigente", nullable = false)
    private Boolean vigente = true;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    @Column(name = "incidencia_vigente", unique = true)
    private Integer incidenciaVigente;

    public Solucion() {
    }

    @PrePersist
    protected void onCreate() {
        if (vigente == null) {
            vigente = true;
        }
        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }

    public Integer getIdSolucion() {
        return idSolucion;
    }

    public void setIdSolucion(Integer idSolucion) {
        this.idSolucion = idSolucion;
    }

    public Incidencia getIncidencia() {
        return incidencia;
    }

    public void setIncidencia(Incidencia incidencia) {
        this.incidencia = incidencia;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public Boolean getVigente() {
        return vigente;
    }

    public void setVigente(Boolean vigente) {
        this.vigente = vigente;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public Integer getIncidenciaVigente() {
        return incidenciaVigente;
    }

    public void setIncidenciaVigente(Integer incidenciaVigente) {
        this.incidenciaVigente = incidenciaVigente;
    }
}
