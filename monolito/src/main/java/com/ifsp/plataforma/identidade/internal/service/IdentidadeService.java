package com.ifsp.plataforma.identidade.internal.service;

import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.CadastroRequest;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.LoginResponse;
import com.ifsp.plataforma.identidade.internal.dto.IdentidadeDtos.UsuarioResponse;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

// Autenticação didática em memória
@Service
public class IdentidadeService {

    private static final int ITERACOES_PBKDF2 = 160_000;
    private static final int TAMANHO_HASH_BITS = 256;
    private static final long TOKEN_TTL_SEGUNDOS = Duration.ofHours(8).toSeconds();

    private final SecureRandom random = new SecureRandom();
    private final AtomicLong proximoId = new AtomicLong(1000);
    private final ConcurrentHashMap<String, Conta> contasPorEmail = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Conta> contasPorId = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Sessao> sessoesPorToken = new ConcurrentHashMap<>();

    public synchronized UsuarioResponse cadastrar(CadastroRequest request) {
        String email = normalizarEmail(request.email());
        if (contasPorEmail.containsKey(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe uma conta com este e-mail.");
        }
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        byte[] hash = derivarSenha(request.senha().toCharArray(), salt);
        Conta conta = new Conta(proximoId.incrementAndGet(), request.nome().trim(), email, salt, hash);
        contasPorEmail.put(email, conta);
        contasPorId.put(conta.id(), conta);
        return resposta(conta);
    }

    public LoginResponse entrar(String emailInformado, String senhaInformada) {
        String email = normalizarEmail(emailInformado);
        Conta conta = contasPorEmail.get(email);
        if (conta == null || !senhaCorreta(senhaInformada, conta)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.");
        }

        byte[] tokenBytes = new byte[32];
        random.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        Instant expiraEm = Instant.now().plusSeconds(TOKEN_TTL_SEGUNDOS);
        sessoesPorToken.put(token, new Sessao(conta.id(), expiraEm));
        return new LoginResponse("Bearer", token, TOKEN_TTL_SEGUNDOS, resposta(conta));
    }

    public Optional<Long> resolverToken(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        Sessao sessao = sessoesPorToken.get(token);
        if (sessao == null) return Optional.empty();
        if (!sessao.expiraEm().isAfter(Instant.now())) {
            sessoesPorToken.remove(token, sessao);
            return Optional.empty();
        }
        return Optional.of(sessao.usuarioId());
    }

    public UsuarioResponse buscarUsuario(Long id) {
        Conta conta = contasPorId.get(id);
        if (conta == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário autenticado não existe.");
        }
        return resposta(conta);
    }

    private boolean senhaCorreta(String senha, Conta conta) {
        byte[] tentativa = derivarSenha(senha.toCharArray(), conta.salt());
        return MessageDigest.isEqual(conta.hashSenha(), tentativa);
    }

    private byte[] derivarSenha(char[] senha, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES_PBKDF2, TAMANHO_HASH_BITS);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Não foi possível validar a senha nesta JVM.", e);
        } finally {
            spec.clearPassword();
            java.util.Arrays.fill(senha, '\0');
        }
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private UsuarioResponse resposta(Conta conta) {
        return new UsuarioResponse(conta.id(), conta.nome(), conta.email());
    }

    private record Conta(Long id, String nome, String email, byte[] salt, byte[] hashSenha) {
    }

    private record Sessao(Long usuarioId, Instant expiraEm) {
    }
}
