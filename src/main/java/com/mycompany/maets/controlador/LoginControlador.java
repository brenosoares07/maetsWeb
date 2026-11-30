package com.mycompany.maets.controlador;

import com.mycompany.maets.modelo.dao.UsuarioDAO;
import com.mycompany.maets.modelo.entidade.Usuario;
import com.mycompany.maets.servico.WebConstante;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(WebConstante.BASE_PATH + "/LoginControlador")
public class LoginControlador extends HttpServlet {

    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    /** POST = login: busca usuario, verifica senha com BCrypt e cria a sessao. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String nomeusuario = request.getParameter("nomeusuario");
        String senha = request.getParameter("senha");

        Usuario u = usuarioDao.autenticar(nomeusuario, senha);
        if (u == null) {
            request.setAttribute("mensagem", "Usuario ou senha invalidos.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }
        // descarta sessao antiga (evita fixacao de sessao) e cria uma nova
        HttpSession antiga = request.getSession(false);
        if (antiga != null) antiga.invalidate();
        HttpSession sessao = request.getSession(true);
        u.setSenhahash(null); // nao guardar o hash na sessao
        sessao.setAttribute("usuarioLogado", u);
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    /** GET = logout: encerra a sessao. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession sessao = request.getSession(false);
        if (sessao != null) sessao.invalidate();
        response.sendRedirect(request.getContextPath() + "/login.jsp?saiu=1");
    }
}
