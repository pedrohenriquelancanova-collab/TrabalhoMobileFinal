package com.example.trabalhofinalprog.model;

import java.util.ArrayList;
import java.util.List;

public class Atendimento {
    public static final String AGENDADO = "AGENDADO", REALIZADO = "REALIZADO", PARCIAL = "PARCIALMENTE_REALIZADO", FALTA = "ALUNO_AUSENTE", NAO_REALIZADO = "NAO_REALIZADO", CANCELADO = "CANCELADO";
    private long id, idProfessor, idAluno;
    private String nomeAluno, disciplina, data, horaInicio, horaFim, modalidade, descricao, status, conteudoTratado, observacoes, tipo, local, linkOnline, notasIniciais, motivoCancelamento;
    private boolean presente, encaminhamentoPendente;
    private List<Long> idsAlunos = new ArrayList<>();

    public long getId() {
        return id;
    }

    public void setId(long valor) {
        id = valor;
    }

    public long getIdProfessor() {
        return idProfessor;
    }

    public void setIdProfessor(long valor) {
        idProfessor = valor;
    }

    public long getIdAluno() {
        return idAluno;
    }

    public void setIdAluno(long valor) {
        idAluno = valor;
    }

    public String getNomeAluno() {
        return nomeAluno;
    }

    public void setNomeAluno(String valor) {
        nomeAluno = valor;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String valor) {
        disciplina = valor;
    }

    public String getNomeDisciplina() {
        return disciplina;
    }

    public void setNomeDisciplina(String valor) {
        disciplina = valor;
    }

    public String getData() {
        return data;
    }

    public void setData(String valor) {
        data = valor;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String valor) {
        horaInicio = valor;
    }

    public String getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(String valor) {
        horaFim = valor;
    }

    public String getModalidade() {
        return modalidade;
    }

    public void setModalidade(String valor) {
        modalidade = valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String valor) {
        descricao = valor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String valor) {
        status = valor;
    }

    public String getConteudoTratado() {
        return conteudoTratado;
    }

    public void setConteudoTratado(String valor) {
        conteudoTratado = valor;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String valor) {
        observacoes = valor;
    }

    public boolean isPresente() {
        return presente;
    }

    public void setPresente(boolean valor) {
        presente = valor;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String valor) {
        tipo = valor;
    }

    public String getLocal() {
        return local;
    }

    public void setLocal(String valor) {
        local = valor;
    }

    public String getLinkOnline() {
        return linkOnline;
    }

    public void setLinkOnline(String valor) {
        linkOnline = valor;
    }

    public String getNotasIniciais() {
        return notasIniciais;
    }

    public void setNotasIniciais(String valor) {
        notasIniciais = valor;
    }

    public String getMotivoCancelamento() {
        return motivoCancelamento;
    }

    public void setMotivoCancelamento(String valor) {
        motivoCancelamento = valor;
    }

    public boolean isEncaminhamentoPendente() {
        return encaminhamentoPendente;
    }

    public void setEncaminhamentoPendente(boolean valor) {
        encaminhamentoPendente = valor;
    }

    public List<Long> getIdsAlunos() {
        return idsAlunos;
    }

    public void setIdsAlunos(List<Long> valores) {
        if (valores == null) {
            idsAlunos = new ArrayList<>();
        } else {
            idsAlunos = valores;
        }
    }

    public static String nomeStatus(String status) {
        if (AGENDADO.equals(status)) return "Agendado";
        if (REALIZADO.equals(status)) return "Realizado";
        if (PARCIAL.equals(status)) return "Realizado parcialmente";
        if (FALTA.equals(status)) return "Aluno ausente";
        if (NAO_REALIZADO.equals(status)) return "Não realizado";
        if (CANCELADO.equals(status)) return "Cancelado";
        if (status == null) {
            return "";
        }
        return status;
    }

    @Override
    public String toString() {
        String participantes = nomeAluno;
        if (idsAlunos.size() > 1) {
            participantes += " + " + (idsAlunos.size() - 1) + " aluno(s)";
        }
        return participantes + " - " + disciplina + "\n" + data + " | " + horaInicio + " às " + horaFim + "\n" + status;
    }
}
