package com.projetoads.guia_gastronomico.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/**
 * Acesso à tabela users com JDBC (JdbcTemplate).
 *
 * Padrão usado em todos os repositórios do projeto:
 *  - o SQL fica em constantes/strings, com "?" para os parâmetros (PreparedStatement);
 *  - um RowMapper converte cada linha do ResultSet em um record do model;
 *  - jdbc.query(...) para SELECT com várias linhas, queryForObject(...) para um valor,
 *    update(...) para INSERT/UPDATE/DELETE.
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * RowMapper é uma interface do Spring JDBC com um único método (mapRow).
     * Aqui ela é implementada com uma lambda: recebe a linha atual (rs) e devolve um User.
     */
    private static final RowMapper<User> MAPPER = (rs, rowNum) -> new User(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("password_hash"),
            Role.valueOf(rs.getString("role")),
            rs.getBytes("photo"),
            rs.getString("photo_content_type"),
            rs.getTimestamp("created_at").toInstant());

    private static final String SELECT = """
            SELECT id, name, email, password_hash, role, photo, photo_content_type, created_at FROM users
            """;

    public Optional<User> findById(Long id) {
        List<User> rows = jdbc.query(SELECT + " WHERE id = ?", MAPPER, id);
        return rows.stream().findFirst();
    }

    public Optional<User> findByEmail(String email) {
        List<User> rows = jdbc.query(SELECT + " WHERE email = ?", MAPPER, email);
        return rows.stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    public boolean existsByRole(Role role) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role = ?", Integer.class, role.name());
        return count != null && count > 0;
    }

    public List<User> findAll() {
        return jdbc.query(SELECT + " ORDER BY name", MAPPER);
    }

    /** INSERT com "RETURNING id" (recurso do PostgreSQL) para já obter o id gerado. */
    public User insert(User u) {
        Long id = jdbc.queryForObject("""
                INSERT INTO users (name, email, password_hash, role, created_at)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """, Long.class,
                u.name(), u.email(), u.passwordHash(), u.role().name(), Timestamp.from(u.createdAt()));
        return new User(id, u.name(), u.email(), u.passwordHash(), u.role(), null, null, u.createdAt());
    }

    // ---------- Perfil: cada operação altera só a coluna que lhe diz respeito ----------

    public void updateName(Long id, String name) {
        jdbc.update("UPDATE users SET name = ? WHERE id = ?", name, id);
    }

    public void updatePassword(Long id, String passwordHash) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }

    public void updateRole(Long id, Role role) {
        jdbc.update("UPDATE users SET role = ? WHERE id = ?", role.name(), id);
    }

    /** Passar null/null remove a foto. */
    public void updatePhoto(Long id, byte[] photo, String contentType) {
        jdbc.update("UPDATE users SET photo = ?, photo_content_type = ? WHERE id = ?", photo, contentType, id);
    }
}
