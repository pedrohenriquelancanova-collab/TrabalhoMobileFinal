package com.example.trabalhofinalprog;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.trabalhofinalprog.controller.AtendimentoController;
import com.example.trabalhofinalprog.model.Atendimento;

import java.util.*;

public class MeusAtendimentos extends AppCompatActivity {
    private long professor;
    private AtendimentoController controller;
    private Spinner filtro;
    private EditText busca;
    private ArrayAdapter<Atendimento> adaptador;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        setContentView(R.layout.activity_meus_atendimentos);
        professor = getIntent().getLongExtra("idUsuario", -1);
        controller = new AtendimentoController(this);
        filtro = findViewById(R.id.spFiltroAtendimentos);
        busca = findViewById(R.id.etBuscarAtendimento);
        ArrayAdapter<String> opcoes = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, Arrays.asList("Todos", Atendimento.nomeStatus(Atendimento.AGENDADO), Atendimento.nomeStatus(Atendimento.REALIZADO), Atendimento.nomeStatus(Atendimento.PARCIAL), Atendimento.nomeStatus(Atendimento.FALTA), Atendimento.nomeStatus(Atendimento.NAO_REALIZADO), Atendimento.nomeStatus(Atendimento.CANCELADO)));
        opcoes.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        filtro.setAdapter(opcoes);
        ListView lista = findViewById(R.id.lvAtendimentos);
        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>());
        lista.setAdapter(adaptador);
        filtro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> pai, android.view.View vista, int posicao, long identificador) {
                carregar();
            }

            public void onNothingSelected(AdapterView<?> pai) {
            }
        });
        busca.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence texto, int inicio, int quantidade, int depois) {
            }

            public void onTextChanged(CharSequence texto, int inicio, int antes, int quantidade) {
                carregar();
            }

            public void afterTextChanged(Editable texto) {
            }
        });
        lista.setOnItemClickListener((pai, vista, posicao, identificador) -> {
            Atendimento atendimento = adaptador.getItem(posicao);
            Intent intent = new Intent(this, DetalheAtendimento.class);
            intent.putExtra("idUsuario", professor);
            intent.putExtra("idAtendimento", atendimento.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        if (adaptador == null || filtro.getSelectedItem() == null) return;
        String status = null;
        if (filtro.getSelectedItemPosition() > 0) {
            String[] valores = {Atendimento.AGENDADO, Atendimento.REALIZADO, Atendimento.PARCIAL, Atendimento.FALTA, Atendimento.NAO_REALIZADO, Atendimento.CANCELADO};
            status = valores[filtro.getSelectedItemPosition() - 1];
        }
        String termo = "";
        if (busca != null) {
            termo = busca.getText().toString().trim();
        }
        adaptador.clear();
        adaptador.addAll(controller.buscarAtendimentos(professor, termo, status));
        adaptador.notifyDataSetChanged();
    }
}
