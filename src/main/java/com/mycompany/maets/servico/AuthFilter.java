package com.mycompany.maets.servico;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Intercepta todas as requisicoes. Se a pagina nao for publica e nao houver
 * "usuarioLogado" na sessao, redireciona para o login.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final String[] PUBLICAS = {
        "/login.jsp",
        "/CadastrarUsuario.jsp",
        "/EsqueciSenha.jsp",
        "/NovaSenha.jsp",
        WebConstante.BASE_PATH + "/LoginControlador",
        WebConstante.BASE_PATH + "/CadastrarUsuarioControlador",
        WebConstante.BASE_PATH + "/RecuperarSenhaControlador"
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String caminho = request.getRequestURI().substring(request.getContextPath().length());

        boolean publica = caminho.startsWith("/css/");
        for (String p : PUBLICAS) {
            if (caminho.equals(p)) { publica = true; break; }
        }

        HttpSession sessao = request.getSession(false);
        boolean logado = sessao != null && sessao.getAttribute("usuarioLogado") != null;

        if (publica || logado) {
            chain.doFilter(req, res);
        } else {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
        }
    }
}
