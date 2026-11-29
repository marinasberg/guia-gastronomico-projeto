package com.projetoads.guia_gastronomico.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

/**
 * CLASSE ABSTRATA: código JDBC que é igual em todos os DAOs fica aqui, uma vez só.
 * Cada DAO concreto (UserDAO, RestaurantDAO...) HERDA desta classe e só precisa
 * dizer o SQL e como transformar uma linha do ResultSet em objeto (mapRow).
 *
 * T é o tipo do model que o DAO devolve (User, Restaurant, Review, ReviewPhoto).
 *
 * O padrão JDBC em todos os métodos:
 *  1. pega uma Connection do pool (DataSource configurado pelo Spring Boot);
 *  2. monta um PreparedStatement com "?" no lugar dos valores;
 *  3. preenche os "?" na ordem com setObject;
 *  4. executeQuery() para SELECT ou executeUpdate() para INSERT/UPDATE/DELETE;
 *  5. o try-with-resources fecha Connection, PreparedStatement e ResultSet.
 */
public abstract class BaseDAO<T> {

    protected final DataSource dataSource;

    protected BaseDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * MÉTODO ABSTRATO: cada DAO filho é obrigado a implementar, dizendo como
     * converter a linha atual do ResultSet no seu objeto.
     */
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    /** SELECT que devolve várias linhas. */
    protected List<T> buscarLista(String sql, Object... params) {
        List<T> lista = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencher(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapRow(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar o banco", e);
        }
    }

    /** SELECT que devolve uma linha, ou null quando não encontra. */
    protected T buscarUm(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencher(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar o banco", e);
        }
    }

    /** SELECT COUNT(*): true se houver pelo menos uma linha. */
    protected boolean existe(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencher(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao consultar o banco", e);
        }
    }

    /** INSERT que devolve o id gerado pelo banco (coluna BIGSERIAL). */
    protected Long inserir(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getLong("id");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inserir no banco", e);
        }
    }

    /** UPDATE ou DELETE. */
    protected void executar(String sql, Object... params) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            preencher(ps, params);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao gravar no banco", e);
        }
    }

    /** Coloca cada valor no "?" correspondente (JDBC conta a partir de 1). */
    private void preencher(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
