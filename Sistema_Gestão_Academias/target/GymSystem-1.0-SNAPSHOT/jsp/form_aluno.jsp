<%-- 
    Document   : form_aluno
    Created on : 18 de nov. de 2025
    Author     : GymSystem
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<c:set var="permiteEdicao" value="${sessionScope.usuarioLogado.admin}" />

<!DOCTYPE html>
<html>
<head>
    <title>
        <c:choose>
            <c:when test="${!permiteEdicao}">Dados do Aluno</c:when>
            <c:when test="${not empty aluno.id}">Editar Aluno</c:when>
            <c:otherwise>Novo Aluno</c:otherwise>
        </c:choose>
    </title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    
    <script>
        // MÁSCARA PARA PESO (DECIMAL(5,2) -> Max 999,99)
        function maskPeso(input) {
            let value = input.value.replace(/\D/g, ""); 
            if (value.length > 5) value = value.substring(0, 5); 
            if (value.length > 2) value = value.replace(/(\d{2})$/, ',$1');
            input.value = value;
        }

        // MÁSCARA PARA ALTURA (DECIMAL(3,2) -> Max 9,99)
        function maskAltura(input) {
            let value = input.value.replace(/\D/g, ""); 
            if (value.length > 3) value = value.substring(0, 3); 
            if (value.length > 2) value = value.replace(/(\d{2})$/, ',$1');
            input.value = value;
        }
        
        // MÁSCARA PARA TELEFONE
        function maskTelefone(input) {
            let value = input.value.replace(/\D/g, ""); 
            if (value.length > 11) value = value.substring(0, 11); 
            let formattedValue = '';
            if (value.length > 0) formattedValue += '(' + value.substring(0, 2);
            if (value.length > 2) {
                if (value.length > 10) formattedValue += ') ' + value.substring(2, 7) + '-' + value.substring(7, 11);
                else if (value.length > 6) formattedValue += ') ' + value.substring(2, 6) + '-' + value.substring(6, 10);
                else if (value.length > 2) formattedValue += ') ' + value.substring(2, value.length);
            }
            input.value = formattedValue;
        }

        // LIMITAR DÍGITOS
        function limitDigits(input, limit) {
             let value = input.value.replace(/\D/g, ""); 
             if (value.length > limit) input.value = value.substring(0, limit);
        }
    </script>
</head>
<body>
    <div class="nav-bar">
        <a href="${pageContext.request.contextPath}/jsp/dashboard.jsp">Dashboard</a>
        
        <c:if test="${permiteEdicao}">
            <a href="${pageContext.request.contextPath}/aluno?acao=listar">Gerenciar Alunos</a>
        </c:if>
    </div>
    <div class="container">
        <h1>
            <c:choose>
                <c:when test="${!permiteEdicao}">Dados Pessoais</c:when>
                <c:when test="${not empty aluno.id}">Editar Aluno</c:when>
                <c:otherwise>Cadastrar Novo Aluno</c:otherwise>
            </c:choose>
        </h1>

        <c:if test="${not empty erro}">
            <div style="background-color: #f8d7da; color: #721c24; border: 1px solid #f5c6cb; padding: 10px; margin-bottom: 15px; border-radius: 4px;">
                <strong>Erro:</strong> ${erro}
            </div>
        </c:if>
                
        <form action="${pageContext.request.contextPath}/aluno" method="post">
            
            <input type="hidden" name="id" value="${aluno.id}">
            
            <label for="nome">Nome Completo:</label>
            <input type="text" id="nome" name="nome" value="${aluno.nome}" required 
                   ${!permiteEdicao ? 'readonly' : ''}>

            <label for="email">E-mail (Login):</label>
            <input type="email" id="email" name="email" value="${aluno.email}" required
                   ${!permiteEdicao ? 'readonly' : ''}>
            
            <c:if test="${permiteEdicao && empty aluno.id}">
                <label for="senha">Senha de Acesso (Para o Aluno):</label>
                <input type="password" id="senha" name="senha" required placeholder="Crie uma senha inicial">
            </c:if>
            
            <div style="display:flex; gap:20px;">
                <div style="flex:1;">
                    <label for="idade">Idade:</label>
                    <input type="number" id="idade" name="idade" value="${aluno.idade}" required
                           oninput="limitDigits(this, 3)" ${!permiteEdicao ? 'readonly' : ''}>
                </div>
                
                <div style="flex:1;">
                    <label for="sexo">Sexo:</label>
                    <select id="sexo" name="sexo" required ${!permiteEdicao ? 'disabled' : ''}>
                        <option value="">Selecione</option>
                        <option value="M" <c:if test="${aluno.sexo == 'M'}">selected</c:if>>Masculino</option>
                        <option value="F" <c:if test="${aluno.sexo == 'F'}">selected</c:if>>Feminino</option>
                    </select>
                </div>
                
                <div style="flex:1;">
                    <label for="peso">Peso (kg):</label>
                    <input type="text" id="peso" name="peso" value="${aluno.peso}" required
                           oninput="maskPeso(this)" inputmode="numeric" placeholder="Ex: 105,10"
                           ${!permiteEdicao ? 'readonly' : ''}>
                </div>
                <div style="flex:1;">
                    <label for="altura">Altura (m):</label>
                    <input type="text" id="altura" name="altura" value="${aluno.altura}" required
                           oninput="maskAltura(this)" inputmode="numeric" placeholder="Ex: 1,75"
                           ${!permiteEdicao ? 'readonly' : ''}>
                </div>
            </div>

            <label for="endereco">Endereço Completo:</label>
            <input type="text" id="endereco" name="endereco" value="${aluno.endereco}"
                   ${!permiteEdicao ? 'readonly' : ''}>
            
            <div style="display:flex; gap:20px;">
                <div style="flex:1;">
                    <label for="telefone">Telefone:</label>
                    <input type="text" id="telefone" name="telefone" value="${aluno.telefone}"
                           oninput="maskTelefone(this)" inputmode="tel" placeholder="(99) 99999-9999"
                           ${!permiteEdicao ? 'readonly' : ''}>
                </div>
                <div style="flex:1;">
                    <label for="telefone_emergencia">Telefone de Emergência:</label>
                    <input type="text" id="telefone_emergencia" name="telefone_emergencia" value="${aluno.telefoneEmergencia}"
                           oninput="maskTelefone(this)" inputmode="tel" placeholder="(99) 99999-9999"
                           ${!permiteEdicao ? 'readonly' : ''}>
                </div>
            </div>

            <label for="frequencia">Frequência Semanal (1 a 7):</label>
            <select id="frequencia" name="frequencia" required ${!permiteEdicao ? 'disabled' : ''}>
                <c:forEach begin="1" end="7" var="i">
                    <option value="${i}" <c:if test="${aluno.frequenciaSemanal == i}">selected</c:if>>${i} vezes</option>
                </c:forEach>
            </select>
            
            <br><br>
            
            <c:if test="${permiteEdicao}">
                <button type="submit" class="btn">
                    <c:out value="${not empty aluno.id ? 'Salvar Edição' : 'Cadastrar Aluno'}"/>
                </button>
                <a href="${pageContext.request.contextPath}/aluno?acao=listar" class="btn btn-danger">Cancelar</a>
            </c:if>
            
            <c:if test="${!permiteEdicao}">
                <a href="${pageContext.request.contextPath}/jsp/dashboard.jsp" class="btn">Voltar ao Dashboard</a>
            </c:if>
            
        </form>
    </div>
</body>
</html>