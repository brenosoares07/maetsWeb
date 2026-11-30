package com.mycompany.maets.controlador;

import com.mycompany.maets.modelo.dao.UsuarioDAO;
import com.mycompany.maets.servico.WebConstante;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(WebConstante.BASE_PATH + "/CadastrarUsuarioControlador")
public class CadastrarUsuarioControlador extends HttpServlet {

    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String nome = request.getParameter("nomeusuario");
        String senha = request.getParameter("senha");
        String email = request.getParameter("email");

        if (nome == null || nome.isBlank() || senha == null || senha.length() < 6) {
            request.setAttribute("mensagem", "Informe usuario e uma senha com pelo menos 6 caracteres.");
            request.getRequestDispatcher("/CadastrarUsuario.jsp").forward(request, response);
            return;
        }
        if (!usuarioDao.cadastrar(nome.trim(), senha, email)) {
            request.setAttribute("mensagem", "Esse nome de usuario ja existe.");
            request.getRequestDispatcher("/CadastrarUsuario.jsp").forward(request, response);
            return;
        }
        request.setAttribute("mensagem", "Usuario cadastrado! Faca login.");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
