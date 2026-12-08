package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaHome extends AppCompatActivity {
    private Button btnUsuarios, btnPerfil, btnNovoAgendamento, btnAcompanhamentos, btnCancelarProximo;
    private TextView tvsaudacao, tipo, descricao;
    private TextView tvDashAgendados, tvDashRealizados, tvDashCancelados;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;
    private Professores pf = new Professores();
    private Atendimentos proximo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent().getSerializableExtra("professor") != null) {
            pf = (Professores) getIntent().getSerializableExtra("professor");
        }

        tipo = findViewById(R.id.txtTipo);
        descricao = findViewById(R.id.txtInfos);
        tvsaudacao = findViewById(R.id.tvSaudacao);

        tvDashAgendados = findViewById(R.id.tvDashAgendados);
        tvDashRealizados = findViewById(R.id.tvDashRealizados);
        tvDashCancelados = findViewById(R.id.tvDashCancelados);

        btnUsuarios = findViewById(R.id.btnUsuarios);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnNovoAgendamento = findViewById(R.id.btnNovoAgendamento);
        btnAcompanhamentos = findViewById(R.id.btnAcompanhamentos);
        btnCancelarProximo = findViewById(R.id.btnCancelarProximo);

        btnNavInicio = findViewById(R.id.btnNavInicio);
        btnNavAgenda = findViewById(R.id.btnNavAgenda);
        btnNavHistorico = findViewById(R.id.btnNavHistorico);

        if (pf.getNome() != null) {
            String sau = "Seja Bem vindo " + pf.getNome();
            tvsaudacao.setText(sau);
        }

        carregarProximoAtendimento();

        btnUsuarios.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(TelaHome.this, TelaGerenciarUsuarios.class));
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHome.this, TelaPerfil.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNovoAgendamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHome.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnAcompanhamentos.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHome.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });


        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHome.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaHome.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnCancelarProximo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (proximo != null) {

                    //passa o atendimento e o prof
                    Intent i = new Intent(TelaHome.this, TelaCancelarAtendimento.class);
                    i.putExtra("atendimento", proximo);
                    i.putExtra("professor", pf);
                    startActivity(i);
                }
            }
        });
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

    private void carregarProximoAtendimento() {
        AtendimentosController ac = new AtendimentosController(this);
        
        // Atualiza os contadores do Dashboard
        int qtdAgendados = ac.contaAtendimentos(pf.getId(), "AGENDADO");
        int qtdRealizados = ac.contaAtendimentos(pf.getId(), "REALIZADO") + ac.contaAtendimentos(pf.getId(), "PARCIAL");
        int qtdCancelados = ac.contaAtendimentos(pf.getId(), "CANCELADO") + ac.contaAtendimentos(pf.getId(), "NAO_COMPARECEU");
        
        tvDashAgendados.setText(String.valueOf(qtdAgendados));
        tvDashRealizados.setText(String.valueOf(qtdRealizados));
        tvDashCancelados.setText(String.valueOf(qtdCancelados));

        // Atualiza o próximo atendimento
        proximo = ac.ProximoAtendimento(pf);

        if (proximo != null) {
            btnCancelarProximo.setVisibility(View.VISIBLE);
            tipo.setText(proximo.getTipo());

            String local = proximo.getLocalLink();
            if (local == null || local.trim().isEmpty()) {
                local = "Não informado";
            }

            String info = "Aluno: " + proximo.getNomeAluno() + "\nData: " + proximo.getDataPrevista() + " às " + proximo.getHoraPrevista()
                    + "\nLocal: " + local;
            descricao.setText(info);
        } else {
            btnCancelarProximo.setVisibility(View.INVISIBLE);
            tipo.setText("Sem atendimentos");
            descricao.setText("Nenhum atendimento agendado.");
        }
    }
}