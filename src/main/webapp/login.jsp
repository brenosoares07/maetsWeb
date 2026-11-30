<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head><meta charset="UTF-8"><title>Login</title></head>
    <%@include file="Menu.jsp"%>
    <body>
        <h1>Login</h1>
        <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/LoginControlador">
            <p><label>Usuario:</label> <input type="text" name="nomeusuario" required/></p>
            <p><label>Senha:</label> <input type="password" name="senha" required/></p>
            <input type="submit" value="Entrar"/>
        </form>
        <p><a href="${pageContext.request.contextPath}/EsqueciSenha.jsp">Esqueci minha senha</a></p>
        <p><a href="${pageContext.request.contextPath}/CadastrarUsuario.jsp">Cadastrar novo usuario</a></p>
        <c:if test="${param.saiu == '1'}"><h2>Voce saiu do sistema.</h2></c:if>
        <h2>${mensagem}</h2>
    </body>
</html>
