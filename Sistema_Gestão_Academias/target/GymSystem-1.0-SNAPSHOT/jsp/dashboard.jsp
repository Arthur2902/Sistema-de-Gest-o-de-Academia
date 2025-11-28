<%-- 
    Document   : dashboard
    Created on : 18 de nov. de 2025, 15:21:55
    Author     :
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!DOCTYPE html>
<html>
<head><title>Dashboard</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css"></head>
<body>
    <div class="nav-bar">
        <span>Olá, ${sessionScope.usuarioLogado.nome} (${sessionScope.usuarioLogado.perfil})</span>
        <a href="${pageContext.request.contextPath}/auth?acao=logout">Sair</a>
    </div>
    <div class="container">
        <h1>Painel de Controle</h1>
        
        <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 20px;">
            
            <c:if test="${sessionScope.usuarioLogado.perfil == 'ADMIN'}">
                <div class="card">
                    <h3>Gerenciar Alunos</h3>
                    <p>Cadastre, edite e inative alunos.</p>
                    <a href="${pageContext.request.contextPath}/aluno?acao=listar" class="btn">Acessar</a>
                </div>
                <div class="card">
                    <h3>Novo Cadastro</h3>
                    <p>Adicione um novo aluno e seu acesso.</p>
                    <a href="${pageContext.request.contextPath}/aluno?acao=criar" class="btn">Cadastrar</a>
                </div>
            </c:if>
            
            <c:if test="${sessionScope.usuarioLogado.perfil == 'ALUNO'}">
                <div class="card">
                    <h3>Meu Perfil</h3>
                    <p>Veja seus dados e histórico.</p>
                    <a href="${pageContext.request.contextPath}/aluno?acao=perfil&id=${sessionScope.usuarioLogado.alunoId}" class="btn">Meus Dados</a>
                </div>
                <div class="card">
                    <h3>Meus Treinos</h3>
                    <p>Visualize sua ficha de exercícios.</p>
                    <a href="${pageContext.request.contextPath}/ficha?acao=listar&alunoId=${sessionScope.usuarioLogado.alunoId}" class="btn">Ver Treino</a>
                </div>
            </c:if>
            
        </div>
    </div>
</body>
</html>