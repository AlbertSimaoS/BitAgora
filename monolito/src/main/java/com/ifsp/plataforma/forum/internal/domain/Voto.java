package com.ifsp.plataforma.forum.internal.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "forum_voto", uniqueConstraints = @UniqueConstraint(
        name = "uk_forum_voto_resposta_usuario", columnNames = {"resposta_id", "usuario_id"}))
public class Voto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resposta_id", nullable = false)
    private Long respostaId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(nullable = false)
    private boolean positivo;

    protected Voto() {
    }

    public Voto(Long respostaId, Long usuarioId, boolean positivo) {
        this.respostaId = respostaId;
        this.usuarioId = usuarioId;
        this.positivo = positivo;
    }

    public int sinal() { return positivo ? 1 : -1; }
    public boolean isPositivo() { return positivo; }
    public void alterar(boolean positivo) { this.positivo = positivo; }
}
