package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaPerfil extends AppCompatActivity {

    private EditText tvPerfilNome, tvPerfilEmail, tvPerfilIdentificacao, tvPerfilSenha;
    private Button btnVoltarPerfil, btnEditar;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;
    private Professores pf = null;
    private ProfessoresController pc = new ProfessoresController(TelaPerfil.this);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_perfil);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnVoltar = findViewById(R.id.btnVoltar);
        tvPerfilNome = findViewById(R.id.tvPerfilNome);
        tvPerfilEmail = findViewById(R.id.tvPerfilEmail);
        tvPerfilIdentificacao = findViewById(R.id.tvPerfilIdentificacao);
        tvPerfilSenha = findViewById(R.id.tvPerfilSenha);
        btnVoltarPerfil = findViewById(R.id.btnVoltarPerfil);
        btnEditar = findViewById(R.id.btnEditarPerfil);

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
                Intent intent = new Intent(TelaPerfil.this, TelaHome.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaPerfil.this, TelaNovoAtendimento.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaPerfil.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", pf);
                startActivity(intent);
            }
        });

        if (getIntent().getSerializableExtra("professor") != null) {
            pf = (Professores) getIntent().getSerializableExtra("professor");
        }

        if (pf != null) {
            tvPerfilNome.setText(pf.getNome());
            tvPerfilEmail.setText(pf.getEmail());
            tvPerfilIdentificacao.setText(pf.getIdentificacaoInstitucional());
            tvPerfilSenha.setText(pf.getSenha());
        }

        btnVoltarPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnEditar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pf == null) return;
                String senha = tvPerfilSenha.getText().toString();
                int id = pf.getId();

                Professores pfa = new Professores(tvPerfilNome.getText().toString(), tvPerfilIdentificacao.getText().toString(),
                        tvPerfilEmail.getText().toString(), senha);
                pfa.setId(id);

                if (pc.atualizaProf(pfa)) {
                    getIntent().putExtra("professor", pfa);
                    atualizou();
                } else {
                    natualizou();
                }
            }
        });
    }

    public void atualizou() {
        Toast.makeText(TelaPerfil.this, "Alterado", Toast.LENGTH_SHORT).show();
        this.recreate();
    }

    public void natualizou() {
        Toast.makeText(TelaPerfil.this, "Erro ao alterar", Toast.LENGTH_SHORT).show();
        this.recreate();
    }
}