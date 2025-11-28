/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.dao;

import com.gymsystem.model.Historico;
import com.gymsystem.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author
 */
public class HistoricoDAO {

    public void registrarAcao(Historico historico) {
        String sql = "INSERT INTO historico (aluno_id, usuario_id, tipo, descricao) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, historico.getAlunoId());
            if (historico.getUsuarioId() == 0) {
                 stmt.setNull(2, java.sql.Types.INTEGER);
            } else {
                 stmt.setInt(2, historico.getUsuarioId());
            }
            stmt.setString(3, historico.getTipo()); // Define o Tipo
            stmt.setString(4, historico.getDescricao());

            stmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao registrar histórico: " + e.getMessage(), e);
        }
    }

    public List<Historico> buscarHistoricoPorAluno(int alunoId) {
        List<Historico> lista = new ArrayList<>();
        String sql = "SELECT h.*, u.nome AS nome_usuario FROM historico h " +
                     "LEFT JOIN usuario u ON h.usuario_id = u.id " +
                     "WHERE h.aluno_id = ? ORDER BY h.data_hora DESC";

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, alunoId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Historico h = new Historico();
                h.setId(rs.getInt("id"));
                h.setAlunoId(rs.getInt("aluno_id"));
                h.setUsuarioId(rs.getInt("usuario_id"));
                h.setTipo(rs.getString("tipo"));
                
                String autor = rs.getString("nome_usuario");
                if (autor == null) autor = "Sistema";
                
                // Formatação visual simples na descrição para mostrar o autor
                h.setDescricao(rs.getString("descricao") + " [Resp: " + autor + "]");
                h.setDataHora(rs.getTimestamp("data_hora"));
                lista.add(h);
            }
        } catch (Exception e) {
            throw new RuntimeException("Erro ao buscar histórico: " + e.getMessage(), e);
        }
        return lista;
    }
}