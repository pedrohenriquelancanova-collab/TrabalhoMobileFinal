package com.example.trabalhofinalprog.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.trabalhofinalprog.database.ConectaDB;
import com.example.trabalhofinalprog.model.Atendimento;

import java.util.ArrayList;
import java.util.List;

public class AtendimentoController {
    private final ConectaDB bancoDeDados;

    public AtendimentoController(Context contexto) {
        bancoDeDados = ConectaDB.getInstance(contexto);
    }

    public long salvar(Atendimento atendimento) {
        SQLiteDatabase banco = bancoDeDados.getWritableDatabase();
        ContentValues valores = criarValores(atendimento);
        long identificador = atendimento.getId();
        if (identificador > 0) {
            int atualizados = banco.update("atendimento", valores, "id_atendimento=? AND id_professor=?", new String[]{
                    String.valueOf(identificador), String.valueOf(atendimento.getIdProfessor())
            });
            if (atualizados == 0)
             return -1;
        } else {
            identificador = banco.insert("atendimento", null, valores);
            if (identificador < 0)
             return -1;
        }
        banco.delete("atendimento_aluno", "id_atendimento=?", new String[]{String.valueOf(identificador)});
        List<Long> participantes = atendimento.getIdsAlunos();
        if (participantes.isEmpty())
         participantes.add(atendimento.getIdAluno());
        for (Long idAluno : participantes) {
            ContentValues participante = new ContentValues();
            participante.put("id_atendimento", identificador);
            participante.put("id_aluno", idAluno);
            participante.put("presente", 0);
            banco.insert("atendimento_aluno", null, participante);
        }
        return identificador;
    }

    public boolean cancelar(long id, long professor, String motivo) {
        ContentValues valores = new ContentValues();
        valores.put("status", Atendimento.CANCELADO);
        valores.put("motivo_cancelamento", motivo);
        return bancoDeDados.getWritableDatabase().update("atendimento", valores, "id_atendimento=? AND id_professor=?", new String[]{String.valueOf(id), String.valueOf(professor)}) > 0;
    }

    public boolean excluir(long id, long professor) {
        return bancoDeDados.getWritableDatabase().delete("atendimento", "id_atendimento=? AND id_professor=?", new String[]{String.valueOf(id), String.valueOf(professor)}) > 0;
    }

    public Atendimento buscarPorId(long id, long professor) {
        List<Atendimento> lista = consultar("WHERE a.id_atendimento=? AND a.id_professor=?", new String[]{String.valueOf(id), String.valueOf(professor)});
        if (lista.isEmpty()) {
            return null;
        }
        return lista.get(0);
    }

    public List<Atendimento> listar(long professor, String status) {
        String condicao = "WHERE a.id_professor=?";
        List<String> parametros = new ArrayList<>();
        parametros.add(String.valueOf(professor));
        if (status != null && !status.isEmpty()) {
            condicao += " AND a.status=?";
            parametros.add(status);
        }
        return consultar(condicao + " ORDER BY a.data,a.hora_inicio", parametros.toArray(new String[0]));
    }

    public List<Atendimento> filtrar(long professor, String data, String aluno, String disciplina, String tipo, String status) {
        StringBuilder condicao = new StringBuilder("WHERE a.id_professor=?");
        List<String> parametros = new ArrayList<>();
        parametros.add(String.valueOf(professor));
        adicionarFiltro(condicao, parametros, "a.data", data);
        adicionarFiltro(condicao, parametros, "u.nome", aluno);
        adicionarFiltro(condicao, parametros, "a.disciplina", disciplina);
        adicionarFiltro(condicao, parametros, "a.tipo", tipo);
        adicionarFiltro(condicao, parametros, "a.status", status);
        return consultar(condicao + " ORDER BY a.data,a.hora_inicio", parametros.toArray(new String[0]));
    }

