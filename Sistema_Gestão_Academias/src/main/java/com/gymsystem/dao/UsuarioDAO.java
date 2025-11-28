/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.dao;

import com.gymsystem.model.Usuario;
import com.gymsystem.util.ConexaoDB;
import java.sql.*;
/**
 *
 * @author
 */
public class UsuarioDAO {
    
    // Login agora verifica se está ATIVO
    public Usuario validarLogin(String email, String senhaHash) {
        Usuario user = null;
        String sql = "SELECT * FROM usuario WHERE email = ? AND senha_hash = ? AND status = 'ATIVO'";
        
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, senhaHash);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                user = mapUsuario(rs);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return user;
    }
    
    // Método para criar o usuário do aluno automaticamente
    public void salvarUsuarioAluno(Usuario u) {
        String sql = "INSERT INTO usuario (nome, email, senha_hash, perfil, status, aluno_id) VALUES (?, ?, ?, 'ALUNO', 'ATIVO', ?)";
        
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, u.getNome());
            stmt.setString(2, u.getEmail());
            stmt.setString(3, u.getSenhaHash());
            stmt.setInt(4, u.getAlunoId());
            stmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar usuário para o aluno: " + e.getMessage(), e);
        }
    }
    
    // Soft Delete (Inativação) pelo ID do ALUNO
    public void inativarPorAlunoId(int alunoId) {
        String sql = "UPDATE usuario SET status = 'INATIVO' WHERE aluno_id = ?";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, alunoId);
            stmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao inativar usuário: " + e.getMessage(), e);
        }
    }
    
    // Helper para mapear ResultSet
    private Usuario mapUsuario(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setNome(rs.getString("nome"));
        u.setEmail(rs.getString("email"));
        u.setPerfil(rs.getString("perfil"));
        u.setStatus(rs.getString("status"));
        u.setAlunoId(rs.getInt("aluno_id"));
        return u;
    }
}