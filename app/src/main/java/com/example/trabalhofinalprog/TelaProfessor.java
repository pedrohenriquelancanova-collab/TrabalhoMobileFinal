package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.controller.UsuarioController;
import com.example.trabalhofinalprog.model.Atendimento;
import com.example.trabalhofinalprog.model.Usuario;

public class TelaProfessor extends AppCompatActivity {

    private AtendimentoController atendimentos;

    private TextView saudacao;
    private TextView quantidadeHoje;
    private TextView quantidadeRealizados;
    private TextView quantidadeAgendados;
    private TextView quantidadeCancelados;
    private TextView quantidadeSolicitacoes;
    private TextView quantidadeEncaminhamentos;
    private TextView quantidadeAlunos;

    private long identificadorProfessor() {
        return getIntent().getLongExtra("idUsuario", -1);
    }

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_dashboard_professor);

        atendimentos = new AtendimentoController(this);

        saudacao = findViewById(R.id.tvSaudacaoProfessor);
        quantidadeHoje = findViewById(R.id.tvQtdHoje);
        quantidadeRealizados = findViewById(R.id.tvQtdRealizados);
        quantidadeAgendados = findViewById(R.id.tvQtdAgendados);
        quantidadeCancelados = findViewById(R.id.tvQtdCancelados);
        quantidadeSolicitacoes = findViewById(R.id.tvQtdSolicitacoes);
        quantidadeEncaminhamentos = findViewById(R.id.tvQtdEncaminhamentos);
        quantidadeAlunos = findViewById(R.id.tvQtdAlunos);

        UsuarioController usuarioController = new UsuarioController(this);
        Usuario usuario = usuarioController.buscarPorId(identificadorProfessor());

        if (usuario != null) {
            saudacao.setText("Olá, " + usuario.getNome() + "!");
        } else {
            saudacao.setText("Olá, professor!");
        }

        findViewById(R.id.btnMenuAlunos).setOnClickListener(v -> {
            Intent intent = new Intent(this, ListaAlunos.class);
            intent.putExtra("idUsuario", identificadorProfessor());
            startActivity(intent);
        });

        findViewById(R.id.btnMenuAtendimentos).setOnClickListener(v -> {
            Intent intent = new Intent(this, MeusAtendimentos.class);
            intent.putExtra("idUsuario", identificadorProfessor());
            startActivity(intent);
        });

        findViewById(R.id.btnNovoAtendimento).setOnClickListener(v -> {
            Intent intent = new Intent(this, CadastroAtendimentoActivity.class);
            intent.putExtra("idUsuario", identificadorProfessor());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (atendimentos == null) {
            return;
        }

        long professor = identificadorProfessor();

        int totalHoje = atendimentos.contar(professor, "HOJE");
        int totalRealizados = atendimentos.contar(professor, Atendimento.REALIZADO);
        int totalAgendados = atendimentos.contar(professor, "PROXIMOS");
        int totalCancelados = atendimentos.contar(professor, Atendimento.CANCELADO);
        int totalSolicitacoes = atendimentos.contar(professor, "SOLICITACOES");
        int totalEncaminhamentos = atendimentos.contar(professor, "PENDENCIAS");
        int totalAlunos = atendimentos.contar(professor, "ALUNOS");

        quantidadeHoje.setText(String.valueOf(totalHoje));
        quantidadeRealizados.setText(String.valueOf(totalRealizados));
        quantidadeAgendados.setText("Próximos / agendados: " + totalAgendados);
        quantidadeCancelados.setText("Cancelados: " + totalCancelados);
        quantidadeSolicitacoes.setText("Solicitações pendentes: " + totalSolicitacoes);
        quantidadeEncaminhamentos.setText("Encaminhamentos pendentes: " + totalEncaminhamentos);
        quantidadeAlunos.setText("Alunos acompanhados: " + totalAlunos);
    }
}
