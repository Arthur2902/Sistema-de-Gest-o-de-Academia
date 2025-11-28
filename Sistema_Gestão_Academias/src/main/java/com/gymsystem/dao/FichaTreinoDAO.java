/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.dao;

import com.gymsystem.model.FichaTreino;
import com.gymsystem.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author
 */
public class FichaTreinoDAO {

    // Salva (Inserção) ou Atualiza (Edição)
    public void salvar(FichaTreino ficha) {
        String sql;
        if (ficha.getId() > 0) {
            sql = "UPDATE ficha_treino SET aluno_id=?, dia_semana=?, agrupamento_muscular=?, exercicio=?, series=?, repeticoes=?, observacao=? WHERE id=?";
        } else {
            sql = "INSERT INTO ficha_treino (aluno_id, dia_semana, agrupamento_muscular, exercicio, series, repeticoes, observacao) VALUES (?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ficha.getAlunoId());
            stmt.setString(2, ficha.getDiaSemana());
            stmt.setString(3, ficha.getAgrupamentoMuscular());
            stmt.setString(4, ficha.getExercicio());
            stmt.setString(5, ficha.getSeries());
            stmt.setString(6, ficha.getRepeticoes());
            stmt.setString(7, ficha.getObservacao());
            
            if (ficha.getId() > 0) {
                stmt.setInt(8, ficha.getId());
            }

            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Lista apenas os exercícios de UM aluno específico
    public List<FichaTreino> listarPorAluno(int alunoId) {
        List<FichaTreino> lista = new ArrayList<>();
        String sql = "SELECT * FROM ficha_treino WHERE aluno_id = ? ORDER BY FIELD(dia_semana, 'Segunda', 'Terça', 'Quarta', 'Quinta', 'Sexta', 'Sábado', 'Domingo')";

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, alunoId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                FichaTreino f = new FichaTreino();
                f.setId(rs.getInt("id"));
                f.setAlunoId(rs.getInt("aluno_id"));
                f.setDiaSemana(rs.getString("dia_semana"));
                f.setAgrupamentoMuscular(rs.getString("agrupamento_muscular"));
                f.setExercicio(rs.getString("exercicio"));
                f.setSeries(rs.getString("series"));
                f.setRepeticoes(rs.getString("repeticoes"));
                f.setObservacao(rs.getString("observacao"));
                lista.add(f);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    // Busca um exercício específico para edição
    public FichaTreino buscarPorId(int id) {
        FichaTreino f = null;
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM ficha_treino WHERE id=?")) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                f = new FichaTreino();
                f.setId(rs.getInt("id"));
                f.setAlunoId(rs.getInt("aluno_id"));
                f.setDiaSemana(rs.getString("dia_semana"));
                f.setAgrupamentoMuscular(rs.getString("agrupamento_muscular"));
                f.setExercicio(rs.getString("exercicio"));
                f.setSeries(rs.getString("series"));
                f.setRepeticoes(rs.getString("repeticoes"));
                f.setObservacao(rs.getString("observacao"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return f;
    }

    public void excluir(int id) {
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM ficha_treino WHERE id=?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}