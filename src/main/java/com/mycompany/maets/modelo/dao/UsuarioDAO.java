package com.mycompany.maets.modelo.dao;

import com.mycompany.maets.modelo.entidade.Usuario;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.nio.charset.StandardCharsets;
import org.mindrot.jbcrypt.BCrypt;

/**
 * Operacoes de usuario: cadastro (com hash BCrypt), busca, verificacao de senha,
 * atualizacao de senha e tokens de recuperacao de senha.
 */
public class UsuarioDAO extends GenericoDAO<Usuario> {

    /** Validade do token de recuperacao, em minutos. */
    public static final int VALIDADE_TOKEN_MINUTOS = 30;

    private final ConnectionFactory cf = ConnectionFactory.getInstance();

    /** Cadastra o usuario gerando o hash BCrypt da senha. Retorna false se o nome ja existir. */
    public boolean cadastrar(String nomeusuario, String senhaPura, String email) {
        if (buscarPorNomeUsuario(nomeusuario) != null) return false;
        String hash = BCrypt.hashpw(senhaPura, BCrypt.gensalt(10));
        save("INSERT INTO usuario(nomeusuario, senhahash, email) VALUES(?,?,?)", nomeusuario, hash, email);
        return true;
    }

    public Usuario buscarPorNomeUsuario(String nomeusuario) {
        return buscarPorId("SELECT * FROM usuario WHERE nomeusuario=?", new UsuarioRowMapper(), nomeusuario);
    }

    public Usuario buscarPorEmail(String email) {
        return buscarPorId("SELECT * FROM usuario WHERE email=? LIMIT 1", new UsuarioRowMapper(), email);
    }

    /** Busca o usuario e confere a senha com BCrypt.checkpw. Retorna null se invalido. */
    public Usuario autenticar(String nomeusuario, String senhaPura) {
        Usuario u = buscarPorNomeUsuario(nomeusuario);
        if (u == null || senhaPura == null) return null;
        return BCrypt.checkpw(senhaPura, u.getSenhahash()) ? u : null;
    }

    /** Gera um novo hash BCrypt e atualiza a senha. */
    public void atualizarSenha(int idUsuario, String novaSenhaPura) {
        String hash = BCrypt.hashpw(novaSenhaPura, BCrypt.gensalt(10));
        save("UPDATE usuario SET senhahash=? WHERE id=?", hash, idUsuario);
    }

    // ---------------- Recuperacao de senha ----------------

    /**
     * Gera um token aleatorio e unico, salva apenas o hash SHA-256 dele no banco
     * com prazo de validade, e retorna o token original (que vai no link do e-mail).
     */
    public String gerarTokenRecuperacao(int idUsuario) {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        String token = sb.toString();
        Timestamp expira = new Timestamp(System.currentTimeMillis() + VALIDADE_TOKEN_MINUTOS * 60_000L);
        // invalida tokens anteriores ainda abertos desse usuario
        save("UPDATE token_recuperacao SET usado=1 WHERE fk_id_usuario=? AND usado=0", idUsuario);
        save("INSERT INTO token_recuperacao(fk_id_usuario, token_hash, expira_em, usado) VALUES(?,?,?,0)",
                idUsuario, sha256(token), expira);
        return token;
    }

    /** Retorna o id do usuario se o token existir, nao estiver usado e nao estiver expirado; senao null. */
    public Integer validarToken(String token) {
        if (token == null || token.isEmpty()) return null;
        String sql = "SELECT fk_id_usuario FROM token_recuperacao WHERE token_hash=? AND usado=0 AND expira_em > NOW()";
        try (Connection con = cf.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sha256(token));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Marca o token como usado (nao pode ser reutilizado). */
    public void invalidarToken(String token) {
        save("UPDATE token_recuperacao SET usado=1 WHERE token_hash=?", sha256(token));
    }

    private static String sha256(String s) {
        try {
            byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    static class UsuarioRowMapper implements RowMapper<Usuario> {
        @Override
        public Usuario mapRow(ResultSet rs) throws SQLException {
            Usuario u = new Usuario();
            u.setId(rs.getInt("id"));
            u.setNomeusuario(rs.getString("nomeusuario"));
            u.setSenhahash(rs.getString("senhahash"));
            u.setEmail(rs.getString("email"));
            return u;
        }
    }
}
