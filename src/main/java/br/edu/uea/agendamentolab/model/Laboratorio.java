package br.edu.uea.agendamentolab.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "laboratorios")
public class Laboratorio {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Informe o código do laboratório")
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @NotBlank(message = "Informe o nome do laboratório")
    @Column(nullable = false, length = 120)
    private String nome;

    @NotBlank(message = "Informe o bloco ou prédio")
    @Column(nullable = false, length = 50)
    private String bloco;

    @NotNull(message = "Informe a capacidade")
    @Min(value = 1, message = "A capacidade deve ser de pelo menos 1 lugar")
    @Column(nullable = false)
    private Integer capacidade;

    @Column(nullable = false)
    private Boolean usoDiscenteLiberado = true;

    @Column(nullable = false)
    private Boolean ativo = true;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "laboratorio_recursos",
        joinColumns = @JoinColumn(name = "laboratorio_id"),
        inverseJoinColumns = @JoinColumn(name = "recurso_id")
    )
    private Set<Recurso> recursos = new HashSet<>();

    public Laboratorio() {
    }

    public Laboratorio(
        String codigo,
        String nome,
        String bloco,
        Integer capacidade,
        Boolean usoDiscenteLiberado,
        Boolean ativo
    ) {
        this.codigo = codigo;
        this.nome = nome;
        this.bloco = bloco;
        this.capacidade = capacidade;
        this.usoDiscenteLiberado = usoDiscenteLiberado;
        this.ativo = ativo;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getBloco() {
        return bloco;
    }

    public void setBloco(String bloco) {
        this.bloco = bloco;
    }

    public Integer getCapacidade() {
        return capacidade;
    }

    public void setCapacidade(Integer capacidade) {
        this.capacidade = capacidade;
    }

    public Boolean getUsoDiscenteLiberado() {
        return usoDiscenteLiberado;
    }

    public void setUsoDiscenteLiberado(Boolean usoDiscenteLiberado) {
        this.usoDiscenteLiberado = usoDiscenteLiberado;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public Set<Recurso> getRecursos() {
        return recursos;
    }

    public void setRecursos(Set<Recurso> recursos) {
        this.recursos = recursos;
    }
}
