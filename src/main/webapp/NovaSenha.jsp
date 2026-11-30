<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
    <head><meta charset="UTF-8"><title>Nova senha</title></head>
    <%@include file="Menu.jsp"%>
    <body>
        <h1>Cadastrar nova senha</h1>
        <c:choose>
            <c:when test="${not empty token}">
                <form method="post" action="${pageContext.request.contextPath}${URL_BASE}/RecuperarSenhaControlador">
                    <input type="hidden" name="opcao" value="redefinir"/>
                    <input type="hidden" name="token" value="${token}"/>
                    <p><label>Nova senha:</label> <input type="password" name="senha" minlength="6" required/></p>
                    <p><label>Confirmar senha:</label> <input type="password" name="confirmar" minlength="6" required/></p>
                    <input type="submit" value="Salvar nova senha"/>
                </form>
            </c:when>
            <c:otherwise><p>Abra esta pagina pelo link enviado ao seu e-mail.</p></c:otherwise>
        </c:choose>
        <h2>${mensagem}</h2>
    </body>
</html>
