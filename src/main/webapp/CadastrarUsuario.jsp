<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head><meta charset="UTF-8"><title>Cadastrar Usuario</title></head>
    <%@include file="Menu.jsp"%>
    <body>
        <h1>Cadastrar Usuario</h1>
        <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/CadastrarUsuarioControlador">
            <p><label>Usuario:</label> <input type="text" name="nomeusuario" required/></p>
            <p><label>Senha:</label> <input type="password" name="senha" minlength="6" required/></p>
            <p><label>E-mail:</label> <input type="email" name="email" required/></p>
            <input type="submit" value="Cadastrar"/>
        </form>
        <p><a href="${pageContext.request.contextPath}/login.jsp">Voltar ao login</a></p>
        <h2>${mensagem}</h2>
    </body>
</html>
