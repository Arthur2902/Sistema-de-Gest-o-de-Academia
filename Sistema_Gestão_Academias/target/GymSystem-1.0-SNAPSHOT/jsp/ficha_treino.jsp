<%-- 
    Document   : ficha_treino
    Created on : 18 de nov. de 2025, 15:47:22
    Author     :
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Ficha de Treino - ${aluno.nome}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    
    <script>
        // Função para limitar a quantidade de dígitos
        function limitDigits(input, limit) {
             // Remove caracteres não numéricos
             let value = input.value.replace(/\D/g, ""); 
             
             // Corta a string se exceder o limite
             if (value.length > limit) {
                value = value.substring(0, limit);
             }
             
             input.value = value;
        }
    </script>
</head>
<body>
    <div class="nav-bar">
        <a href="${pageContext.request.contextPath}/jsp/dashboard.jsp">Dashboard</a>
        <a href="${pageContext.request.contextPath}/aluno?acao=perfil&id=${aluno.id}">Voltar ao Perfil</a>
    </div>
    <div class="container">
        <h1>Ficha de Treino de: ${aluno.nome}</h1>
        <p>Preencha o formulário abaixo para adicionar ou editar um exercício na ficha.</p>
        
        <div class="card" style="border-left: 5px solid #00c04b;">
            <h3 style="color:#00c04b;">${exercicioEdicao != null ? 'Editar Exercício' : 'Adicionar Novo Exercício'}</h3>
            <form action="${pageContext.request.contextPath}/ficha" method="post">
                
                <input type="hidden" name="alunoId" value="${aluno.id}">
                <input type="hidden" name="id" value="${exercicioEdicao.id}">

                <div style="display:grid; grid-template-columns: 1fr 1fr; gap:10px;">
                    <div>
                        <label for="diaSemana">Dia da Semana:</label>
                        <select name="diaSemana" id="diaSemana" required>
                            <c:set var="currentDia" value="${exercicioEdicao.diaSemana}" />
                            <option value="Segunda" <c:if test="${currentDia == 'Segunda'}">selected</c:if>>Segunda</option>
                            <option value="Terça" <c:if test="${currentDia == 'Terça'}">selected</c:if>>Terça</option>
                            <option value="Quarta" <c:if test="${currentDia == 'Quarta'}">selected</c:if>>Quarta</option>
                            <option value="Quinta" <c:if test="${currentDia == 'Quinta'}">selected</c:if>>Quinta</option>
                            <option value="Sexta" <c:if test="${currentDia == 'Sexta'}">selected</c:if>>Sexta</option>
                            <option value="Sábado" <c:if test="${currentDia == 'Sábado'}">selected</c:if>>Sábado</option>
                            <option value="Domingo" <c:if test="${currentDia == 'Domingo'}">selected</c:if>>Domingo</option>
                        </select>
                    </div>
                    <div>
                        <label for="agrupamentoMuscular">Grupo Muscular:</label>
                        <select name="agrupamentoMuscular" id="agrupamentoMuscular" required>
                            <c:set var="currentGrupo" value="${exercicioEdicao.agrupamentoMuscular}" />
                            <option value="Peito" <c:if test="${currentGrupo == 'Peito'}">selected</c:if>>Peito</option>
                            <option value="Costas" <c:if test="${currentGrupo == 'Costas'}">selected</c:if>>Costas</option>
                            <option value="Pernas" <c:if test="${currentGrupo == 'Pernas'}">selected</c:if>>Pernas</option>
                            <option value="Bíceps" <c:if test="${currentGrupo == 'Bíceps'}">selected</c:if>>Bíceps</option>
                            <option value="Tríceps" <c:if test="${currentGrupo == 'Tríceps'}">selected</c:if>>Tríceps</option>
                            <option value="Ombro" <c:if test="${currentGrupo == 'Ombro'}">selected</c:if>>Ombro</option>
                            <option value="Abdômen" <c:if test="${currentGrupo == 'Abdômen'}">selected</c:if>>Abdômen</option>
                        </select>
                    </div>
                </div>

                <label for="exercicio">Nome do Exercício:</label>
                <input type="text" name="exercicio" id="exercicio" value="${exercicioEdicao.exercicio}" required placeholder="Ex: Supino Reto">

                <div style="display:grid; grid-template-columns: 1fr 1fr; gap:10px;">
                    <div>
                        <label for="series">Séries:</label>
                        <input type="number" name="series" id="series" value="${exercicioEdicao.series}" required
                               min="1" max="99" oninput="limitDigits(this, 2)" placeholder="Ex: 3">
                    </div>
                    <div>
                        <label for="repeticoes">Repetições:</label>
                        <input type="number" name="repeticoes" id="repeticoes" value="${exercicioEdicao.repeticoes}" required
                               min="1" max="99" oninput="limitDigits(this, 2)" placeholder="Ex: 12">
                    </div>
                </div>
                
                <label for="observacao">Observações (Opcional):</label>
                <textarea name="observacao" id="observacao" rows="3" placeholder="Ex: Carga progressiva...">${exercicioEdicao.observacao}</textarea>
                
                <br>
                <button type="submit" class="btn" style="background-color:#00c04b;">
                    <c:out value="${exercicioEdicao != null ? 'Salvar Alterações' : 'Adicionar Exercício'}"/></button>
                
                <c:if test="${exercicioEdicao != null}">
                     <a href="${pageContext.request.contextPath}/ficha?acao=listar&alunoId=${aluno.id}" class="btn btn-danger" style="margin-left:10px;">Cancelar Edição</a>
                </c:if>
            </form>
        </div>

        <h2>Exercícios Atuais</h2>
        <table>
            <thead>
                <tr>
                    <th>Dia</th>
                    <th>Grupo Muscular</th>
                    <th>Exercício</th>
                    <th>Séries/Reps</th>
                    <th>Observação</th>
                    <th>Ações</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${listaExercicios}">
                    <tr>
                        <td><c:out value="${item.diaSemana}"/></td>
                        <td><c:out value="${item.agrupamentoMuscular}"/></td>
                        <td><c:out value="${item.exercicio}"/></td>
                        <td>${item.series}x${item.repeticoes}</td>
                        <td><c:out value="${item.observacao}"/></td>
                        <td style="white-space: nowrap;">
                            <a href="${pageContext.request.contextPath}/ficha?acao=editar&alunoId=${aluno.id}&idFicha=${item.id}" class="btn" style="padding: 5px 10px;">Editar</a>
                            <a href="javascript:if(confirm('Excluir este exercício?')) { window.location.href='${pageContext.request.contextPath}/ficha?acao=excluir&alunoId=${aluno.id}&idFicha=${item.id}' }" 
                               class="btn btn-danger" style="padding: 5px 10px;">Excluir</a>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty listaExercicios}">
                    <tr><td colspan="6">Nenhum exercício na ficha de treino. Use o formulário acima para adicionar.</td></tr>
                </c:if>
            </tbody>
        </table>
    </div>
</body>
</html>