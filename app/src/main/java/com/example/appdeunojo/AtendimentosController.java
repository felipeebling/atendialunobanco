package com.example.appdeunojo;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AtendimentosController implements Serializable {
    private SQLiteDatabase db;
    private conectadb banco;

    public AtendimentosController(Context contexto) {
        this.banco = new conectadb(contexto);
    }

    public Atendimentos ProximoAtendimento(Professores pf) {

        String sql = "SELECT atendimentos.id, atendimentos.aluno_id, alunos.nome, atendimentos.data_prevista, atendimentos.hora_prevista, atendimentos.descricao, atendimentos.local_link, atendimentos.tipo " +
                "FROM atendimentos, alunos " +
                "WHERE atendimentos.aluno_id = alunos.id AND atendimentos.professor_id = " + pf.getId() + " AND atendimentos.situacao = 'AGENDADO' AND atendimentos.data_prevista >= date('now') " +
                "ORDER BY atendimentos.data_prevista ASC, atendimentos.hora_prevista ASC LIMIT 1 ; ";

        try {
            SQLiteDatabase bd = banco.getReadableDatabase();
            Cursor c = bd.rawQuery(sql, null);

            if (c != null && c.moveToFirst()) {
                Atendimentos a = new Atendimentos();
                a.setId(c.getInt(0));
                a.setAlunoId(c.getInt(1));
                a.setNomeAluno(c.getString(2));
                a.setDataPrevista(c.getString(3));
                a.setHoraPrevista(c.getString(4));
                a.setDescricao(c.getString(5));
                a.setLocalLink(c.getString(6));
                a.setTipo(c.getString(7));
                a.setProfessorId(pf.getId());
                a.setSituacao("AGENDADO");

                c.close();
                bd.close();
                return a;
            }
            if (c != null) c.close();
            bd.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Atendimentos> ConsultaHistoricoFiltrado(Professores pf, String nomeAluno, String situacao, String data) {
        ArrayList<Atendimentos> lista = new ArrayList<>();
        if (pf == null) return lista;

        String sql = "SELECT atendimentos.id, atendimentos.aluno_id, alunos.nome, atendimentos.data_prevista, atendimentos.hora_prevista, atendimentos.descricao, atendimentos.local_link, atendimentos.tipo, atendimentos.situacao, atendimentos.disciplina " +
                "FROM atendimentos, alunos " +
                "WHERE atendimentos.aluno_id = alunos.id AND atendimentos.professor_id = " + pf.getId();

        if (nomeAluno != null && !nomeAluno.trim().isEmpty()) {
            sql = sql + " AND alunos.nome LIKE '%" + nomeAluno.trim() + "%'";
        }

        if (situacao != null && !situacao.trim().isEmpty() && !situacao.equalsIgnoreCase("Todas")) {
            sql = sql + " AND atendimentos.situacao = '" + situacao.trim() + "'";
        }

        if (data != null && !data.trim().isEmpty()) {
            sql = sql + " AND atendimentos.data_prevista LIKE '%" + data.trim() + "%'";
        }

        sql = sql + " ORDER BY atendimentos.data_prevista DESC, atendimentos.hora_prevista DESC";

        try {
            SQLiteDatabase bd = banco.getReadableDatabase();
            Cursor c = bd.rawQuery(sql, null);

            if (c != null && c.moveToFirst()) {
                do {
                    Atendimentos a = new Atendimentos();
                    a.setId(c.getInt(0));
                    a.setAlunoId(c.getInt(1));
                    a.setNomeAluno(c.getString(2));
                    a.setDataPrevista(c.getString(3));
                    a.setHoraPrevista(c.getString(4));
                    a.setDescricao(c.getString(5));
                    a.setLocalLink(c.getString(6));
                    a.setTipo(c.getString(7));
                    a.setSituacao(c.getString(8));
                    a.setDisciplina(c.getString(9));
                    a.setProfessorId(pf.getId());

                    lista.add(a);
                } while (c.moveToNext());
            }
            if (c != null) c.close();
            bd.close();
            return lista;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lista;
    }

    public boolean insereAtendimento(Atendimentos at) {

        String slq = "INSERT INTO Atendimentos " +
                "(aluno_id, professor_id, data_prevista, hora_prevista, duracao, disciplina, tipo, modalidade, local_link, descricao, observacoes, situacao) "
                + "VALUES ('" + at.getAlunoId() + "','" + at.getProfessorId() + "','" + at.getDataPrevista() + "','" + at.getHoraPrevista()
                + "','" + at.getDuracao() + "','" + at.getDisciplina() + "','" + at.getTipo() + "','" + at.getModalidade() + "','" + at.getLocalLink() + "','" + at.getDescricao() + "','" + at.getObservacoes() + "','" + at.getSituacao() + "'); ";

        try {
            SQLiteDatabase db = banco.getWritableDatabase();
            db.execSQL(slq);
            db.close();
            return true;
        } catch (Exception ex) {
            System.out.println(ex);
            return false;
        }


    }

    public boolean AlteraAtendimento(Atendimentos at) {

        String slq = "UPDATE Atendimentos SET " +
                "aluno_id = '" + at.getAlunoId() + "', " +
                "professor_id = '" + at.getProfessorId() + "', " +
                "data_prevista = '" + at.getDataPrevista() + "', " +
                "hora_prevista = '" + at.getHoraPrevista() + "', " +
                "duracao = '" + at.getDuracao() + "', " +
                "disciplina = '" + at.getDisciplina() + "', " +
                "tipo = '" + at.getTipo() + "', " +
                "modalidade = '" + at.getModalidade() + "', " +
                "local_link = '" + at.getLocalLink() + "', " +
                "descricao = '" + at.getDescricao() + "', " +
                "observacoes = '" + at.getObservacoes() + "', " +
                "situacao = '" + at.getSituacao() + "' " +
                "WHERE id = " + at.getId() + ";";

        try {
            SQLiteDatabase db = banco.getWritableDatabase();
            db.execSQL(slq);
            db.close();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public int contaAtendimentos(int professorId, String situacao) {
        String sql = "SELECT COUNT(*) FROM atendimentos WHERE professor_id = " + professorId + " AND situacao = '" + situacao + "'";
        try {
            SQLiteDatabase bd = banco.getReadableDatabase();
            Cursor c = bd.rawQuery(sql, null);
            int count = 0;
            if (c.moveToFirst()) {
                count = c.getInt(0);
            }
            c.close();
            bd.close();
            return count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public boolean RegistrarResultado(Atendimentos at) {
        int comp = 0;
        if (at.getCompareceu() != null && at.getCompareceu()) {
            comp = 1;
        }

        String slq = "UPDATE Atendimentos SET " +
                "situacao = '" + at.getSituacao() + "', " +
                "conteudo_tratado = '" + at.getConteudoTratado() + "', " +
                "compareceu = " + comp + ", " +
                "observacoes = '" + at.getObservacoes() + "' " +
                "WHERE id = " + at.getId() + ";";

        try {
            SQLiteDatabase db = banco.getWritableDatabase();
            db.execSQL(slq);
            db.close();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    public boolean CancelarAtendimento(Atendimentos at) {
        String slq = "UPDATE Atendimentos SET situacao = 'CANCELADO' WHERE id = " + at.getId() + ";";

        try {
            SQLiteDatabase db = banco.getWritableDatabase();
            db.execSQL(slq);
            db.close();
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}
