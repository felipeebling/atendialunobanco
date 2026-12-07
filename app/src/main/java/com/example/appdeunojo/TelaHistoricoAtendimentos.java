package com.example.appdeunojo;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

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
    private TextView tvEmptyHistorico;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;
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
        //pega prof
        if (getIntent().getSerializableExtra("professor") != null) {
            pf = (Professores) getIntent().getSerializableExtra("professor");
        }

        btnVoltar = findViewById(R.id.btnVoltar);
        etPesquisarHistorico = findViewById(R.id.etPesquisarHistorico);
        etFiltroData = findViewById(R.id.etFiltroData);
        spFiltroSituacao = findViewById(R.id.spFiltroSituacao);
        btnFiltrar = findViewById(R.id.btnFiltrar);
        lvHistorico = findViewById(R.id.lvHistorico);
        tvEmptyHistorico = findViewById(R.id.tvEmptyHistorico);

        lvHistorico.setEmptyView(tvEmptyHistorico);

        btnNavInicio = findViewById(R.id.btnNavInicio);
        btnNavAgenda = findViewById(R.id.btnNavAgenda);
        btnNavHistorico = findViewById(R.id.btnNavHistorico);

        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnNavInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHistoricoAtendimentos.this, TelaHome.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHistoricoAtendimentos.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        ac = new AtendimentosController(this);

        carregarFiltros();
        aplicarFiltros();

        btnFiltrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                aplicarFiltros();
            }
        });

        lvHistorico.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (listaFiltrada != null && position >= 0 && position < listaFiltrada.size()) {
                    //pega e passa o atendimento para tela detralhes
                    Atendimentos atSelecionado = listaFiltrada.get(position);
                    Intent intent = new Intent(TelaHistoricoAtendimentos.this, TelaDetalhesAtendimento.class);
                    intent.putExtra("atendimento", atSelecionado);
                    intent.putExtra("professor", pf);
                    startActivity(intent);
                }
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
        if (listaFiltrada == null) {
            listaFiltrada = new ArrayList<>();
        }

        AtendimentoAdapter adapter = new AtendimentoAdapter(this, listaFiltrada);
        lvHistorico.setAdapter(adapter);
    }

    private class AtendimentoAdapter extends ArrayAdapter<Atendimentos> {
        public AtendimentoAdapter(Context context, List<Atendimentos> atendimentos) {
            super(context, 0, atendimentos);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_atendimento, parent, false);
            }

            Atendimentos at = getItem(position);
            if (at != null) {
                TextView tvAluno = convertView.findViewById(R.id.tvItemAluno);
                TextView tvStatus = convertView.findViewById(R.id.tvItemStatus);
                TextView tvDisciplina = convertView.findViewById(R.id.tvItemDisciplina);
                TextView tvDataHora = convertView.findViewById(R.id.tvItemDataHora);

                tvAluno.setText("Aluno: " + (at.getNomeAluno() != null ? at.getNomeAluno() : "Não informado"));

                String status = at.getSituacao() != null ? at.getSituacao() : "AGENDADO";
                tvStatus.setText(status);

                if ("AGENDADO".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(Color.parseColor("#015E30"));
                } else if ("REALIZADO".equalsIgnoreCase(status) || "PARCIAL".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(Color.parseColor("#1565C0"));
                } else if ("CANCELADO".equalsIgnoreCase(status) || "NAO_COMPARECEU".equalsIgnoreCase(status)) {
                    tvStatus.setTextColor(Color.parseColor("#C62828"));
                } else {
                    tvStatus.setTextColor(Color.parseColor("#333333"));
                }

                String disc = at.getDisciplina();
                if (disc == null || disc.trim().isEmpty()) {
                    disc = at.getTipo();
                }
                tvDisciplina.setText("Assunto: " + (disc != null ? disc : "Não informado"));

                String infoData = (at.getDataPrevista() != null ? at.getDataPrevista() : "")
                        + " às " + (at.getHoraPrevista() != null ? at.getHoraPrevista() : "");
                if (at.getLocalLink() != null && !at.getLocalLink().trim().isEmpty()) {
                    infoData += " • " + at.getLocalLink();
                }
                tvDataHora.setText(infoData);
            }

            return convertView;
        }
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