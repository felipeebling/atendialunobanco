package com.example.appdeunojo;

import android.content.Context;
import android.content.Intent;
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
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class TelaGerenciarUsuarios extends AppCompatActivity {
    private EditText etNomeAluno, etEmailAluno, etTurmaAluno;
    private Button btnCadastrarAluno, btSalvarAluno;
    private ListView lvUsuarios;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;
    private AlunosController alunosController;
    private List<Alunos> alunosList = new ArrayList<>();
    private Alunos alunoSelecionado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_gerenciar_usuarios);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnVoltar = findViewById(R.id.btnVoltar);
        etNomeAluno = findViewById(R.id.etNomeAluno);
        etEmailAluno = findViewById(R.id.etEmailAluno);
        etTurmaAluno = findViewById(R.id.etTurmaAluno);
        btnCadastrarAluno = findViewById(R.id.btnCadastrarAluno);
        btSalvarAluno = findViewById(R.id.btnSalvaAlteracao);
        lvUsuarios = findViewById(R.id.lvUsuarios);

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
                Intent intent = new Intent(TelaGerenciarUsuarios.this, TelaHome.class);
                startActivity(intent);
                finish();
            }
        });

        btnNavAgenda.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaGerenciarUsuarios.this, TelaNovoAtendimento.class);
                startActivity(intent);
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaGerenciarUsuarios.this, TelaHistoricoAtendimentos.class);
                startActivity(intent);
            }
        });

        alunosController = new AlunosController(this);

        btnCadastrarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cadastrarAluno();
            }
        });

        btSalvarAluno.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (alunoSelecionado != null) {
                    alunoSelecionado.setNome(etNomeAluno.getText().toString().trim());
                    alunoSelecionado.setTurma(etTurmaAluno.getText().toString().trim());
                    alunoSelecionado.setEmail(etEmailAluno.getText().toString().trim());

                    if (alunosController.atualizaAluno(alunoSelecionado)) {
                        alAlterado();
                    } else {
                        naoAlteado();
                    }
                }
            }
        });

        carregarUsuarios();

        lvUsuarios.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (alunosList != null && position >= 0 && position < alunosList.size()) {
                    alunoSelecionado = alunosList.get(position);
                    btSalvarAluno.setVisibility(View.VISIBLE);

                    etNomeAluno.setText(alunoSelecionado.getNome());
                    etTurmaAluno.setText(alunoSelecionado.getTurma());
                    etEmailAluno.setText(alunoSelecionado.getEmail());
                }
            }
        });
    }

    private void cadastrarAluno() {
        String nome = etNomeAluno.getText().toString().trim();
        String email = etEmailAluno.getText().toString().trim();
        String turma = etTurmaAluno.getText().toString().trim();

        if (nome.isEmpty() || email.isEmpty() || turma.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
            return;
        }

        Alunos aluno = new Alunos(email, nome, turma);
        //insere aluno
        if (alunosController.insereAluno(aluno)) {
            Toast.makeText(this, "Aluno cadastrado com sucesso", Toast.LENGTH_SHORT).show();
            etNomeAluno.setText("");
            etEmailAluno.setText("");
            etTurmaAluno.setText("");
            carregarUsuarios();
        } else {
            Toast.makeText(this, "Erro ao cadastrar aluno", Toast.LENGTH_SHORT).show();
        }
    }

    private void carregarUsuarios() {
        alunosList = alunosController.ConsultaAlunos();
        if (alunosList == null) {
            alunosList = new ArrayList<>();
        }

        AlunoAdapter adapter = new AlunoAdapter(this, alunosList);
        lvUsuarios.setAdapter(adapter);
    }


    // card criado pela ia do layout

    private class AlunoAdapter extends ArrayAdapter<Alunos> {
        public AlunoAdapter(Context context, List<Alunos> alunos) {
            super(context, 0, alunos);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_aluno, parent, false);
            }

            Alunos al = getItem(position);
            if (al != null) {
                TextView tvNome = convertView.findViewById(R.id.tvItemNome);
                TextView tvTurma = convertView.findViewById(R.id.tvItemTurma);
                TextView tvEmail = convertView.findViewById(R.id.tvItemEmail);

                tvNome.setText(al.getNome());
                tvTurma.setText("Turma/Matrícula: " + (al.getTurma() != null ? al.getTurma() : "Não informada"));
                tvEmail.setText("E-mail: " + (al.getEmail() != null ? al.getEmail() : "Não informado"));
            }

            return convertView;
        }
    }

    private void alAlterado() {
        Toast.makeText(this, "Aluno Alterado com sucesso!", Toast.LENGTH_SHORT).show();
        etNomeAluno.setText("");
        etEmailAluno.setText("");
        etTurmaAluno.setText("");
        btSalvarAluno.setVisibility(View.GONE);
        alunoSelecionado = null;
        carregarUsuarios();
    }

    private void naoAlteado() {
        Toast.makeText(this, "Erro ao alterar aluno", Toast.LENGTH_SHORT).show();
    }
}