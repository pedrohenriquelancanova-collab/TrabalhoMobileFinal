package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

public class LoginActivity extends AppCompatActivity {
    private EditText campoUsuario;
    private EditText campoSenha;
    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_login);

        usuarioController = new UsuarioController(this);
        campoUsuario = findViewById(R.id.etEmail);
        campoSenha = findViewById(R.id.etSenha);

        Button botaoEntrar = findViewById(R.id.btnEntrar);
        Button botaoCadastro = findViewById(R.id.btCadastro);

        botaoCadastro.setOnClickListener(visualizacao -> {
            Intent telaCadastro = new Intent(this, CadastroActivity.class);
            telaCadastro.putExtra("tipoCadastro", Usuario.PROFESSOR);
            startActivity(telaCadastro);
        });

        botaoEntrar.setOnClickListener(visualizacao -> realizarLogin());
    }

    private void realizarLogin() {
        String usuarioInformado = campoUsuario.getText().toString().trim();
        String senhaInformada = campoSenha.getText().toString();

        if (TextUtils.isEmpty(usuarioInformado) || TextUtils.isEmpty(senhaInformada)) {
            Toast.makeText(this, "Preencha o usuário e a senha!", Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuarioAutenticado = usuarioController.autenticar(usuarioInformado, senhaInformada);
        if (usuarioAutenticado == null) {
            Toast.makeText(this, "Usuário ou senha inválidos!", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent telaProfessor = new Intent(this, TelaProfessor.class);
        telaProfessor.putExtra("idUsuario", usuarioAutenticado.getId());
        telaProfessor.putExtra("nomeUsuario", usuarioAutenticado.getNome());
        telaProfessor.putExtra("tipoUsuario", usuarioAutenticado.getTipo());
        startActivity(telaProfessor);
        finish();
    }
}
