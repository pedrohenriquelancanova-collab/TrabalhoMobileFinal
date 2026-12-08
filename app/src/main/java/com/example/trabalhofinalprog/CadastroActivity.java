package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Usuario;

public class CadastroActivity extends AppCompatActivity {
    private EditText campoNome;
    private EditText campoLogin;
    private EditText campoMatricula;
    private EditText campoSenha;
    private EditText campoConfirmacaoSenha;
    private String tipoCadastro;
    private UsuarioController usuarioController;

    @Override
    protected void onCreate(Bundle estadoSalvo) {
        super.onCreate(estadoSalvo);
        setContentView(R.layout.activity_cadastro_usuario);

        usuarioController = new UsuarioController(this);
        campoNome = findViewById(R.id.etNome);
        campoLogin = findViewById(R.id.etEmailCadastro);
        campoMatricula = findViewById(R.id.etMatricula);
        campoSenha = findViewById(R.id.etSenhaCadastro);
        campoConfirmacaoSenha = findViewById(R.id.etConfirmarSenha);

        tipoCadastro = getIntent().getStringExtra("tipoCadastro");
        if (tipoCadastro == null) {
            tipoCadastro = Usuario.PROFESSOR;
        }

        TextView tituloCadastro = findViewById(R.id.tvTituloCadastro);
        if (Usuario.ALUNO.equals(tipoCadastro)) {
            tituloCadastro.setText("Cadastrar aluno");
            campoMatricula.setVisibility(View.VISIBLE);
        } else {
            tituloCadastro.setText("Criar conta do professor");
            campoMatricula.setVisibility(View.GONE);
        }
        campoLogin.setHint("Nome de usuário");

        Button botaoCadastrar = findViewById(R.id.btnCadastrarUsuario);
        botaoCadastrar.setOnClickListener(visualizacao -> cadastrarUsuario());
    }

    private void cadastrarUsuario() {
        String nome = campoNome.getText().toString().trim();
        String login = campoLogin.getText().toString().trim();
        String matricula = campoMatricula.getText().toString().trim();
        String senha = campoSenha.getText().toString();
        String confirmacaoSenha = campoConfirmacaoSenha.getText().toString();

        boolean cadastroDeAluno = Usuario.ALUNO.equals(tipoCadastro);
        if (TextUtils.isEmpty(nome) || TextUtils.isEmpty(login)
                || TextUtils.isEmpty(senha) || TextUtils.isEmpty(confirmacaoSenha)
                || (cadastroDeAluno && TextUtils.isEmpty(matricula))) {
            mostrarAviso("Preencha os campos obrigatórios.");
            return;
        }

        if (!senha.equals(confirmacaoSenha)) {
            mostrarAviso("As senhas não coincidem.");
            return;
        }

        if (!login.matches("[A-Za-z0-9._-]{3,30}")) {
            mostrarAviso("Usuário deve ter de 3 a 30 caracteres.");
            return;
        }

        String usuarioCadastro = login.toLowerCase(java.util.Locale.ROOT);
        String matriculaCadastro;
        if (cadastroDeAluno) {
            matriculaCadastro = matricula;
        } else {
            matriculaCadastro = null;
        }
        long resultadoCadastro = usuarioController.cadastrar(
                nome, usuarioCadastro, matriculaCadastro, senha, tipoCadastro);

        if (resultadoCadastro == UsuarioController.DUPLICADO) {
            mostrarAviso("Este usuário ou matrícula já está cadastrado.");
            return;
        }

        if (resultadoCadastro < 0) {
            mostrarAviso("Não foi possível realizar o cadastro. Tente novamente.");
            return;
        }

        mostrarAviso("Cadastro realizado.");
        finish();
    }

    private void mostrarAviso(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}
