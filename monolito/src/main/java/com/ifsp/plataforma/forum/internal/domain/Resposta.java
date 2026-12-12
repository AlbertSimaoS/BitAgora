package com.ifsp.plataforma.forum.internal.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity: resposta a um topico do Forum.
 * Referencia o topico apenas pelo ID (sem relacionamento JPA cruzando agregados).
 */
@Entity
@Table(name = "forum_resposta")
public class Resposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long topicoId;

    @Column(nullable = false)
    private Long autorId;

    @Column(nullable = false, length = 5000)
    private String conteudo;

    @Column(nullable = false)
    private boolean aceita = false;

    @Column(nullable = false)
    private int votos = 0;

    @Column(nullable = false)
    private LocalDateTime criadoEm = LocalDateTime.now();

    protected Resposta() {
    }

    public Resposta(Long topicoId, Long autorId, String conteudo) {
        this.topicoId = topicoId;
        this.autorId = autorId;
        this.conteudo = conteudo;
    }

    public void aceitar() { this.aceita = true; }
    public void desmarcarAceita() { this.aceita = false; }
    public void votar(boolean positivo) { this.votos += positivo ? 1 : -1; }

    public Long getId() { return id; }
    public Long getTopicoId() { return topicoId; }
    public Long getAutorId() { return autorId; }
    public String getConteudo() { return conteudo; }
    public boolean isAceita() { return aceita; }
    public int getVotos() { return votos; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
