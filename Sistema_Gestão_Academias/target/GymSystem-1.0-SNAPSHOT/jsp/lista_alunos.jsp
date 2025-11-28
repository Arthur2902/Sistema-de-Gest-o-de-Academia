<%-- 
    Document   : lista_alunos
    Created on : 18 de nov. de 2025, 15:46:46
    Author     :
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Lista de Alunos</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="nav-bar">
        <a href="${pageContext.request.contextPath}/jsp/dashboard.jsp">Dashboard</a>
        <a href="${pageContext.request.contextPath}/aluno?acao=criar">Novo Aluno</a>
    </div>
    <div class="container">
        <h1>Gerenciamento de Alunos</h1>
        
        <div class="card" style="margin-bottom:20px; padding:10px;">
            <form action="${pageContext.request.contextPath}/aluno" method="get">
                <input type="hidden" name="acao" value="listar"> 
                <label for="busca">Buscar por Nome/E-mail:</label>
                
                <div style="display:flex; gap:10px;">
                    <input type="text" id="busca" name="busca" value="${termoBusca}" placeholder="Digite o nome ou e-mail do aluno..." style="width: auto; flex-grow: 1;">
                    <button type="submit" class="btn">Buscar</button>
                </div>
                
                <c:if test="${not empty termoBusca}">
                    <div style="margin-top:10px; display:flex; justify-content:space-between; align-items:center;">
                        <p>Resultado da busca por: <strong>${termoBusca}</strong>. Encontrados: ${listaAlunos.size()}.</p>
                        <a href="${pageContext.request.contextPath}/aluno?acao=listar" class="btn btn-danger" style="padding: 5px 10px;">Limpar Busca</a>
                    </div>
                </c:if>
            </form>
        </div>

        <table>
            <thead>
                <tr>
                    <th>Nome</th>
                    <th>E-mail</th>
                    <th>Telefone</th>
                    <th>Ações</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="aluno" items="${listaAlunos}">
                    <tr>
                        <td><c:out value="${aluno.nome}"/></td>
                        <td><c:out value="${aluno.email}"/></td>
                        <td><c:out value="${aluno.telefone}"/></td>
                        <td style="white-space: nowrap;">
                            <a href="${pageContext.request.contextPath}/aluno?acao=perfil&id=${aluno.id}" class="btn" style="padding: 5px 10px;">Ver Perfil</a>
                            <a href="${pageContext.request.contextPath}/aluno?acao=editar&id=${aluno.id}" class="btn" style="padding: 5px 10px;">Editar</a>
                            <a href="javascript:if(confirm('Tem certeza que deseja excluir o aluno ${aluno.nome}?')) { window.location.href='${pageContext.request.contextPath}/aluno?acao=excluir&id=${aluno.id}' }" 
                               class="btn btn-danger" style="padding: 5px 10px;">Excluir</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty listaAlunos}">
                    <tr><td colspan="4">Nenhum aluno encontrado<c:if test="${not empty termoBusca}"> para o termo "${termoBusca}"</c:if>.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</body>
</html>