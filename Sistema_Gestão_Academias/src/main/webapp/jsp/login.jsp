<%-- 
    Document   : login
    Created on : 18 de nov. de 2025, 13:20:48
    Author     :
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><title>Login - GymSystem</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body style="display:flex; justify-content:center; align-items:center; height:100vh;">
    <div class="container" style="width:300px;">
        <h2 style="text-align:center">Acesso Academia</h2>
        <form action="${pageContext.request.contextPath}/auth" method="post">
            <input type="hidden" name="acao" value="login">
            <label>Email:</label>
            <input type="email" name="email" required>
            <label>Senha:</label>
            <input type="password" name="senha" required>
            <br><br>
            <button type="submit" class="btn" style="width:100%">Entrar</button>
        </form>
        <p style="color:red; text-align:center;">${erro}</p>
    </div>
</body>
</html>