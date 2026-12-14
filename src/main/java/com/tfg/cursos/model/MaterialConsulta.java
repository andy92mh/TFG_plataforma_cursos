package com.tfg.cursos.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Registro de que un alumno ha abierto un material (base del progreso). */
@Entity
@Table(name = "materiales_consultados",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_usuario_material",
                columnNames = {"usuario_id", "material_id"}))
public class MaterialConsulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "material_id", nullable = false)
    private Material material;

    @Column(nullable = false)
    private LocalDateTime fecha = LocalDateTime.now();

    public MaterialConsulta() {
    }

    public MaterialConsulta(Usuario usuario, Material material) {
        this.usuario = usuario;
        this.material = material;
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Material getMaterial() { return material; }
    public LocalDateTime getFecha() { return fecha; }
}
