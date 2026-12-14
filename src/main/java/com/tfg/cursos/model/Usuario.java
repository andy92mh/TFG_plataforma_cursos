
package com.tfg.cursos.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tfg.cursos.model.NivelUsuario;
import com.tfg.cursos.model.PreferenciaDuracion;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(unique = true, nullable = false)
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Rol rol;

    // Nuevo: nivel de conocimientos del usuario
    @Enumerated(EnumType.STRING)
    private NivelUsuario nivel;

    // Nuevo: preferencia de duración de los cursos
    @Enumerated(EnumType.STRING)
    private PreferenciaDuracion preferenciaDuracion;

    // Nuevo: intereses asociados al usuario
    @ManyToMany
    @JoinTable(
            name = "usuario_intereses",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "interes_id")
    )
    private Set<Interes> intereses = new HashSet<>();

    public Usuario() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Rol getRol() {
        return rol;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }

    public NivelUsuario getNivel() {
        return nivel;
    }

    public void setNivel(NivelUsuario nivel) {
        this.nivel = nivel;
    }

    public PreferenciaDuracion getPreferenciaDuracion() {
        return preferenciaDuracion;
    }

    public void setPreferenciaDuracion(PreferenciaDuracion preferenciaDuracion) {
        this.preferenciaDuracion = preferenciaDuracion;
    }

    public Set<Interes> getIntereses() {
        return intereses;
    }

    public void setIntereses(Set<Interes> intereses) {
        this.intereses = intereses;
    }
}
