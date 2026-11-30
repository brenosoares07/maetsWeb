<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head><meta charset="UTF-8"><title>Esqueci minha senha</title></head>
    <%@include file="Menu.jsp"%>
    <body>
        <h1>Esqueci minha senha</h1>
        <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/RecuperarSenhaControlador">
            <input type="hidden" name="opcao" value="solicitar"/>
            <p><label>E-mail cadastrado:</label> <input type="email" name="email" required/></p>
            <input type="submit" value="Enviar link"/>
        </form>
        <p><a href="${pageContext.request.contextPath}/login.jsp">Voltar ao login</a></p>
        <h2>${mensagem}</h2>
    </body>
</html>
