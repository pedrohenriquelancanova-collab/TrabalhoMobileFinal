package com.example.trabalhofinalprog;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;
import com.example.trabalhofinalprog.model.Usuario;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RegistroAtendimento extends AppCompatActivity {
    private long professor;
    private Atendimento atendimento;
    private AtendimentoController controller;
    private Spinner situacao;
    private EditText conteudo, observacoes;
    private CheckBox presente, encaminhamento;
    private final List<String> valoresSituacao = Arrays.asList(
            Atendimento.REALIZADO, Atendimento.PARCIAL,
            Atendimento.FALTA, Atendimento.NAO_REALIZADO);

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_registro_atendimento);
        professor = getIntent().getLongExtra("idUsuario", -1);
        controller = new AtendimentoController(this);
        long identificador = getIntent().getLongExtra("idAtendimento", -1);
        atendimento = controller.buscarPorId(identificador, professor);
        if (atendimento == null) {
            finish();
            return;
        }

        situacao = findViewById(R.id.spSituacaoAtendimento);
        conteudo = findViewById(R.id.etConteudoTratado);
        observacoes = findViewById(R.id.etObservacoesAtendimento);
        presente = findViewById(R.id.cbPresente);
        encaminhamento = findViewById(R.id.cbEncaminhamentoPendente);
        encaminhamento.setChecked(atendimento.isEncaminhamentoPendente());

        List<String> nomesSituacao = new ArrayList<>();
        for (String valor : valoresSituacao) nomesSituacao.add(Atendimento.nomeStatus(valor));
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nomesSituacao);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        situacao.setAdapter(adaptador);

        conteudo.setText(atendimento.getConteudoTratado());
        observacoes.setText(atendimento.getObservacoes());
        presente.setChecked(atendimento.isPresente());
        LinearLayout presencas = findViewById(R.id.layoutPresencasGrupo);
        if (atendimento.getIdsAlunos().size() > 1) {
            presente.setVisibility(View.GONE);
            presencas.addView(rotulo("Presença individual dos participantes"));
            for (Usuario aluno : controller.listarParticipantes(atendimento.getId())) {
                CheckBox participante = new CheckBox(this);
                participante.setText(aluno.getNome());
                participante.setTag(aluno.getId());
                participante.setChecked(controller.buscarPresenca(atendimento.getId(), aluno.getId()));
                presencas.addView(participante);
            }
        }
        findViewById(R.id.btnSalvarRegistro).setOnClickListener(v -> salvar());
    }

    private TextView rotulo(String texto) {
        TextView campo = new TextView(this);
        campo.setText(texto);
        campo.setTextColor(getColor(R.color.texto));
        campo.setTypeface(null, android.graphics.Typeface.BOLD);
        return campo;
    }

    private void salvar() {
        String status = valoresSituacao.get(situacao.getSelectedItemPosition());
        boolean salvo = controller.registrarResultado(atendimento.getId(), professor, status,
                conteudo.getText().toString().trim(), observacoes.getText().toString().trim(), presente.isChecked());
        if (salvo) {
            controller.atualizarEncaminhamento(atendimento.getId(), professor, encaminhamento.isChecked());
            LinearLayout presencas = findViewById(R.id.layoutPresencasGrupo);
            for (int indice = 0; indice < presencas.getChildCount(); indice++) {
                View item = presencas.getChildAt(indice);
                if (item instanceof CheckBox && item.getTag() != null) {
                    CheckBox participante = (CheckBox) item;
                    controller.registrarPresenca(atendimento.getId(), (Long) item.getTag(), participante.isChecked());
                }
            }
            Toast.makeText(this, "Resultado salvo.", Toast.LENGTH_SHORT).show();
            finish();
        } else Toast.makeText(this, "Não foi possível salvar.", Toast.LENGTH_SHORT).show();
    }
}
