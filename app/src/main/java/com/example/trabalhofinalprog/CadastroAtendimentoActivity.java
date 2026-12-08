package com.example.trabalhofinalprog;

import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.*;
import com.example.trabalhofinalprog.model.*;

import java.util.*;

public class CadastroAtendimentoActivity extends AppCompatActivity {
    private Spinner aluno, modalidade, tipo;
    private EditText disciplina, data, inicio, fim, descricao, localLink, notas;
    private AtendimentoController controller;
    private List<Usuario> alunos;
    private long professor, idEdicao;
    private boolean[] selecionados;
    private List<Long> idsSelecionados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_cadastro_atendimento);
        professor = getIntent().getLongExtra("idUsuario", -1);
        idEdicao = getIntent().getLongExtra("idAtendimento", -1);
        controller = new AtendimentoController(this);
        aluno = findViewById(R.id.spAlunoAtendimento);
        modalidade = findViewById(R.id.spModalidadeAtendimento);
        tipo = findViewById(R.id.spTipoAtendimento);
        disciplina = findViewById(R.id.etDisciplinaAtendimento);
        data = findViewById(R.id.etDataAtendimento);
        inicio = findViewById(R.id.etHoraInicio);
        fim = findViewById(R.id.etHoraFim);
        descricao = findViewById(R.id.etDescricaoAtendimento);
        localLink = findViewById(R.id.etLocalLinkAtendimento);
        notas = findViewById(R.id.etNotasIniciais);
        alunos = new UsuarioController(this).listarAlunos(null);
        ArrayAdapter<Usuario> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, alunos);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        aluno.setAdapter(adaptador);
        configurarSpinner(modalidade, Arrays.asList("PRESENCIAL", "ONLINE"));
        modalidade.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, android.view.View view, int position, long id) {
                if (position == 1) {
                    localLink.setHint("Link da reunião (online)");
                    localLink.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI);
                } else {
                    localLink.setHint("Sala ou endereço (presencial)");
                    localLink.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
                }
            }

            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
        configurarSpinner(tipo, Arrays.asList("ESCLARECIMENTO DE CONTEÚDO", "ORIENTAÇÃO DE TCC / TRABALHO ACADÊMICO", "ACOMPANHAMENTO DE PROJETO", "ATIVIDADE PRÁTICA"));
        findViewById(R.id.btnSelecionarGrupo).setOnClickListener(v -> selecionarGrupo());
        data.setOnClickListener(v -> selecionarData());
        findViewById(R.id.btnSalvarAtendimento).setOnClickListener(v -> salvar());
        if (idEdicao > 0) preencher();
    }

    private void configurarSpinner(Spinner spinner, List<String> opcoes) {
        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcoes);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adaptador);
    }

    private void selecionarGrupo() {
        if (alunos.isEmpty()) return;
        String[] nomes = new String[alunos.size()];
        selecionados = new boolean[alunos.size()];
        for (int indice = 0; indice < alunos.size(); indice++) {
            nomes[indice] = alunos.get(indice).getNome();
            selecionados[indice] = idsSelecionados.contains(alunos.get(indice).getId());
        }
        new AlertDialog.Builder(this).setTitle("Participantes do atendimento").setMultiChoiceItems(nomes, selecionados, (dialog, indice, marcado) -> selecionados[indice] = marcado).setPositiveButton("Confirmar", (dialog, qualquer) -> {
            idsSelecionados.clear();
            for (int indice = 0; indice < alunos.size(); indice++)
                if (selecionados[indice]) idsSelecionados.add(alunos.get(indice).getId());
            Toast.makeText(this, idsSelecionados.size() + " participante(s) selecionado(s)", Toast.LENGTH_SHORT).show();
        }).setNegativeButton("Cancelar", null).show();
    }

    private void selecionarData() {
        Calendar calendario = Calendar.getInstance();
        new DatePickerDialog(this, (seletor, ano, mes, dia) -> data.setText(String.format(Locale.US, "%04d-%02d-%02d", ano, mes + 1, dia)), calendario.get(Calendar.YEAR), calendario.get(Calendar.MONTH), calendario.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void preencher() {
        Atendimento atendimento = controller.buscarPorId(idEdicao, professor);
        if (atendimento == null) {
            finish();
            return;
        }
        for (int indice = 0; indice < alunos.size(); indice++)
            if (alunos.get(indice).getId() == atendimento.getIdAluno()) aluno.setSelection(indice);
        idsSelecionados.addAll(atendimento.getIdsAlunos());
        disciplina.setText(atendimento.getDisciplina());
        data.setText(atendimento.getData());
        inicio.setText(atendimento.getHoraInicio());
        fim.setText(atendimento.getHoraFim());
        descricao.setText(atendimento.getDescricao());
        if ("ONLINE".equals(atendimento.getModalidade())) {
            localLink.setText(atendimento.getLinkOnline());
        } else {
            localLink.setText(atendimento.getLocal());
        }
        notas.setText(atendimento.getNotasIniciais());
        if ("ONLINE".equals(atendimento.getModalidade())) {
            modalidade.setSelection(1);
        } else {
            modalidade.setSelection(0);
        }
        String[] tipos = {"ESCLARECIMENTO DE CONTEÚDO", "ORIENTAÇÃO DE TCC / TRABALHO ACADÊMICO", "ACOMPANHAMENTO DE PROJETO", "ATIVIDADE PRÁTICA"};
        for (int indice = 0; indice < tipos.length; indice++)
            if (tipos[indice].equals(atendimento.getTipo())) tipo.setSelection(indice);
        ((TextView) findViewById(R.id.tvTituloCadastroAtendimento)).setText("Editar atendimento");
    }

    private void salvar() {
        if (alunos.isEmpty()) {
            aviso("Cadastre um aluno antes.");
            return;
        }
        Usuario alunoPrincipal = (Usuario) aluno.getSelectedItem();
        String disciplinaInformada = disciplina.getText().toString().trim(), dataInformada = data.getText().toString().trim(), horaInicial = inicio.getText().toString().trim(), horaFinal = fim.getText().toString().trim();
        if (alunoPrincipal == null || dataInformada.isEmpty() || horaInicial.isEmpty() || horaFinal.isEmpty()) {
            aviso("Preencha os campos obrigatórios.");
            return;
        }
        if (!dataInformada.matches("\\d{4}-\\d{2}-\\d{2}") || !horaInicial.matches("\\d{2}:\\d{2}") || !horaFinal.matches("\\d{2}:\\d{2}") || horaFinal.compareTo(horaInicial) <= 0) {
            aviso("Confira a data e os horários.");
            return;
        }
        if (idsSelecionados.isEmpty()) idsSelecionados.add(alunoPrincipal.getId());
        if (!idsSelecionados.contains(alunoPrincipal.getId()))
            idsSelecionados.add(0, alunoPrincipal.getId());
        Atendimento atendimento;
        if (idEdicao > 0) {
            atendimento = controller.buscarPorId(idEdicao, professor);
        } else {
            atendimento = new Atendimento();
        }
        if (atendimento == null) {
            finish();
            return;
        }
        atendimento.setIdProfessor(professor);
        atendimento.setIdAluno(alunoPrincipal.getId());
        atendimento.setIdsAlunos(new ArrayList<>(idsSelecionados));
        if (disciplinaInformada.isEmpty()) {
            atendimento.setDisciplina("Não informada");
        } else {
            atendimento.setDisciplina(disciplinaInformada);
        }
        atendimento.setData(dataInformada);
        atendimento.setHoraInicio(horaInicial);
        atendimento.setHoraFim(horaFinal);
        atendimento.setModalidade(modalidade.getSelectedItem().toString());
        atendimento.setTipo(tipo.getSelectedItem().toString());
        String localOuLink = localLink.getText().toString().trim();
        if ("ONLINE".equals(atendimento.getModalidade())) {
            atendimento.setLocal("");
            atendimento.setLinkOnline(localOuLink);
        } else {
            atendimento.setLocal(localOuLink);
            atendimento.setLinkOnline("");
        }
        atendimento.setDescricao(descricao.getText().toString().trim());
        atendimento.setNotasIniciais(notas.getText().toString().trim());
        if (atendimento.getStatus() == null) atendimento.setStatus(Atendimento.AGENDADO);
        if (controller.salvar(atendimento) < 0) {
            aviso("Não foi possível salvar.");
            return;
        }
        aviso("Atendimento salvo.");
        finish();
    }

    private void aviso(String mensagem) {
        Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show();
    }
}
