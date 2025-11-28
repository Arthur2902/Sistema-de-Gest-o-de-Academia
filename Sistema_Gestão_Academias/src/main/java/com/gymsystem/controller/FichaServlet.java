/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package com.gymsystem.controller;

import com.gymsystem.dao.AlunoDAO;
import com.gymsystem.dao.FichaTreinoDAO;
import com.gymsystem.dao.HistoricoDAO;
import com.gymsystem.model.Aluno;
import com.gymsystem.model.FichaTreino;
import com.gymsystem.model.Historico;
import com.gymsystem.model.Usuario;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author
 *
 * Servlet para gerenciar a Ficha de Treino e registrar histórico.
 */
@WebServlet(name = "FichaServlet", urlPatterns = {"/ficha"})
public class FichaServlet extends HttpServlet {

    private FichaTreinoDAO fichaDAO = new FichaTreinoDAO();
    private AlunoDAO alunoDAO = new AlunoDAO();
    private HistoricoDAO historicoDAO = new HistoricoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String acao = req.getParameter("acao");
        String alunoIdStr = req.getParameter("alunoId");

        if (alunoIdStr == null || alunoIdStr.isEmpty()) {
            resp.sendRedirect("aluno?acao=listar");
            return;
        }

        int alunoId = Integer.parseInt(alunoIdStr);
        Aluno aluno = alunoDAO.buscarPorId(alunoId);
        req.setAttribute("aluno", aluno);

        if ("listar".equals(acao) || acao == null) {
            List<FichaTreino> ficha = fichaDAO.listarPorAluno(alunoId);
            req.setAttribute("listaExercicios", ficha);
            req.getRequestDispatcher("jsp/ficha_treino.jsp").forward(req, resp);
        
        } else if ("editar".equals(acao)) {
            int idFicha = Integer.parseInt(req.getParameter("idFicha"));
            FichaTreino exercicio = fichaDAO.buscarPorId(idFicha);
            req.setAttribute("exercicioEdicao", exercicio);
            
            List<FichaTreino> ficha = fichaDAO.listarPorAluno(alunoId);
            req.setAttribute("listaExercicios", ficha);
            
            req.getRequestDispatcher("jsp/ficha_treino.jsp").forward(req, resp);

        } else if ("excluir".equals(acao)) {
            int idFicha = Integer.parseInt(req.getParameter("idFicha"));
            FichaTreino fichaExcluida = fichaDAO.buscarPorId(idFicha);
            
            fichaDAO.excluir(idFicha);

            // LOG DETALHADO DE EXCLUSÃO
            registrarHistorico(req, alunoId, "TREINO_DEL", 
                "Exercício REMOVIDO: " + fichaExcluida.getExercicio() + " (ID Ficha: " + idFicha + ", Grupo: " + fichaExcluida.getAgrupamentoMuscular() + ")");
            
            resp.sendRedirect("ficha?acao=listar&alunoId=" + alunoId);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        
        String idStr = req.getParameter("id");
        int alunoId = Integer.parseInt(req.getParameter("alunoId"));
        boolean isNew = (idStr == null || idStr.isEmpty());

        FichaTreino f = new FichaTreino();
        if (!isNew) f.setId(Integer.parseInt(idStr));
        
        f.setAlunoId(alunoId);
        f.setDiaSemana(req.getParameter("diaSemana"));
        f.setAgrupamentoMuscular(req.getParameter("agrupamentoMuscular"));
        f.setExercicio(req.getParameter("exercicio"));
        f.setSeries(req.getParameter("series"));
        f.setRepeticoes(req.getParameter("repeticoes"));
        f.setObservacao(req.getParameter("observacao"));

        fichaDAO.salvar(f);

        // LOG DETALHADO DE CADASTRO/EDIÇÃO
        String tipoAcao = isNew ? "TREINO_ADD" : "TREINO_EDIT";
        String detalhe = isNew ? "Novo exercício ADICIONADO: " : "Exercício ALTERADO: ";
        detalhe += f.getExercicio() + " (" + f.getAgrupamentoMuscular() + ", " + f.getSeries() + "x" + f.getRepeticoes() + ")";
        
        // Se for edição, adicionamos o ID da ficha para rastreio
        if (!isNew) detalhe += " [ID Ficha: " + f.getId() + "]";

        registrarHistorico(req, alunoId, tipoAcao, detalhe);
        
        resp.sendRedirect("ficha?acao=listar&alunoId=" + alunoId);
    }
    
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
}