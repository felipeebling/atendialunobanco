package com.example.appdeunojo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class TelaNovoAtendimento extends AppCompatActivity {
    private TextView tvTituloForm;
    private Spinner spEstudantes, spTipoAtendimento;
    private EditText etData, etHora, etDuracao, etDisciplina, etLocalLink, etDescricao, etObservacoes;
    private RadioGroup rgModalidade;
    private Button btnSalvarAtendimento;
    private ImageView btnVoltar;
    private LinearLayout btnNavInicio, btnNavAgenda, btnNavHistorico;
    private AlunosController alunosController;
    private AtendimentosController atendimentosController;
    private List<Alunos> alunosList = new ArrayList<>();
    private Professores professorLogado;

    private boolean modoEdicao = false;
    private Atendimentos atendimentoEditado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_novo_atendimento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent().getSerializableExtra("professor") != null) {
            professorLogado = (Professores) getIntent().getSerializableExtra("professor");
        }

        modoEdicao = getIntent().getBooleanExtra("modoEdicao", false);
        if (modoEdicao && getIntent().getSerializableExtra("atendimento") != null) {

            // tela editar
            atendimentoEditado = (Atendimentos) getIntent().getSerializableExtra("atendimento");
        }

        btnVoltar = findViewById(R.id.btnVoltar);
        tvTituloForm = findViewById(R.id.tvTituloForm);
        spEstudantes = findViewById(R.id.spEstudantes);
        spTipoAtendimento = findViewById(R.id.spTipoAtendimento);
        etData = findViewById(R.id.etData);
        etHora = findViewById(R.id.etHora);
        etDuracao = findViewById(R.id.etDuracao);
        etDisciplina = findViewById(R.id.etDisciplina);
        etLocalLink = findViewById(R.id.etLocalLink);
        etDescricao = findViewById(R.id.etDescricao);
        etObservacoes = findViewById(R.id.etObservacoes);
        rgModalidade = findViewById(R.id.rgModalidade);
        btnSalvarAtendimento = findViewById(R.id.btnSalvarAtendimento);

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
                Intent intent = new Intent(TelaNovoAtendimento.this, TelaHome.class);
                intent.putExtra("professor", professorLogado);
                startActivity(intent);
                finish();
            }
        });

        btnNavHistorico.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TelaNovoAtendimento.this, TelaHistoricoAtendimentos.class);
                intent.putExtra("professor", professorLogado);
                startActivity(intent);
            }
        });

        rgModalidade.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbRemoto) {
                etLocalLink.setHint("https://meet.google.com/...");
            } else if (checkedId == R.id.rbPresencial) {
                etLocalLink.setHint("Sala 101 / Bloco A");
            }
        });

        alunosController = new AlunosController(this);
        atendimentosController = new AtendimentosController(this);

        carregarAlunos();
        carregarTiposAtendimento();

        if (modoEdicao && atendimentoEditado != null) {
            preencherDadosParaEdicao();
        }

        btnSalvarAtendimento.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String data = etData.getText().toString().trim();
                String hora = etHora.getText().toString().trim();
                String duracaoStr = etDuracao.getText().toString().trim();
                String descricao = etDescricao.getText().toString().trim();

                if (data.isEmpty() || hora.isEmpty() || duracaoStr.isEmpty() || descricao.isEmpty()) {
                    Toast.makeText(TelaNovoAtendimento.this, "Preencha todos os campos obrigatórios!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int alunoIda = spEstudantes.getSelectedItemPosition();

                if (alunosList == null || alunosList.isEmpty() || alunoIda < 0 || alunoIda >= alunosList.size()) {
                    Toast.makeText(TelaNovoAtendimento.this, "Selecione um aluno válido!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int alunoId = alunosList.get(alunoIda).getId();
                int duracao = Integer.parseInt(duracaoStr);
                String tipo = spTipoAtendimento.getSelectedItem().toString();

                String modalidade = "";
                if (rgModalidade.getCheckedRadioButtonId() == R.id.rbPresencial) {
                    modalidade += "PRESENCIAL";
                } else {
                    modalidade += "ONLINE";
                }

                Atendimentos at;
                if (modoEdicao && atendimentoEditado != null) {
                    at = atendimentoEditado;
                } else {
                    at = new Atendimentos();
                }

                if (professorLogado != null) {
                    at.setProfessorId(professorLogado.getId());
                }
                at.setAlunoId(alunoId);
                at.setDataPrevista(data);
                at.setHoraPrevista(hora);
                at.setDuracao(duracao);
                at.setTipo(tipo);
                at.setModalidade(modalidade);
                at.setDescricao(descricao);
                at.setSituacao("AGENDADO");
                at.setLocalLink(etLocalLink.getText().toString().trim());
                at.setObservacoes(etObservacoes.getText().toString().trim());
                at.setDisciplina(etDisciplina.getText().toString().trim());

                if (modoEdicao) {
                    if (atendimentosController.AlteraAtendimento(at)) {
                        Toast.makeText(TelaNovoAtendimento.this, "Atendimento atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TelaNovoAtendimento.this, "Erro ao atualizar atendimento!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    if (atendimentosController.insereAtendimento(at)) {
                        Toast.makeText(TelaNovoAtendimento.this, "Atendimento salvo com sucesso!", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TelaNovoAtendimento.this, "Erro ao salvar atendimento!", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }

    private void carregarAlunos() {
        alunosList = alunosController.ConsultaAlunos();
        List<String> nomes = new ArrayList<>();

        if (alunosList != null && !alunosList.isEmpty()) {
            for (Alunos al : alunosList) {
                nomes.add(al.getNome());
            }
        } else {
            nomes.add("Nenhum Aluno encontrado");
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, nomes);
        spEstudantes.setAdapter(adapter);
    }

    private void carregarTiposAtendimento() {
        String[] tipos = {"DUVIDAS", "TCC", "PROJETOS", "PRATICAS"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, tipos);
        spTipoAtendimento.setAdapter(adapter);
    }

    private void preencherDadosParaEdicao() {

        tvTituloForm.setText("Editar atendimento");
        btnSalvarAtendimento.setText("Atualizar Atendimento");

        etData.setText(atendimentoEditado.getDataPrevista());
        etHora.setText(atendimentoEditado.getHoraPrevista());
        etDuracao.setText(String.valueOf(atendimentoEditado.getDuracao()));
        etDescricao.setText(atendimentoEditado.getDescricao());

        if (atendimentoEditado.getDisciplina() != null) {
            etDisciplina.setText(atendimentoEditado.getDisciplina());
        }

        if (atendimentoEditado.getLocalLink() != null) {
            etLocalLink.setText(atendimentoEditado.getLocalLink());
        }

        if (atendimentoEditado.getObservacoes() != null) {
            etObservacoes.setText(atendimentoEditado.getObservacoes());
        }

        if ("PRESENCIAL".equals(atendimentoEditado.getModalidade())) {
            rgModalidade.check(R.id.rbPresencial);
        } else {
            rgModalidade.check(R.id.rbRemoto);
        }

        if (alunosList != null) {
            for (int i = 0; i < alunosList.size(); i++) {
                if (alunosList.get(i).getId() == atendimentoEditado.getAlunoId()) {
                    spEstudantes.setSelection(i);
                    break;
                }
            }
        }

        String tipoEditado = atendimentoEditado.getTipo();
        if (tipoEditado != null) {
            String[] tipos = {"DUVIDAS", "TCC", "PROJETOS", "PRATICAS"};
            for (int i = 0; i < tipos.length; i++) {
                if (tipos[i].equals(tipoEditado)) {
                    spTipoAtendimento.setSelection(i);
                    break;
                }
            }
        }
    }
}