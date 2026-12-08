package com.example.trabalhofinalprog.controller;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.example.trabalhofinalprog.database.ConectaDB;
import com.example.trabalhofinalprog.model.Usuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class UsuarioController {
    public static final long DUPLICADO = -2;
    private final ConectaDB bancoDeDados;

    public UsuarioController(Context contexto) {
        bancoDeDados = ConectaDB.getInstance(contexto);
    }

    public long cadastrar(String nome, String login, String matricula, String senha, String tipo) {
        String usuarioNormalizado = login.trim().toLowerCase(Locale.ROOT);
        String matriculaNormalizada = null;

        if (matricula != null && !matricula.trim().isEmpty()) {
            matriculaNormalizada = matricula.trim();
        }

        String consultaUsuario = "SELECT id_usuario FROM usuario WHERE email=? OR email=?";
        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(
                consultaUsuario, new String[]{usuarioNormalizado, usuarioNormalizado + "@professor"})) {
            if (cursor.moveToFirst()) {
                return DUPLICADO;
            }
        }

        if (matriculaNormalizada != null) {
            String consultaMatricula = "SELECT id_usuario FROM usuario WHERE matricula=?";
            try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(
                    consultaMatricula, new String[]{matriculaNormalizada})) {
                if (cursor.moveToFirst()) {
                    return DUPLICADO;
                }
            }
        }

        ContentValues valores = new ContentValues();
        valores.put("nome", nome.trim());
        valores.put("email", usuarioNormalizado);
        if (matriculaNormalizada == null) {
            valores.putNull("matricula");
        } else {
            valores.put("matricula", matriculaNormalizada);
        }
        valores.put("senha", senha);
        valores.put("tipo", tipo);

        try {
            return bancoDeDados.getWritableDatabase().insertOrThrow("usuario", null, valores);
        } catch (android.database.sqlite.SQLiteConstraintException erro) {
            return DUPLICADO;
        } catch (Exception erro) {
            return -1;
        }
    }

    public boolean atualizar(long identificador, String nome, String login, String matricula, String senha) {
        ContentValues valores = new ContentValues();
        valores.put("nome", nome.trim());
        valores.put("email", login.trim().toLowerCase(Locale.ROOT));
        if (matricula == null || matricula.trim().isEmpty()) {
            valores.putNull("matricula");
        } else {
            valores.put("matricula", matricula.trim());
        }
        if (senha != null && !senha.trim().isEmpty()) valores.put("senha", senha);
        try {
            return bancoDeDados.getWritableDatabase().update("usuario", valores, "id_usuario=?", new String[]{String.valueOf(identificador)}) > 0;
        } catch (Exception erro) {
            return false;
        }
    }

    public boolean excluir(long identificador) {
        try {
            return bancoDeDados.getWritableDatabase().delete("usuario", "id_usuario=? AND tipo='ALUNO'", new String[]{String.valueOf(identificador)}) > 0;
        } catch (Exception erro) {
            return false;
        }
    }

    public Usuario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty()) {
            return null;
        }

        String usuarioNormalizado = login.trim().toLowerCase(Locale.ROOT);
        String consulta = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario "
                + "WHERE (email=? OR email=?) AND senha=? AND tipo='PROFESSOR'";
        String[] parametros = {usuarioNormalizado, usuarioNormalizado + "@professor", senha};

        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(consulta, parametros)) {
            if (cursor.moveToFirst()) {
                return lerUsuario(cursor);
            }
            return null;
        }
    }

    public Usuario buscarPorId(long identificadorUsuario) {
        String consulta = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario WHERE id_usuario=?";
        String[] parametros = {String.valueOf(identificadorUsuario)};

        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(consulta, parametros)) {
            if (cursor.moveToFirst()) {
                return lerUsuario(cursor);
            }
            return null;
        }
    }

    public List<Usuario> listarAlunos(String filtro) {
        List<Usuario> alunos = new ArrayList<>();
        List<String> parametros = new ArrayList<>();
        String consulta = "SELECT id_usuario,nome,email,matricula,tipo FROM usuario WHERE tipo='ALUNO'";

        if (filtro != null && !filtro.trim().isEmpty()) {
            consulta += " AND (nome LIKE ? OR matricula LIKE ?)";
            parametros.add("%" + filtro.trim() + "%");
            parametros.add("%" + filtro.trim() + "%");
        }

        consulta += " ORDER BY nome";
        try (Cursor cursor = bancoDeDados.getReadableDatabase().rawQuery(
                consulta, parametros.toArray(new String[0]))) {
            while (cursor.moveToNext()) {
                alunos.add(lerUsuario(cursor));
            }
        }
        return alunos;
    }

    private Usuario lerUsuario(Cursor cursor) {
        Usuario usuario = new Usuario();
        usuario.setId(cursor.getLong(0));
        usuario.setNome(cursor.getString(1));
        usuario.setEmail(cursor.getString(2));
        usuario.setMatricula(cursor.getString(3));
        usuario.setTipo(cursor.getString(4));
        return usuario;
    }
}
