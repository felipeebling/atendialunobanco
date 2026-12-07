package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaRegistroResultado extends AppCompatActivity {
    private Spinner spSituacaoFinal;
    private EditText etConteudoTratado, etObservacoesResultado;
    private CheckBox cbCompareceu;
    private Button btnSalvarResultado;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_registro_resultado);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Atendimentos at = (Atendimentos) getIntent().getSerializableExtra("atendimento");
        Professores pf = (Professores) getIntent().getSerializableExtra("professor");
        AtendimentosController ac = new AtendimentosController(this);

        btnVoltar = findViewById(R.id.btnVoltar);
        spSituacaoFinal = findViewById(R.id.spSituacaoFinal);
        etConteudoTratado = findViewById(R.id.etConteudoTratado);
        etObservacoesResultado = findViewById(R.id.etObservacoesResultado);
        cbCompareceu = findViewById(R.id.cbCompareceu);
        btnSalvarResultado = findViewById(R.id.btnSalvarResultado);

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
                Intent intent = new Intent(TelaRegistroResultado.this, TelaHome.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaRegistroResultado.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaRegistroResultado.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        carregarSituacoes();

        btnSalvarResultado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String conteudo = etConteudoTratado.getText().toString().trim();
                String observacoes = etObservacoesResultado.getText().toString().trim();

                if (conteudo.isEmpty()) {
                    Toast.makeText(TelaRegistroResultado.this, "Preencha o conteúdo tratado!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (at != null) {
                    String situacaoEscolhida = spSituacaoFinal.getSelectedItem().toString();
                    String statusBanco = "REALIZADO";

                    if (situacaoEscolhida.equals("Realizado parcialmente")) {
                        statusBanco = "PARCIAL";
                    } else if (situacaoEscolhida.equals("Estudante não compareceu")) {
                        statusBanco = "NAO_COMPARECEU";
                    } else if (situacaoEscolhida.equals("Cancelado")) {
                        statusBanco = "CANCELADO";
                    }

                    at.setSituacao(statusBanco);
                    at.setConteudoTratado(conteudo);
                    at.setObservacoes(observacoes);
                    at.setCompareceu(cbCompareceu.isChecked());

                    if (ac.RegistrarResultado(at)) {
                        Toast.makeText(TelaRegistroResultado.this, "Registro salvo com sucesso!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TelaRegistroResultado.this, "Erro ao registrar resultado!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void carregarSituacoes() {
        String[] situacoes = {
                "Realizado conforme o previsto",
                "Realizado parcialmente",
                "Estudante não compareceu",
                "Cancelado"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, situacoes);
        spSituacaoFinal.setAdapter(adapter);
    }
}