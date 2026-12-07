package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaDetalhesAtendimento extends AppCompatActivity {
    private TextView tvDetalhesInfo;
    private Button btnEditarAtendimento, btnCancelarAtendimento, btnRegistrarResultado;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_detalhes_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recebe os professor e atendimento da tela anterior
        Atendimentos at = (Atendimentos) getIntent().getSerializableExtra("atendimento");
        Professores pf = (Professores) getIntent().getSerializableExtra("professor");

        btnVoltar = findViewById(R.id.btnVoltar);
        tvDetalhesInfo = findViewById(R.id.tvDetalhesInfo);
        btnEditarAtendimento = findViewById(R.id.btnEditarAtendimento);
        btnCancelarAtendimento = findViewById(R.id.btnCancelarAtendimento);
        btnRegistrarResultado = findViewById(R.id.btnRegistrarResultado);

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
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaHome.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        // Preenche os dados na tela
        if (at != null) {
            String disciplina = at.getTipo();

            if (at.getDisciplina() != null && !at.getDisciplina().isEmpty()) {
                disciplina = at.getDisciplina();
            }

            String local = at.getLocalLink();
            if (local == null || local.trim().isEmpty()) {
                local = "Não informado";
            }

            String modalidade = at.getModalidade();
            if (modalidade == null || modalidade.trim().isEmpty()) {
                modalidade = "Não informada";
            }

            String textoDetalhes = "Status: " + at.getSituacao() + "\n\n" +
                    "Aluno: " + at.getNomeAluno() + "\n" +
                    "Disciplina: " + disciplina + "\n" +
                    "Data e Hora: " + at.getDataPrevista() + " às " + at.getHoraPrevista() + "\n" +
                    "Duração Prevista: " + at.getDuracao() + " minutos\n" +
                    "Modalidade: " + modalidade + "\n" +
                    "Local/Link: " + local + "\n\n" +
                    "Descrição: " + at.getDescricao();

            if (at.getObservacoes() != null && !at.getObservacoes().isEmpty()) {
                textoDetalhes = textoDetalhes + "\nObservações: " + at.getObservacoes();
            }

            if (at.getMotivoCancelamento() != null && !at.getMotivoCancelamento().isEmpty()) {
                textoDetalhes = textoDetalhes + "\n\nMotivo do Cancelamento: " + at.getMotivoCancelamento();
            }

            tvDetalhesInfo.setText(textoDetalhes);

            if (!at.getSituacao().equals("AGENDADO")) {
                btnEditarAtendimento.setVisibility(View.GONE);
                btnCancelarAtendimento.setVisibility(View.GONE);
                btnRegistrarResultado.setVisibility(View.GONE);
            }
        }

        btnEditarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaNovoAtendimento.class);
                intent.putExtra("modoEdicao", true);
                intent.putExtra("atendimento", at);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnRegistrarResultado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaRegistroResultado.class);
                intent.putExtra("atendimento", at);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnCancelarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaDetalhesAtendimento.this, TelaCancelarAtendimento.class);
                intent.putExtra("atendimento", at);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });
    }
}