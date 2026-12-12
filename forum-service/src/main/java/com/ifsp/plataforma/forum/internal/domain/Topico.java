package com.ifsp.plataforma.forum.internal.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity (agregado raiz) do Forum: um topico de discussao.
 */
@Entity
@Table(name = "forum_topico")
public class Topico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, length = 5000)
    private String conteudo;

    @Column(nullable = false)
    private Long autorId;

    @Column(length = 60)
    private String categoria;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTopico status = StatusTopico.ABERTO;

    @Column(nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    private LocalDateTime atualizadoEm;

    protected Topico() {
    }

    public Topico(String titulo, String conteudo, Long autorId, String categoria) {
        this.titulo = titulo;
        this.conteudo = conteudo;
        this.autorId = autorId;
        this.categoria = categoria;
    }

    public boolean isAberto() {
        return status == StatusTopico.ABERTO;
    }

    public void editar(String titulo, String conteudo, String categoria) {
        this.titulo = titulo;
        this.conteudo = conteudo;
        this.categoria = categoria;
        this.atualizadoEm = LocalDateTime.now();
    }

    public void fechar() {
        this.status = StatusTopico.FECHADO;
        this.atualizadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getConteudo() { return conteudo; }
    public Long getAutorId() { return autorId; }
    public String getCategoria() { return categoria; }
    public StatusTopico getStatus() { return status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
