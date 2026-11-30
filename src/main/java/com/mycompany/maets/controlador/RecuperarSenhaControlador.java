package com.mycompany.maets.controlador;

import com.mycompany.maets.modelo.dao.UsuarioDAO;
import com.mycompany.maets.modelo.entidade.Usuario;
import com.mycompany.maets.servico.EmailServico;
import com.mycompany.maets.servico.WebConstante;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Fluxo "Esqueci minha senha":
 *  POST opcao=solicitar  -> verifica e-mail, gera token, envia link por e-mail
 *  GET  ?token=...       -> valida token e mostra NovaSenha.jsp
 *  POST opcao=redefinir  -> valida token, gera novo hash BCrypt, atualiza senha, invalida token
 */
@WebServlet(WebConstante.BASE_PATH + "/RecuperarSenhaControlador")
public class RecuperarSenhaControlador extends HttpServlet {

    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        if (usuarioDao.validarToken(token) == null) {
            request.setAttribute("mensagem", "Link invalido, expirado ou ja utilizado. Solicite um novo.");
            request.getRequestDispatcher("/EsqueciSenha.jsp").forward(request, response);
            return;
        }
        request.setAttribute("token", token);
        request.getRequestDispatcher("/NovaSenha.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String opcao = request.getParameter("opcao");
        if ("redefinir".equals(opcao)) redefinir(request, response);
        else solicitar(request, response);
    }

    private void solicitar(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = request.getParameter("email");
        Usuario u = (email == null || email.isBlank()) ? null : usuarioDao.buscarPorEmail(email.trim());

        if (u != null) {
            String token = usuarioDao.gerarTokenRecuperacao(u.getId());
            String base = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort()
                    + request.getContextPath();
            String link = base + WebConstante.BASE_PATH + "/RecuperarSenhaControlador?token="
                    + URLEncoder.encode(token, StandardCharsets.UTF_8);
            String corpo = "<p>Ola, " + u.getNomeusuario() + ".</p>"
                    + "<p>Clique no link abaixo para cadastrar uma nova senha (valido por "
                    + UsuarioDAO.VALIDADE_TOKEN_MINUTOS + " minutos, uso unico):</p>"
                    + "<p><a href=\"" + link + "\">" + link + "</a></p>"
                    + "<p>Se voce nao pediu isso, ignore este e-mail.</p>";
            try {
                EmailServico.enviar(u.getEmail(), "MAETS - Recuperacao de senha", corpo);
            } catch (Exception e) {
                e.printStackTrace();
                System.out.println("[MAETS] Falha no envio de e-mail. Link de recuperacao: " + link);
                request.setAttribute("mensagem", "Nao foi possivel enviar o e-mail. Verifique a configuracao do EmailServico.");
                request.getRequestDispatcher("/EsqueciSenha.jsp").forward(request, response);
                return;
            }
        }
        // mesma resposta exista ou nao o e-mail (nao revela quais e-mails estao cadastrados)
        request.setAttribute("mensagem", "Se o e-mail estiver cadastrado, voce recebera um link de recuperacao.");
        request.getRequestDispatcher("/EsqueciSenha.jsp").forward(request, response);
    }

    private void redefinir(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        String senha = request.getParameter("senha");
        String confirmar = request.getParameter("confirmar");

        Integer idUsuario = usuarioDao.validarToken(token);
        if (idUsuario == null) {
            request.setAttribute("mensagem", "Link invalido, expirado ou ja utilizado. Solicite um novo.");
            request.getRequestDispatcher("/EsqueciSenha.jsp").forward(request, response);
            return;
        }
        if (senha == null || senha.length() < 6 || !senha.equals(confirmar)) {
            request.setAttribute("token", token);
            request.setAttribute("mensagem", "As senhas devem ser iguais e ter pelo menos 6 caracteres.");
            request.getRequestDispatcher("/NovaSenha.jsp").forward(request, response);
            return;
        }
        usuarioDao.atualizarSenha(idUsuario, senha);
        usuarioDao.invalidarToken(token);
        request.setAttribute("mensagem", "Senha alterada com sucesso! Faca login.");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
