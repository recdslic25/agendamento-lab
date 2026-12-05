package br.edu.uea.agendamentolab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Informe o nome do usuário")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "Informe o e-mail institucional")
    @Email(message = "Formato de e-mail inválido")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @NotBlank(message = "Informe a matrícula")
    @Column(nullable = false, unique = true, length = 30)
    private String matricula;

    @NotNull(message = "Informe o perfil do usuário")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PerfilUsuario perfil;

    public Usuario() {
    }

    public Usuario(String nome, String email, String matricula, PerfilUsuario perfil) {
        this.nome = nome;
        this.email = email;
        this.matricula = matricula;
        this.perfil = perfil;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }
}
