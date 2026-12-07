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


        String sql = "SELECT atendimentos.id, atendimentos.aluno_id, alunos.nome, atendimentos.data_prevista, atendimentos.hora_prevista, " +
                "atendimentos.descricao, atendimentos.local_link, atendimentos.tipo, atendimentos.duracao, atendimentos.disciplina, " +
                "atendimentos.modalidade, atendimentos.observacoes, atendimentos.situacao, atendimentos.motivo_cancelamento " +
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
                a.setDuracao(c.getInt(8));
                a.setDisciplina(c.getString(9));
                a.setModalidade(c.getString(10));
                a.setObservacoes(c.getString(11));
                a.setSituacao(c.getString(12));
                if (!c.isNull(13)) {
                    a.setMotivoCancelamento(c.getString(13));
                }
                a.setProfessorId(pf.getId());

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


        String sql = "SELECT atendimentos.id, atendimentos.aluno_id, alunos.nome, atendimentos.data_prevista, atendimentos.hora_prevista, " +
                "atendimentos.descricao, atendimentos.local_link, atendimentos.tipo, atendimentos.situacao, atendimentos.disciplina, " +
                "atendimentos.duracao, atendimentos.modalidade, atendimentos.observacoes, atendimentos.motivo_cancelamento, " +
                "atendimentos.conteudo_tratado, atendimentos.compareceu " +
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
                    a.setDuracao(c.getInt(10));
                    a.setModalidade(c.getString(11));
                    a.setObservacoes(c.getString(12));
                    a.setMotivoCancelamento(c.getString(13));
                    a.setConteudoTratado(c.getString(14));
                    if (!c.isNull(15)) {
                        a.setCompareceu(c.getInt(15) == 1);
                    }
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
        String modalidade = at.getModalidade();
        if (modalidade == null || modalidade.trim().isEmpty()) {
            modalidade = "PRESENCIAL";
        }

        String slq = "INSERT INTO Atendimentos " +
                "(aluno_id, professor_id, data_prevista, hora_prevista, duracao, disciplina, tipo, modalidade, local_link, descricao, observacoes, situacao) "
                + "VALUES ('" + at.getAlunoId() + "','" + at.getProfessorId() + "','" + at.getDataPrevista() + "','" + at.getHoraPrevista()
                + "','" + at.getDuracao() + "','" + at.getDisciplina() + "','" + at.getTipo() + "','" + modalidade + "','" + at.getLocalLink() + "','" + at.getDescricao() + "','" + at.getObservacoes() + "','" + at.getSituacao() + "'); ";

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
        String modalidade = at.getModalidade();
        if (modalidade == null || modalidade.trim().isEmpty()) {
            modalidade = "PRESENCIAL";
        }

        String slq = "UPDATE Atendimentos SET " +
                "aluno_id = '" + at.getAlunoId() + "', " +
                "professor_id = '" + at.getProfessorId() + "', " +
                "data_prevista = '" + at.getDataPrevista() + "', " +
                "hora_prevista = '" + at.getHoraPrevista() + "', " +
                "duracao = '" + at.getDuracao() + "', " +
                "disciplina = '" + at.getDisciplina() + "', " +
                "tipo = '" + at.getTipo() + "', " +
                "modalidade = '" + modalidade + "', " +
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
        String slq = "UPDATE Atendimentos SET situacao = 'CANCELADO', motivo_cancelamento = '" + (at.getMotivoCancelamento() != null ? at.getMotivoCancelamento() : "") + "' WHERE id = " + at.getId() + ";";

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