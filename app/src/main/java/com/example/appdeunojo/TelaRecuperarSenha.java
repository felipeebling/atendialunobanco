package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaRecuperarSenha extends AppCompatActivity {
    private EditText etEmailRecuperacao;
    private Button btnSolicitarRecuperacao, btnVoltarLogin;
    private ImageView btnVoltar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_recuperar_senha);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnVoltar = findViewById(R.id.btnVoltar);
        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etEmailRecuperacao = findViewById(R.id.etEmailRecuperacao);
        btnSolicitarRecuperacao = findViewById(R.id.btnSolicitarRecuperacao);
        btnVoltarLogin = findViewById(R.id.btnVoltarLogin);

        ProfessoresController pc = new ProfessoresController(this);

        btnSolicitarRecuperacao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmailRecuperacao.getText().toString().trim().toLowerCase();

                if (email.isEmpty()) {
                    Toast.makeText(TelaRecuperarSenha.this, "Preencha o e-mail", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (pc.recuperarSenha(email)) {
                    Toast.makeText(TelaRecuperarSenha.this, "Senha resetada para '12345'. Faça login e altere no Perfil.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(TelaRecuperarSenha.this, "E-mail não encontrado.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnVoltarLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}