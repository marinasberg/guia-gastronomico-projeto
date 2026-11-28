package com.projetoads.guia_gastronomico.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.ReviewPhoto;

/** Acesso à tabela review_photos com JDBC (JdbcTemplate). */
@Repository
public class ReviewPhotoRepository {

    private final JdbcTemplate jdbc;

    public ReviewPhotoRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Mapper SEM os bytes: usado na listagem, onde só precisamos dos metadados. */
    private static final RowMapper<ReviewPhoto> META_MAPPER = (rs, rowNum) -> new ReviewPhoto(
            rs.getLong("id"),
            rs.getLong("review_id"),
            rs.getString("content_type"),
            rs.getInt("size_bytes"),
            null);

    /** Mapper COM os bytes: usado só quando a imagem vai ser exibida. */
    private static final RowMapper<ReviewPhoto> FULL_MAPPER = (rs, rowNum) -> new ReviewPhoto(
            rs.getLong("id"),
            rs.getLong("review_id"),
            rs.getString("content_type"),
            rs.getInt("size_bytes"),
            rs.getBytes("data"));

    public List<ReviewPhoto> findByReviewId(Long reviewId) {
        return jdbc.query("SELECT id, review_id, content_type, size_bytes FROM review_photos WHERE review_id = ? ORDER BY id",
                META_MAPPER, reviewId);
    }

    public Optional<ReviewPhoto> findById(Long id) {
        return jdbc.query("SELECT id, review_id, content_type, size_bytes, data FROM review_photos WHERE id = ?",
                FULL_MAPPER, id).stream().findFirst();
    }

    public ReviewPhoto insert(ReviewPhoto p) {
        Long id = jdbc.queryForObject("""
                INSERT INTO review_photos (review_id, content_type, size_bytes, data)
                VALUES (?, ?, ?, ?)
                RETURNING id
                """, Long.class,
                p.reviewId(), p.contentType(), p.sizeBytes(), p.data());
        return new ReviewPhoto(id, p.reviewId(), p.contentType(), p.sizeBytes(), p.data());
    }
}
