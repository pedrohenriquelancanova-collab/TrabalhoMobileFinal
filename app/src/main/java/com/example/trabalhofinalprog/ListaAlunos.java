package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

import java.util.ArrayList;

public class ListaAlunos extends AppCompatActivity {
    private UsuarioController controller;
    private ArrayAdapter<Usuario> adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_lista_alunos);
        controller = new UsuarioController(this);
        ListView lista = findViewById(R.id.lvAlunos);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        lista.setAdapter(adapter);
        findViewById(R.id.btnNovoAluno).setOnClickListener(v -> {
            Intent intent = new Intent(this, CadastroActivity.class);
            intent.putExtra("tipoCadastro", Usuario.ALUNO);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            adapter.clear();
            adapter.addAll(controller.listarAlunos(null));
        }
    }
}
