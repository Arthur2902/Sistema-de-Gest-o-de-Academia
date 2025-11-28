/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gymsystem.model;

/**
 *
 * @author
 */
public class FichaTreino {
    private int id;
    private int alunoId; // Chave estrangeira para ligar ao aluno
    private String diaSemana; // Ex: "Segunda", "Terça"
    private String agrupamentoMuscular; // Ex: "Peito", "Costas"
    private String exercicio;
    private String series;
    private String repeticoes;
    private String observacao;

    public FichaTreino() {}

    // Getters e Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAlunoId() { return alunoId; }
    public void setAlunoId(int alunoId) { this.alunoId = alunoId; }

    public String getDiaSemana() { return diaSemana; }
    public void setDiaSemana(String diaSemana) { this.diaSemana = diaSemana; }

    public String getAgrupamentoMuscular() { return agrupamentoMuscular; }
    public void setAgrupamentoMuscular(String agrupamentoMuscular) { this.agrupamentoMuscular = agrupamentoMuscular; }

    public String getExercicio() { return exercicio; }
    public void setExercicio(String exercicio) { this.exercicio = exercicio; }

    public String getSeries() { return series; }
    public void setSeries(String series) { this.series = series; }

    public String getRepeticoes() { return repeticoes; }
    public void setRepeticoes(String repeticoes) { this.repeticoes = repeticoes; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
}