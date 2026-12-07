package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaCancelarAtendimento extends AppCompatActivity {
    private EditText etMotivoCancelamento;
    private Button btnConfirmarCancelamento, btnManterAtendimento;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico, cardInfoAtendimento;
    private TextView tvCancelarAluno, tvCancelarDetalhes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_cancelar_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Atendimentos at = (Atendimentos) getIntent().getSerializableExtra("atendimento");
        Professores pf = (Professores) getIntent().getSerializableExtra("professor");
        AtendimentosController ac = new AtendimentosController(this);

        btnVoltar = findViewById(R.id.btnVoltar);
        etMotivoCancelamento = findViewById(R.id.etMotivoCancelamento);
        btnConfirmarCancelamento = findViewById(R.id.btnConfirmarCancelamento);
        btnManterAtendimento = findViewById(R.id.btnManterAtendimento);

        cardInfoAtendimento = findViewById(R.id.cardInfoAtendimento);
        tvCancelarAluno = findViewById(R.id.tvCancelarAluno);
        tvCancelarDetalhes = findViewById(R.id.tvCancelarDetalhes);

        btnNavInicio = findViewById(R.id.btnNavInicio);
        btnNavAgenda = findViewById(R.id.btnNavAgenda);
        btnNavHistorico = findViewById(R.id.btnNavHistorico);

        if (at != null) {
            cardInfoAtendimento.setVisibility(View.VISIBLE);
            String disc = at.getDisciplina();
            if (disc == null || disc.trim().isEmpty()) {
                disc = at.getTipo();
            }
            tvCancelarAluno.setText("Aluno: " + at.getNomeAluno() + " · " + disc);
            String detalhes = "Status: " + at.getSituacao() + " · " + at.getDataPrevista() + " às " + at.getHoraPrevista();
            tvCancelarDetalhes.setText(detalhes);
        }

        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnNavInicio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaCancelarAtendimento.this, TelaHome.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaCancelarAtendimento.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaCancelarAtendimento.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnConfirmarCancelamento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //pega motivo
                String motivo = etMotivoCancelamento.getText().toString().trim();
                if (motivo.isEmpty()) {
                    Toast.makeText(TelaCancelarAtendimento.this, "Informe o motivo do cancelamento!", Toast.LENGTH_SHORT).show();
                    return;
                }
                // cancela atebdimento
                if (at != null) {
                    at.setMotivoCancelamento(motivo);
                    if (ac.CancelarAtendimento(at)) {
                        Toast.makeText(TelaCancelarAtendimento.this, "Atendimento cancelado com sucesso.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TelaCancelarAtendimento.this, "Erro ao cancelar atendimento", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        //volta tela inicial
        btnManterAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}