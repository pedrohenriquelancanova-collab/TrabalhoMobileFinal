package com.example.trabalhofinalprog;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;

public class DetalheAtendimento extends AppCompatActivity {
    private long professor, id;
    private AtendimentoController controller;
    private Atendimento atendimento;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_detalhe_atendimento);
        professor = getIntent().getLongExtra("idUsuario", -1);
        id = getIntent().getLongExtra("idAtendimento", -1);
        controller = new AtendimentoController(this);
        findViewById(R.id.btnAlterarAtendimento).setOnClickListener(v -> {
            Intent intent = new Intent(this, CadastroAtendimentoActivity.class);
            intent.putExtra("idUsuario", professor);
            intent.putExtra("idAtendimento", id);
            startActivity(intent);
        });
        findViewById(R.id.btnCancelarAtendimento).setOnClickListener(v -> solicitarMotivoCancelamento());
        findViewById(R.id.btnRegistrarResultado).setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroAtendimento.class);
            intent.putExtra("idUsuario", professor);
            intent.putExtra("idAtendimento", id);
            startActivity(intent);
        });
    }

    private void solicitarMotivoCancelamento() {
        EditText campoMotivo = new EditText(this);
        campoMotivo.setHint("Informe o motivo do cancelamento");
        campoMotivo.setMinLines(2);
        new AlertDialog.Builder(this).setTitle("Cancelar atendimento").setMessage("O registro será mantido no histórico.").setView(campoMotivo).setNegativeButton("Voltar", null).setPositiveButton("Confirmar cancelamento", (dialog, opcao) -> {
            String motivo = campoMotivo.getText().toString().trim();
            if (motivo.isEmpty()) {
                Toast.makeText(this, "Informe o motivo do cancelamento.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (controller.cancelar(id, professor, motivo)) {
                Toast.makeText(this, "Atendimento cancelado.", Toast.LENGTH_SHORT).show();
                carregar();
            }
        }).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        atendimento = controller.buscarPorId(id, professor);
        if (atendimento == null) {
            finish();
            return;
        }
        String participantes = atendimento.getNomeAluno();
        if (atendimento.getIdsAlunos().size() > 1) {
            participantes += " e mais " + (atendimento.getIdsAlunos().size() - 1);
        }
        ((TextView) findViewById(R.id.tvDetalheProfessor)).setText("Participante(s): " + participantes);
        ((TextView) findViewById(R.id.tvDetalheDisciplina)).setText("Disciplina: " + atendimento.getDisciplina() + "\nTipo: " + atendimento.getTipo());
        ((TextView) findViewById(R.id.tvDetalheData)).setText("Data: " + atendimento.getData());
        ((TextView) findViewById(R.id.tvDetalheHorario)).setText("Horário: " + atendimento.getHoraInicio() + " às " + atendimento.getHoraFim());
        String localOuLink;
        if ("ONLINE".equals(atendimento.getModalidade())) {
            localOuLink = atendimento.getLinkOnline();
        } else {
            localOuLink = atendimento.getLocal();
        }
        if (localOuLink == null || localOuLink.isEmpty()) {
            localOuLink = "Não informado";
        }
        ((TextView) findViewById(R.id.tvDetalheModalidade)).setText("Modalidade: " + atendimento.getModalidade() + "\nLocal ou link: " + localOuLink);
        ((TextView) findViewById(R.id.tvDetalheStatus)).setText("Situação: " + atendimento.getStatus());
        ((TextView) findViewById(R.id.tvDetalheDescricao)).setText("Objetivo: " + atendimento.getDescricao() + "\nNotas iniciais: " + atendimento.getNotasIniciais() + "\nMotivo do cancelamento: " + atendimento.getMotivoCancelamento() + "\nConteúdo tratado: " + atendimento.getConteudoTratado() + "\nObservações: " + atendimento.getObservacoes());
        boolean finalizado = !Atendimento.AGENDADO.equals(atendimento.getStatus());
        int visibilidade;
        if (finalizado) {
            visibilidade = android.view.View.GONE;
        } else {
            visibilidade = android.view.View.VISIBLE;
        }
        findViewById(R.id.btnAlterarAtendimento).setVisibility(visibilidade);
        findViewById(R.id.btnCancelarAtendimento).setVisibility(visibilidade);
        findViewById(R.id.btnRegistrarResultado).setVisibility(visibilidade);
    }
}
