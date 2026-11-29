package com.projetoads.guia_gastronomico.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;

/**
 * DAO da tabela users. HERDA de BaseDAO: o código JDBC (abrir conexão,
 * PreparedStatement, ResultSet, fechar tudo) está na classe pai; aqui ficam só
 * o SQL e o mapRow.
 */
@Repository
public class UserDAO extends BaseDAO<User> {

    private static final String SELECT = "SELECT id, name, email, password_hash, role, photo, photo_content_type, created_at FROM users";

    public UserDAO(DataSource dataSource) {
        super(dataSource);
    }

    public User findById(Long id) {
        return buscarUm(SELECT + " WHERE id = ?", id);
    }

    public User findByEmail(String email) {
        return buscarUm(SELECT + " WHERE email = ?", email);
    }

    public List<User> findAll() {
        return buscarLista(SELECT + " ORDER BY name");
    }

    public boolean existsByEmail(String email) {
        return existe("SELECT COUNT(*) FROM users WHERE email = ?", email);
    }

    public boolean existsByRole(Role role) {
        return existe("SELECT COUNT(*) FROM users WHERE role = ?", role.name());
    }

    /** Insere o usuário (sem foto) e devolve o mesmo objeto com o id gerado pelo banco. */
    public User insert(User u) {
        Long id = inserir("INSERT INTO users (name, email, password_hash, role, created_at) VALUES (?, ?, ?, ?, ?)",
                u.getName(), u.getEmail(), u.getPassword(), u.getRole().name(), Timestamp.from(u.getCreatedAt()));
        u.setId(id);
        return u;
    }

    // ---------- Perfil: cada operação altera só a coluna que lhe diz respeito ----------

    public void updateName(Long id, String name) {
        executar("UPDATE users SET name = ? WHERE id = ?", name, id);
    }

    public void updatePassword(Long id, String passwordHash) {
        executar("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, id);
    }

    public void updateRole(Long id, Role role) {
        executar("UPDATE users SET role = ? WHERE id = ?", role.name(), id);
    }

    /** Passar null/null remove a foto. */
    public void updatePhoto(Long id, byte[] photo, String contentType) {
        executar("UPDATE users SET photo = ?, photo_content_type = ? WHERE id = ?", photo, contentType, id);
    }

    /** SOBRESCRITA do método abstrato da classe pai: linha do ResultSet → User. */
    @Override
    protected User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password_hash"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setPhoto(rs.getBytes("photo"));
        u.setPhotoContentType(rs.getString("photo_content_type"));
        u.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        return u;
    }
}
