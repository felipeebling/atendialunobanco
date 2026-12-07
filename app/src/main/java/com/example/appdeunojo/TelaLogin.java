package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TelaLogin extends AppCompatActivity {
    private EditText etEmail, etSenha;
    private Button btnLogin, btnCadastrar;
    private TextView tvEsqueciSenha;
    private ImageView btnToggleSenha;
    private boolean senhaVisivel = false;
    private conectadb banco;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etEmail = findViewById(R.id.etEmail);
        etSenha = findViewById(R.id.etSenha);
        btnLogin = findViewById(R.id.btnLogin);
        btnCadastrar = findViewById(R.id.btnCadastrar);
        tvEsqueciSenha = findViewById(R.id.tvEsqueciSenha);
        btnToggleSenha = findViewById(R.id.btnToggleSenha);

        banco = new conectadb(TelaLogin.this);

        btnToggleSenha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                senhaVisivel = !senhaVisivel;
                if (senhaVisivel) {
                    etSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                } else {
                    etSenha.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                }
                etSenha.setSelection(etSenha.getText().length());
            }
        });

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarLogin();
            }
        });

        btnCadastrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarCadastro();
            }
        });

        tvEsqueciSenha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaLogin.this, TelaRecuperarSenha.class);
                startActivity(intent);
            }
        });
    }

    private void realizarLogin() {
        String email = etEmail.getText().toString().trim().toLowerCase();
        String senha = etSenha.getText().toString().trim().toLowerCase();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        ProfessoresController controller = new ProfessoresController(this);
        Professores professor = controller.PFlogin(email, senha);

        if (professor != null && professor.getEmail() != null) {
            Intent intent = new Intent(this, TelaHome.class);
            intent.putExtra("professor", professor);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Usuário ou senha incorretos", Toast.LENGTH_SHORT).show();
        }
    }

    private void realizarCadastro() {
        Toast.makeText(this, "Redirecionando para cadastro...", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, TelaCadastro.class);
        startActivity(intent);
        finish();
    }
}