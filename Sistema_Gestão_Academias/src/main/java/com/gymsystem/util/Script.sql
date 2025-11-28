/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  edson
 * Created: 26 de nov. de 2025
 */

/* 1. Limpeza e Criação do Banco */
DROP DATABASE IF EXISTS gym_db;
CREATE DATABASE gym_db;
USE gym_db;

/* 2. Tabela de Alunos (Atualizada com SEXO) */
CREATE TABLE aluno (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    idade INT NOT NULL,
    sexo ENUM('M', 'F') NOT NULL,
    peso DECIMAL(5,2) NOT NULL,
    altura DECIMAL(3,2) NOT NULL,
    endereco VARCHAR(255),
    email VARCHAR(100), /* Email será usado para login */
    telefone VARCHAR(20),
    telefone_emergencia VARCHAR(20),
    frequencia_semanal INT NOT NULL
);

/* 3. Tabela de Usuários (Login e Acesso) */
CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha_hash VARCHAR(256) NOT NULL,
    
    /* Controle de Acesso e Status */
    perfil ENUM('ADMIN', 'ALUNO') NOT NULL DEFAULT 'ALUNO',
    status ENUM('ATIVO', 'INATIVO') NOT NULL DEFAULT 'ATIVO', /* Soft Delete */
    data_criacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    aluno_id INT UNIQUE, /* Link opcional: Só existe se for perfil ALUNO */
    
    FOREIGN KEY (aluno_id) REFERENCES aluno(id) ON DELETE CASCADE
);

/* 4. Tabela de Fichas de Treino */
CREATE TABLE ficha_treino (
    id INT AUTO_INCREMENT PRIMARY KEY,
    aluno_id INT NOT NULL,
    dia_semana VARCHAR(15) NOT NULL,
    agrupamento_muscular VARCHAR(50) NOT NULL,
    exercicio VARCHAR(100) NOT NULL,
    series INT,
    repeticoes INT,
    observacao TEXT,
    FOREIGN KEY (aluno_id) REFERENCES aluno(id) ON DELETE CASCADE
);

/* 5. Tabela de Histórico (Auditoria) */
CREATE TABLE historico (
    id INT AUTO_INCREMENT PRIMARY KEY,
    aluno_id INT NOT NULL,
    usuario_id INT, 
    tipo ENUM('CADASTRO', 'EDIÇÃO', 'EXCLUSÃO', 'INATIVAÇÃO', 'TREINO_ADD', 'TREINO_EDIT', 'TREINO_DEL') NOT NULL,
    descricao TEXT NOT NULL,
    data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (aluno_id) REFERENCES aluno(id) ON DELETE CASCADE,
    FOREIGN KEY (usuario_id) REFERENCES usuario(id)
);

/* 6. Criando o ADMIN padrão */
/* Senha 'admin' em hash SHA-256 */
INSERT INTO usuario (nome, email, senha_hash, perfil, status) 
VALUES ('Administrador', 'admin@academia.com', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN', 'ATIVO');