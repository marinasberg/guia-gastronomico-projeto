package com.projetoads.guia_gastronomico.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.dto.ReviewResponse;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.model.Review;

/** Acesso à tabela reviews com JDBC (JdbcTemplate). */
@Repository
public class ReviewRepository {

    private final JdbcTemplate jdbc;

    public ReviewRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static final RowMapper<Review> MAPPER = (rs, rowNum) -> new Review(
            rs.getLong("id"),
            rs.getLong("restaurant_id"),
            rs.getLong("user_id"),
            rs.getInt("stars"),
            rs.getString("comment"),
            rs.getTimestamp("created_at").toInstant());

    /**
     * JOIN com users para trazer o nome do autor (e se ele tem foto) junto da avaliação.
     * As fotos da avaliação vêm vazias aqui; o ReviewService preenche depois (ver withPhotos).
     */
    private static final String SELECT_RESPONSE = """
            SELECT v.id, v.restaurant_id, v.user_id, u.name AS author_name,
                   (u.photo IS NOT NULL) AS author_has_photo,
                   v.stars, v.comment, v.created_at
            FROM reviews v
            JOIN users u ON u.id = v.user_id
            """;

    private static final RowMapper<ReviewResponse> RESPONSE_MAPPER = (rs, rowNum) -> new ReviewResponse(
            rs.getLong("id"),
            rs.getLong("restaurant_id"),
            rs.getLong("user_id"),
            rs.getString("author_name"),
            UserResponse.photoUrl(rs.getLong("user_id"), rs.getBoolean("author_has_photo")),
            rs.getInt("stars"),
            rs.getString("comment"),
            rs.getTimestamp("created_at").toInstant(),
            List.of());

    public List<ReviewResponse> findByRestaurantId(Long restaurantId) {
        return jdbc.query(SELECT_RESPONSE + " WHERE v.restaurant_id = ? ORDER BY v.created_at DESC",
                RESPONSE_MAPPER, restaurantId);
    }

    public Optional<ReviewResponse> findResponseById(Long id) {
        return jdbc.query(SELECT_RESPONSE + " WHERE v.id = ?", RESPONSE_MAPPER, id).stream().findFirst();
    }

    public Optional<Review> findById(Long id) {
        return jdbc.query("SELECT id, restaurant_id, user_id, stars, comment, created_at FROM reviews WHERE id = ?",
                MAPPER, id).stream().findFirst();
    }

    /** Regra "uma avaliação por usuário em cada restaurante". */
    public boolean existsByRestaurantAndUser(Long restaurantId, Long userId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM reviews WHERE restaurant_id = ? AND user_id = ?", Integer.class,
                restaurantId, userId);
        return count != null && count > 0;
    }

    public Review insert(Review r) {
        Long id = jdbc.queryForObject("""
                INSERT INTO reviews (restaurant_id, user_id, stars, comment, created_at)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """, Long.class,
                r.restaurantId(), r.userId(), r.stars(), r.comment(), Timestamp.from(r.createdAt()));
        return new Review(id, r.restaurantId(), r.userId(), r.stars(), r.comment(), r.createdAt());
    }

    /** As fotos da avaliação são apagadas em cascata pelo banco (ON DELETE CASCADE). */
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM reviews WHERE id = ?", id);
    }
}
