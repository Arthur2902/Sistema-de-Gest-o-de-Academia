/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.model;

/**
 *
 * @author
 */
public class Aluno {
    private int id;
    private String nome;
    private int idade;
    private String sexo;
    private double peso;
    private double altura;
    private String endereco;
    private String email;
    private String telefone;
    private String telefoneEmergencia;
    private int frequenciaSemanal;

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getIdade() { return idade; }
    public void setIdade(int idade) { this.idade = idade; }
    
    public String getSexo() { return sexo; }
    public void setSexo(String sexo) { this.sexo = sexo; }
    
    public double getPeso() { return peso; }
    public void setPeso(double peso) { this.peso = peso; }
    public double getAltura() { return altura; }
    public void setAltura(double altura) { this.altura = altura; }
    public String getEndereco() { return endereco; }
    public void setEndereco(String endereco) { this.endereco = endereco; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }
    public String getTelefoneEmergencia() { return telefoneEmergencia; }
    public void setTelefoneEmergencia(String telefoneEmergencia) { this.telefoneEmergencia = telefoneEmergencia; }
    public int getFrequenciaSemanal() { return frequenciaSemanal; }
    public void setFrequenciaSemanal(int frequenciaSemanal) { this.frequenciaSemanal = frequenciaSemanal; }

    // Cálculo de IMC
    public double getImc() {
        return (altura > 0) ? peso / (altura * altura) : 0;
    }
    
    public String getClassificacaoImc() {
        double imc = getImc();
        if (imc < 18.5) return "Abaixo do peso";
        if (imc < 24.9) return "Peso normal";
        if (imc < 29.9) return "Sobrepeso";
        return "Obesidade";
    }
    
    // Cálculo da TMB (Fórmula de Mifflin-St Jeor)
    public double getTmb() {
        // Altura deve ser em cm para a fórmula
        double alturaCm = altura * 100;
        
        // Base: (10 x peso) + (6.25 x altura) - (5 x idade)
        double base = (10 * peso) + (6.25 * alturaCm) - (5 * idade);
        
        if ("M".equals(sexo)) {
            return base + 5;
        } else {
            return base - 161;
        }
    }
}