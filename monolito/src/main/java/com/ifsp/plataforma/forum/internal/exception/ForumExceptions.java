package com.ifsp.plataforma.forum.internal.exception;

public final class ForumExceptions {

    private ForumExceptions() {
    }

    /** 404 */
    public static class RecursoNaoEncontradoException extends RuntimeException {
        public RecursoNaoEncontradoException(String msg) { super(msg); }
    }

    /** 422 - violacao de regra de negocio */
    public static class RegraNegocioException extends RuntimeException {
        public RegraNegocioException(String msg) { super(msg); }
    }

    /** 403 - usuario sem permissao sobre o recurso */
    public static class AcessoNegadoException extends RuntimeException {
        public AcessoNegadoException(String msg) { super(msg); }
    }
}
