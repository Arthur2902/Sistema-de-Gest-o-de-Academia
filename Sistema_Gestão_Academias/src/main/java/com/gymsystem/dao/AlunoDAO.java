/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.dao;

import com.gymsystem.model.Aluno;
import com.gymsystem.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author
 */
public class AlunoDAO {
    
    public List<Aluno> listarTodos() {
        return listar(null);
    }

    public List<Aluno> listar(String termoBusca) {
        List<Aluno> lista = new ArrayList<>();
        
        String sql = "SELECT a.* FROM aluno a " +
                     "JOIN usuario u ON a.id = u.aluno_id " +
                     "WHERE u.status = 'ATIVO'";
        
        boolean isSearching = termoBusca != null && !termoBusca.trim().isEmpty();
        
        if (isSearching) {
            sql += " AND (a.nome LIKE ? OR a.email LIKE ?)";
        }
        
        sql += " ORDER BY a.nome ASC";

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            if (isSearching) {
                String termoSQL = "%" + termoBusca + "%";
                stmt.setString(1, termoSQL);
                stmt.setString(2, termoSQL);
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Aluno a = mapAluno(rs); // Utilizando método auxiliar
                lista.add(a);
            }
        } catch (Exception e) { 
            throw new RuntimeException("Erro ao listar alunos ativos: " + e.getMessage(), e);
        }
        return lista;
    }
    
    public void salvar(Aluno aluno) {
        String sql;
        if (aluno.getId() > 0) {
            sql = "UPDATE aluno SET nome=?, idade=?, sexo=?, peso=?, altura=?, endereco=?, email=?, telefone=?, telefone_emergencia=?, frequencia_semanal=? WHERE id=?";
        } else {
            sql = "INSERT INTO aluno (nome, idade, sexo, peso, altura, endereco, email, telefone, telefone_emergencia, frequencia_semanal) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        }

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, aluno.getNome());
            stmt.setInt(2, aluno.getIdade());
            stmt.setString(3, aluno.getSexo());
            stmt.setDouble(4, aluno.getPeso());
            stmt.setDouble(5, aluno.getAltura());
            stmt.setString(6, aluno.getEndereco());
            stmt.setString(7, aluno.getEmail());
            stmt.setString(8, aluno.getTelefone());
            stmt.setString(9, aluno.getTelefoneEmergencia());
            stmt.setInt(10, aluno.getFrequenciaSemanal());
            
            if (aluno.getId() > 0) {
                stmt.setInt(11, aluno.getId());
                stmt.executeUpdate();
            } else {
                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        aluno.setId(rs.getInt(1));
                    }
                }
            }
        } catch (Exception e) { 
             throw new RuntimeException("Erro ao salvar aluno: " + e.getMessage(), e);
        }
    }
    
    public Aluno buscarPorId(int id) {
        Aluno a = null;
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM aluno WHERE id=?")) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                a = mapAluno(rs);
            }
        } catch (Exception e) { 
            throw new RuntimeException("Erro ao buscar aluno: " + e.getMessage(), e);
        }
        return a;
    }
    
    // Método auxiliar para evitar repetição de código no mapeamento
    private Aluno mapAluno(ResultSet rs) throws SQLException {
        Aluno a = new Aluno();
        a.setId(rs.getInt("id"));
        a.setNome(rs.getString("nome"));
        a.setIdade(rs.getInt("idade"));
        a.setSexo(rs.getString("sexo"));
        a.setPeso(rs.getDouble("peso"));
        a.setAltura(rs.getDouble("altura"));
        a.setEndereco(rs.getString("endereco"));
        a.setEmail(rs.getString("email"));
        a.setTelefone(rs.getString("telefone"));
        a.setTelefoneEmergencia(rs.getString("telefone_emergencia"));
        a.setFrequenciaSemanal(rs.getInt("frequencia_semanal"));
        return a;
    }
    
    public void excluir(int id) {
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM aluno WHERE id=?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) { 
            throw new RuntimeException("Erro ao excluir aluno fisicamente: " + e.getMessage(), e);
        }
    }
}