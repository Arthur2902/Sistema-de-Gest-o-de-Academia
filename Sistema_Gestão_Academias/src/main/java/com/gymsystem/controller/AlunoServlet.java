/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.gymsystem.controller;

import com.gymsystem.dao.AlunoDAO;
import com.gymsystem.dao.HistoricoDAO;
import com.gymsystem.dao.UsuarioDAO;
import com.gymsystem.model.Aluno;
import com.gymsystem.model.Historico;
import com.gymsystem.model.Usuario;
import com.gymsystem.util.SecurityUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Servlet para gerenciar o CRUD de Alunos, Criação de Usuários e Histórico.
 */
@WebServlet(name = "AlunoServlet", urlPatterns = {"/aluno"})
public class AlunoServlet extends HttpServlet {
    
    private AlunoDAO alunoDAO = new AlunoDAO();
    private HistoricoDAO historicoDAO = new HistoricoDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    // --- MÉTODOS DO GET (Listar, Criar, Editar, Perfil, Excluir) ---
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = req.getParameter("acao");
        if (acao == null) acao = "listar";
        
        // --- SEGURANÇA: Verificação de Permissões ---
        HttpSession session = req.getSession(false);
        Usuario logado = (session != null) ? (Usuario) session.getAttribute("usuarioLogado") : null;
        
        // Se for ALUNO tentando listar, criar ou excluir, bloqueia e manda para o Dashboard
        if (logado != null && !logado.isAdmin() && ("listar".equals(acao) || "excluir".equals(acao) || "criar".equals(acao))) {
            resp.sendRedirect("jsp/dashboard.jsp");
            return;
        }

