package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class TelaHistoricoAtendimentos extends AppCompatActivity {
    private EditText etPesquisarHistorico, etFiltroData;
    private Spinner spFiltroSituacao;
    private Button btnFiltrar;
    private ListView lvHistorico;
    private Professores pf;
    private AtendimentosController ac;
    private List<Atendimentos> listaFiltrada = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_historico);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent().getSerializableExtra("professor") != null) {
            pf = (Professores) getIntent().getSerializableExtra("professor");
        }

        etPesquisarHistorico = findViewById(R.id.etPesquisarHistorico);
        etFiltroData = findViewById(R.id.etFiltroData);
        spFiltroSituacao = findViewById(R.id.spFiltroSituacao);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        lvHistorico = findViewById(R.id.lvHistorico);

        ac = new AtendimentosController(this);

        carregarFiltros();
        aplicarFiltros();

        btnFiltrar.setOnClickListener(v -> aplicarFiltros());

        lvHistorico.setOnItemClickListener((parent, view, position, id) -> {
            if (listaFiltrada != null && position >= 0 && position < listaFiltrada.size()) {
                Atendimentos atSelecionado = listaFiltrada.get(position);
                Intent intent = new Intent(this, TelaDetalhesAtendimento.class);
                //passa atendi e profesor
                intent.putExtra("atendimento", atSelecionado);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });
    }

    private void carregarFiltros() {
        String[] situacoes = {"Todas", "AGENDADO", "REALIZADO", "CANCELADO"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, situacoes);
        spFiltroSituacao.setAdapter(adapter);
    }

    private void aplicarFiltros() {

        String situacao = "Todas";
        if (spFiltroSituacao.getSelectedItem() != null) {
            situacao = spFiltroSituacao.getSelectedItem().toString();
        }

        String nomeAluno = etPesquisarHistorico.getText().toString().trim();
        String data = etFiltroData.getText().toString().trim();

        listaFiltrada = ac.ConsultaHistoricoFiltrado(pf, nomeAluno, situacao, data);

        List<String> itensExibicao = new ArrayList<>();

        if (listaFiltrada != null && !listaFiltrada.isEmpty()) {
            for (Atendimentos at : listaFiltrada) {
                String disciplina = at.getTipo();
                if (at.getDisciplina() != null && !at.getDisciplina().isEmpty()) {
                    disciplina = at.getDisciplina();
                }

                String item = "Aluno: " + at.getNomeAluno() + " · " + disciplina + "\nStatus: " + at.getSituacao() + " · " + at.getDataPrevista() + " às " + at.getHoraPrevista();
                itensExibicao.add(item);
            }
        } else {
            itensExibicao.add("Nenhum atendimento encontrado");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, itensExibicao);
        lvHistorico.setAdapter(adapter);
    }

    private void atualizaTela() {
        this.recreate();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (pf != null) {
            atualizaTela();
        }
    }
}