    public List<Atendimento> buscarAtendimentos(long professor, String termo, String status) {
        StringBuilder condicao = new StringBuilder("WHERE a.id_professor=?");
        List<String> parametros = new ArrayList<>();
        parametros.add(String.valueOf(professor));
        if (termo != null && !termo.trim().isEmpty()) {
            String busca = "%" + termo.trim() + "%";
            condicao.append(" AND (a.data LIKE ? OR u.nome LIKE ? OR a.disciplina LIKE ? OR a.tipo LIKE ?)");
            for (int indice = 0; indice < 4; indice++) {
                parametros.add(busca);
            }
        }
        if (status != null && !status.isEmpty()) {
            condicao.append(" AND a.status=?");
            parametros.add(status);
        }
        return consultar(condicao + " ORDER BY a.data,a.hora_inicio", parametros.toArray(new String[0]));
    }

    private void adicionarFiltro(StringBuilder condicao, List<String> parametros, String coluna, String valor) {
        if (valor != null && !valor.trim().isEmpty()) {
            condicao.append(" AND ").append(coluna).append(" LIKE ?");
            parametros.add("%" + valor.trim() + "%");
        }
    }

    public int contar(long professor, String filtro) {
        String sql = "SELECT COUNT(*) FROM atendimento WHERE id_professor=?";
        List<String> parametros = new ArrayList<>();
        parametros.add(String.valueOf(professor));
        String hoje = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date());
        if ("HOJE".equals(filtro)) {
            sql += " AND data=? AND status!='CANCELADO'";
            parametros.add(hoje);
        } else if ("PROXIMOS".equals(filtro)) {
            sql += " AND data>=? AND status=?";
            parametros.add(hoje);
            parametros.add(Atendimento.AGENDADO);
        } else if ("ALUNOS".equals(filtro)) {
            sql = "SELECT COUNT(DISTINCT aa.id_aluno) FROM atendimento_aluno aa JOIN atendimento a ON a.id_atendimento=aa.id_atendimento WHERE a.id_professor=?";
        } else if ("PENDENCIAS".equals(filtro)) {
            sql += " AND encaminhamento_pendente=1";
        } else if ("SOLICITACOES".equals(filtro)) {
            sql = "SELECT COUNT(*) FROM solicitacao WHERE id_professor=? AND status='PENDENTE'";
        } else if (filtro != null && !filtro.isEmpty()) {
            sql += " AND status=?";
            parametros.add(filtro);
        }
        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(sql, parametros.toArray(new String[0]))) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        }
    }

    public List<com.example.trabalhofinalprog.model.Usuario> listarParticipantes(long idAtendimento) {
        List<com.example.trabalhofinalprog.model.Usuario> alunos = new ArrayList<>();
        String sql = "SELECT u.id_usuario,u.nome,u.email,u.matricula,u.tipo FROM atendimento_aluno aa JOIN usuario u ON u.id_usuario=aa.id_aluno WHERE aa.id_atendimento=? ORDER BY u.nome";
        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idAtendimento)})) {
            while (cursor.moveToNext()) {
                com.example.trabalhofinalprog.model.Usuario aluno = new com.example.trabalhofinalprog.model.Usuario();
                aluno.setId(cursor.getLong(0));
                aluno.setNome(cursor.getString(1));
                aluno.setEmail(cursor.getString(2));
                aluno.setMatricula(cursor.getString(3));
                aluno.setTipo(cursor.getString(4));
                alunos.add(aluno);
            }
        }
        return alunos;
    }

    public boolean buscarPresenca(long idAtendimento, long idAluno) {
        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery("SELECT presente FROM atendimento_aluno WHERE id_atendimento=? AND id_aluno=?", new String[]{String.valueOf(idAtendimento), String.valueOf(idAluno)})) {
            return cursor.moveToFirst() && cursor.getInt(0) == 1;
        }
    }

    public boolean registrarResultado(long id, long professor, String status, String conteudo, String observacoes, boolean presente) {
        ContentValues valores = new ContentValues();
        valores.put("status", status);
        valores.put("conteudo_tratado", conteudo);
        valores.put("observacoes", observacoes);
        if (presente) {
            valores.put("presente", 1);
        } else {
            valores.put("presente", 0);
        }
        return bancoDeDados.getWritableDatabase().update("atendimento", valores, "id_atendimento=? AND id_professor=?", new String[]{String.valueOf(id), String.valueOf(professor)}) > 0;
    }

    public boolean atualizarEncaminhamento(long id, long professor, boolean pendente) {
        ContentValues valores = new ContentValues();
        if (pendente) {
            valores.put("encaminhamento_pendente", 1);
        } else {
            valores.put("encaminhamento_pendente", 0);
        }
        return bancoDeDados.getWritableDatabase().update("atendimento", valores, "id_atendimento=? AND id_professor=?", new String[]{String.valueOf(id), String.valueOf(professor)}) > 0;
    }

    public boolean registrarPresenca(long id, long aluno, boolean presente) {
        ContentValues valores = new ContentValues();
        if (presente) {
            valores.put("presente", 1);
        } else {
            valores.put("presente", 0);
        }
        return bancoDeDados.getWritableDatabase().update("atendimento_aluno", valores, "id_atendimento=? AND id_aluno=?", new String[]{String.valueOf(id), String.valueOf(aluno)}) > 0;
    }

    private ContentValues criarValores(Atendimento a) {
        ContentValues v = new ContentValues();
        v.put("id_professor", a.getIdProfessor());
        v.put("id_aluno", a.getIdAluno());
        v.put("disciplina", a.getDisciplina());
        v.put("data", a.getData());
        v.put("hora_inicio", a.getHoraInicio());
        v.put("hora_fim", a.getHoraFim());
        v.put("modalidade", a.getModalidade());
        v.put("descricao", a.getDescricao());
        if (a.getStatus() == null) {
            v.put("status", Atendimento.AGENDADO);
        } else {
            v.put("status", a.getStatus());
        }
        v.put("conteudo_tratado", a.getConteudoTratado());
        v.put("observacoes", a.getObservacoes());
        if (a.isPresente()) {
            v.put("presente", 1);
        } else {
            v.put("presente", 0);
        }
        v.put("tipo", a.getTipo());
        v.put("local", a.getLocal());
        v.put("link_online", a.getLinkOnline());
        v.put("notas_iniciais", a.getNotasIniciais());
        v.put("motivo_cancelamento", a.getMotivoCancelamento());
        if (a.isEncaminhamentoPendente()) {
            v.put("encaminhamento_pendente", 1);
        } else {
            v.put("encaminhamento_pendente", 0);
        }
        return v;
    }

    private List<Atendimento> consultar(String condicao, String[] parametros) {
        List<Atendimento> lista = new ArrayList<>();
        String sql = "SELECT a.id_atendimento,a.id_professor,a.id_aluno,u.nome,a.disciplina,a.data,a.hora_inicio,a.hora_fim,a.modalidade,a.descricao,a.status,a.conteudo_tratado,a.observacoes,a.presente,a.tipo,a.local,a.link_online,a.notas_iniciais,a.motivo_cancelamento,a.encaminhamento_pendente FROM atendimento a JOIN usuario u ON u.id_usuario=a.id_aluno " + condicao;
        try (Cursor c = bancoDeDados.getReadableDatabase().rawQuery(sql, parametros)) {
            while (c.moveToNext()) {
                Atendimento a = new Atendimento();
                a.setId(c.getLong(0));
                a.setIdProfessor(c.getLong(1));
                a.setIdAluno(c.getLong(2));
                a.setNomeAluno(c.getString(3));
                a.setDisciplina(c.getString(4));
                a.setData(c.getString(5));
                a.setHoraInicio(c.getString(6));
                a.setHoraFim(c.getString(7));
                a.setModalidade(c.getString(8));
                a.setDescricao(c.getString(9));
                a.setStatus(c.getString(10));
                a.setConteudoTratado(c.getString(11));
                a.setObservacoes(c.getString(12));
                a.setPresente(c.getInt(13) == 1);
                a.setTipo(c.getString(14));
                a.setLocal(c.getString(15));
                a.setLinkOnline(c.getString(16));
                a.setNotasIniciais(c.getString(17));
                a.setMotivoCancelamento(c.getString(18));
                a.setEncaminhamentoPendente(c.getInt(19) == 1);
                try (Cursor participantes = bancoDeDados.getReadableDatabase().rawQuery("SELECT id_aluno FROM atendimento_aluno WHERE id_atendimento=?", new String[]{String.valueOf(a.getId())})) {
                    while (participantes.moveToNext())
                        a.getIdsAlunos().add(participantes.getLong(0));
                }
                if (a.getIdsAlunos().isEmpty()) a.getIdsAlunos().add(a.getIdAluno());
                lista.add(a);
            }
        }
        return lista;
    }
}