        switch (acao) {
            case "listar" -> {
                String termoBusca = req.getParameter("busca");
                List<Aluno> alunos;
                if (termoBusca != null && !termoBusca.trim().isEmpty()) {
                    alunos = alunoDAO.listar(termoBusca); 
                    req.setAttribute("termoBusca", termoBusca.trim()); 
                } else {
                    alunos = alunoDAO.listarTodos();
                    req.setAttribute("termoBusca", "");
                }
                req.setAttribute("listaAlunos", alunos);
                req.getRequestDispatcher("jsp/lista_alunos.jsp").forward(req, resp);
            }
            case "criar" -> req.getRequestDispatcher("jsp/form_aluno.jsp").forward(req, resp);
            case "editar" -> {
                int idEditar = Integer.parseInt(req.getParameter("id"));
                Aluno a = alunoDAO.buscarPorId(idEditar);
                req.setAttribute("aluno", a);
                req.getRequestDispatcher("jsp/form_aluno.jsp").forward(req, resp);
            }
            case "perfil" -> {
                int idPerfil = Integer.parseInt(req.getParameter("id"));
                
                // SEGURANÇA: Aluno só pode ver seu próprio perfil
                if (logado != null && !logado.isAdmin() && logado.getAlunoId() != idPerfil) {
                    resp.sendRedirect("jsp/dashboard.jsp");
                    return;
                }

                Aluno perfil = alunoDAO.buscarPorId(idPerfil);
                List<Historico> historico = historicoDAO.buscarHistoricoPorAluno(idPerfil);
                req.setAttribute("aluno", perfil);
                req.setAttribute("historicoAluno", historico);
                req.getRequestDispatcher("jsp/perfil_aluno.jsp").forward(req, resp);
            }
            case "excluir" -> {
                // "SOFT DELETE" - Inativa o usuário em vez de apagar o registro
                int idExcluir = Integer.parseInt(req.getParameter("id"));
                Aluno alunoAlvo = alunoDAO.buscarPorId(idExcluir);

                // Inativa o acesso do usuário vinculado
                usuarioDAO.inativarPorAlunoId(idExcluir);
                
                // Registra no histórico
                registrarHistorico(req, idExcluir, "INATIVAÇÃO", "Aluno '" + alunoAlvo.getNome() + "' inativado (acesso revogado).");
                
                resp.sendRedirect("aluno?acao=listar");
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        String idStr = req.getParameter("id");
        boolean isNew = idStr == null || idStr.isEmpty();
        
        // Objeto para guardar dados antigos (se for edição, para comparação no log)
        Aluno alunoAntigo = null;
        if (!isNew) {
            alunoAntigo = alunoDAO.buscarPorId(Integer.parseInt(idStr));
        }

        try {
            // Coleta de dados
            Aluno a = new Aluno();
            if (!isNew) a.setId(Integer.parseInt(idStr));
            
            String pesoStr = req.getParameter("peso").replace(',', '.');
            String alturaStr = req.getParameter("altura").replace(',', '.');

            a.setNome(req.getParameter("nome"));
            a.setIdade(Integer.parseInt(req.getParameter("idade")));
            a.setSexo(req.getParameter("sexo")); // NOVO: Captura o Sexo
            a.setPeso(Double.parseDouble(pesoStr));
            a.setAltura(Double.parseDouble(alturaStr));
            a.setEndereco(req.getParameter("endereco"));
            a.setEmail(req.getParameter("email"));
            a.setTelefone(req.getParameter("telefone"));
            a.setTelefoneEmergencia(req.getParameter("telefone_emergencia"));
            a.setFrequenciaSemanal(Integer.parseInt(req.getParameter("frequencia")));
            
            // Salva o Aluno (Se for novo, o DAO preenche o ID no objeto 'a')
            alunoDAO.salvar(a);
            
            // --- LÓGICA DE AUDITORIA E CRIAÇÃO DE USUÁRIO ---
            if (isNew) {
                // 1. Cria o Usuário de Acesso vinculado ao Aluno
                String senhaPlana = req.getParameter("senha");
                
                Usuario novoUser = new Usuario();
                novoUser.setNome(a.getNome());
                novoUser.setEmail(a.getEmail()); // Email do aluno é o login
                novoUser.setSenhaHash(SecurityUtil.hashSenha(senhaPlana));
                novoUser.setAlunoId(a.getId()); // Vínculo com o ID gerado
                
                usuarioDAO.salvarUsuarioAluno(novoUser);
                
                // 2. Registra Histórico de Cadastro
                registrarHistorico(req, a.getId(), "CADASTRO", "Aluno e Usuário de Acesso criados.");
                
            } else {
                // Lógica de Edição (Gera log detalhado das mudanças)
                String alteracoes = gerarLogAlteracoes(alunoAntigo, a);
                if (!alteracoes.isEmpty()) {
                     registrarHistorico(req, a.getId(), "EDIÇÃO", "Campos alterados: " + alteracoes);
                } else {
                     registrarHistorico(req, a.getId(), "EDIÇÃO", "Registro salvo sem alterações visíveis.");
                }
            }

            resp.sendRedirect("aluno?acao=listar");
            
        } catch (NumberFormatException e) {
            req.setAttribute("erro", "Erro de formato nos campos numéricos.");
            req.getRequestDispatcher("jsp/form_aluno.jsp").forward(req, resp);
        } catch (RuntimeException e) {
            String msgErro = e.getMessage().contains("Data truncation") ? "Valores muito grandes para o banco." : "Erro interno: " + e.getMessage();
            req.setAttribute("erro", msgErro);
            req.getRequestDispatcher("jsp/form_aluno.jsp").forward(req, resp);
        } catch (Exception e) {
            req.setAttribute("erro", "Erro inesperado: " + e.getMessage());
            req.getRequestDispatcher("jsp/form_aluno.jsp").forward(req, resp);
        }
    }
    
    // Helper para registrar no histórico de forma limpa e padronizada
    private void registrarHistorico(HttpServletRequest req, int alunoId, String tipo, String descricao) {
        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuarioLogado") : null;
        int usuarioId = (usuario != null) ? usuario.getId() : 0;

        Historico h = new Historico();
        h.setUsuarioId(usuarioId);
        h.setAlunoId(alunoId);
        h.setTipo(tipo);
        h.setDescricao(descricao);
        historicoDAO.registrarAcao(h);
    }

    // Helper para comparar campos e gerar log detalhado (Auditoria)
    private String gerarLogAlteracoes(Aluno antigo, Aluno novo) {
        StringBuilder log = new StringBuilder();
        
        compararCampo(log, "Nome", antigo.getNome(), novo.getNome());
        compararCampo(log, "Email", antigo.getEmail(), novo.getEmail());
        compararCampo(log, "Idade", String.valueOf(antigo.getIdade()), String.valueOf(novo.getIdade()));
        compararCampo(log, "Sexo", antigo.getSexo(), novo.getSexo());
        compararCampo(log, "Peso", String.valueOf(antigo.getPeso()), String.valueOf(novo.getPeso()));
        compararCampo(log, "Altura", String.valueOf(antigo.getAltura()), String.valueOf(novo.getAltura()));
        compararCampo(log, "Freq.", String.valueOf(antigo.getFrequenciaSemanal()), String.valueOf(novo.getFrequenciaSemanal()));
        
        return log.toString();
    }
    
    private void compararCampo(StringBuilder sb, String nomeCampo, String vlrAntigo, String vlrNovo) {
        if (!Objects.equals(vlrAntigo, vlrNovo)) {
            if (sb.length() > 0) sb.append(" | ");
            sb.append(nomeCampo).append(": ").append(vlrAntigo).append(" -> ").append(vlrNovo);
        }
    }
}