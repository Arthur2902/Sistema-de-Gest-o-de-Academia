<%--
    Document :
    Página de Perfil do Aluno
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %> 
<!DOCTYPE html>
<html>
<head>
    <title>Perfil do Aluno</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <div class="nav-bar"><a href="${pageContext.request.contextPath}/jsp/dashboard.jsp">Voltar ao Dashboard</a></div>
    <div class="container">
        <h1>Perfil: ${aluno.nome}</h1>
        
        <div style="display:flex; justify-content:space-between; align-items: flex-start;">
            <div style="flex: 1; margin-right: 20px;">
                <p><strong>Email:</strong> ${aluno.email}</p>
                <p><strong>Telefone:</strong> ${aluno.telefone}</p>
                <p><strong>Sexo:</strong> ${aluno.sexo == 'M' ? 'Masculino' : 'Feminino'}</p>
                <p><strong>Altura:</strong> ${aluno.altura} m</p>
                <p><strong>Peso:</strong> ${aluno.peso} kg</p>
                <p><strong>Idade:</strong> ${aluno.idade} anos</p>
            </div>
            
            <div style="display:flex; gap:15px;">
                <div style="background:#e3f2fd; padding:15px; border-radius:8px; text-align: center; min-width: 140px;">
                    <h3>IMC: <fmt:formatNumber value="${aluno.imc}" pattern="#0.00"/></h3>
                    <h2 style="color:${aluno.classificacaoImc == 'Peso normal' ? 'green' : 'orange'}">
                        ${aluno.classificacaoImc}
                    </h2>
                </div>

                <div style="background:#fff3e0; padding:15px; border-radius:8px; text-align: center; min-width: 140px;">
                    <h3>TMB</h3>
                    <h2 style="color:#e65100;">
                        <fmt:formatNumber value="${aluno.tmb}" pattern="#,##0"/> kcal
                    </h2>
                    <small style="display:block; margin-top:5px; font-size:0.85em; color:#666;">Metabolismo Basal</small>
                </div>
            </div>
        </div>
        
        <hr>
        <h3>Ações</h3>
        
        <a href="${pageContext.request.contextPath}/ficha?acao=listar&alunoId=${aluno.id}" class="btn">
            <c:choose>
                <c:when test="${sessionScope.usuarioLogado.admin}">
                    Gerenciar Fichas de Treino
                </c:when>
                <c:otherwise>
                    Ficha de Treino
                </c:otherwise>
            </c:choose>
        </a>

        <a href="${pageContext.request.contextPath}/aluno?acao=editar&id=${aluno.id}" class="btn">
            <c:choose>
                <c:when test="${sessionScope.usuarioLogado.admin}">
                    Editar Dados
                </c:when>
                <c:otherwise>
                    Dados Pessoais
                </c:otherwise>
            </c:choose>
        </a>
        
        <c:if test="${sessionScope.usuarioLogado.admin}">
            <hr>
            <h2>Histórico de Alterações (Auditoria)</h2>
            
            <c:choose>
                <c:when test="${not empty historicoAluno}">
                    <table>
                        <thead>
                            <tr>
                                <th style="width: 15%;">Data/Hora</th>
                                <th style="width: 15%;">Tipo</th>
                                <th>Descrição Detalhada</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="item" items="${historicoAluno}">
                                <tr>
                                    <td><fmt:formatDate value="${item.dataHora}" pattern="dd/MM/yyyy HH:mm"/></td>
                                    
                                    <td style="font-weight:bold; 
                                        color:${item.tipo == 'CADASTRO' || item.tipo == 'TREINO_ADD' ? 'green' : 
                                               (item.tipo == 'EXCLUSÃO' || item.tipo == 'TREINO_DEL' ? 'red' : 'orange')}">
                                        <c:out value="${item.tipo}"/>
                                    </td>
                                    
                                    <td><c:out value="${item.descricao}"/></td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:when>
                <c:otherwise>
                    <p>Nenhuma alteração registrada para este aluno.</p>
                </c:otherwise>
            </c:choose>
        </c:if>
        
    </div>
</body>
</html>