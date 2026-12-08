package com.example.trabalhofinalprog.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class ConectaDB extends SQLiteOpenHelper {
    private static final String NOME = "atendemais_v2.db";
    private static final int VERSAO = 1;
    private static ConectaDB instancia;

    public static synchronized ConectaDB getInstance(Context contexto) {
        if (instancia == null) instancia = new ConectaDB(contexto.getApplicationContext());
        return instancia;
    }

    private ConectaDB(Context contexto) {
        super(contexto, NOME, null, VERSAO);
    }

    @Override
    public void onConfigure(SQLiteDatabase banco) {
        super.onConfigure(banco);
        banco.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase banco) {
        banco.execSQL("CREATE TABLE usuario(id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,nome TEXT NOT NULL,email TEXT NOT NULL UNIQUE,matricula TEXT UNIQUE,senha TEXT NOT NULL,tipo TEXT NOT NULL CHECK(tipo IN ('ALUNO','PROFESSOR')))");
        criarTabelasAtendimento(banco);
    }

    private void criarTabelasAtendimento(SQLiteDatabase banco) {
        banco.execSQL("CREATE TABLE IF NOT EXISTS atendimento(id_atendimento INTEGER PRIMARY KEY AUTOINCREMENT,id_professor INTEGER NOT NULL,id_aluno INTEGER NOT NULL,disciplina TEXT NOT NULL,data TEXT NOT NULL,hora_inicio TEXT NOT NULL,hora_fim TEXT NOT NULL,modalidade TEXT NOT NULL,descricao TEXT,status TEXT NOT NULL DEFAULT 'AGENDADO',conteudo_tratado TEXT,observacoes TEXT,presente INTEGER NOT NULL DEFAULT 0,tipo TEXT DEFAULT 'ESCLARECIMENTO',local TEXT,link_online TEXT,notas_iniciais TEXT,motivo_cancelamento TEXT,encaminhamento_pendente INTEGER NOT NULL DEFAULT 0,FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario),FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario))");
        banco.execSQL("CREATE TABLE IF NOT EXISTS atendimento_aluno(id_atendimento INTEGER NOT NULL,id_aluno INTEGER NOT NULL,presente INTEGER NOT NULL DEFAULT 0,PRIMARY KEY(id_atendimento,id_aluno),FOREIGN KEY(id_atendimento) REFERENCES atendimento(id_atendimento) ON DELETE CASCADE,FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario))");
        banco.execSQL("CREATE TABLE IF NOT EXISTS solicitacao(id_solicitacao INTEGER PRIMARY KEY AUTOINCREMENT,id_aluno INTEGER NOT NULL,id_professor INTEGER NOT NULL,descricao TEXT,data TEXT,status TEXT NOT NULL DEFAULT 'PENDENTE',FOREIGN KEY(id_aluno) REFERENCES usuario(id_usuario),FOREIGN KEY(id_professor) REFERENCES usuario(id_usuario))");
        banco.execSQL("CREATE INDEX IF NOT EXISTS idx_atendimento_professor_data ON atendimento(id_professor,data)");
    }

    private void adicionarColuna(SQLiteDatabase banco, String tabela, String coluna, String definicao) {
        try {
            banco.execSQL("ALTER TABLE " + tabela + " ADD COLUMN " + coluna + " " + definicao);
        } catch (Exception ignorado) {
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase banco, int versaoAntiga, int versaoNova) {
        // Reinicia o banco para iniciar esta versao com uma estrutura limpa.
        banco.execSQL("DROP TABLE IF EXISTS atendimento_aluno");
        banco.execSQL("DROP TABLE IF EXISTS solicitacao");
        banco.execSQL("DROP TABLE IF EXISTS atendimento");
        banco.execSQL("DROP TABLE IF EXISTS usuario");
        onCreate(banco);
    }

    @Override
    public void onDowngrade(SQLiteDatabase banco, int versaoAntiga, int versaoNova) {
        onUpgrade(banco, versaoAntiga, versaoNova);
    }
}
