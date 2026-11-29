package com.projetoads.guia_gastronomico.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.Review;

/**
 * DAO da tabela reviews. HERDA de BaseDAO.
 * O SELECT faz JOIN com users para já trazer o nome do autor (e se ele tem foto).
 */
@Repository
public class ReviewDAO extends BaseDAO<Review> {

    private static final String SELECT = """
            SELECT v.id, v.restaurant_id, v.user_id, v.stars, v.comment, v.created_at,
                   u.name AS author_name,
                   (u.photo IS NOT NULL) AS author_has_photo
            FROM reviews v
            JOIN users u ON u.id = v.user_id
            """;

    public ReviewDAO(DataSource dataSource) {
        super(dataSource);
    }

    public List<Review> findByRestaurantId(Long restaurantId) {
        return buscarLista(SELECT + " WHERE v.restaurant_id = ? ORDER BY v.created_at DESC", restaurantId);
    }

    public Review findById(Long id) {
        return buscarUm(SELECT + " WHERE v.id = ?", id);
    }

    /** Regra "uma avaliação por usuário em cada restaurante". */
    public boolean existsByRestaurantAndUser(Long restaurantId, Long userId) {
        return existe("SELECT COUNT(*) FROM reviews WHERE restaurant_id = ? AND user_id = ?", restaurantId, userId);
    }

    /** Insere e devolve o mesmo objeto com o id gerado pelo banco. */
    public Review insert(Review r) {
        Long id = inserir("INSERT INTO reviews (restaurant_id, user_id, stars, comment, created_at) VALUES (?, ?, ?, ?, ?)",
                r.getRestaurantId(), r.getUserId(), r.getStars(), r.getComment(), Timestamp.from(r.getCreatedAt()));
        r.setId(id);
        return r;
    }

    /** As fotos da avaliação são apagadas em cascata pelo banco (ON DELETE CASCADE). */
    public void deleteById(Long id) {
        executar("DELETE FROM reviews WHERE id = ?", id);
    }

    /** SOBRESCRITA do método abstrato da classe pai: linha do ResultSet → Review. */
    @Override
    protected Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setId(rs.getLong("id"));
        r.setRestaurantId(rs.getLong("restaurant_id"));
        r.setUserId(rs.getLong("user_id"));
        r.setStars(rs.getInt("stars"));
        r.setComment(rs.getString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        r.setAuthorName(rs.getString("author_name"));
        if (rs.getBoolean("author_has_photo")) {
            r.setAuthorPhotoUrl("/api/users/" + r.getUserId() + "/photo");
        }
        return r;
    }
}
