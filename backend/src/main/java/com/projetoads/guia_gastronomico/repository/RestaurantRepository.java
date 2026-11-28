package com.projetoads.guia_gastronomico.repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.dto.RestaurantResponse;
import com.projetoads.guia_gastronomico.model.Restaurant;

/**
 * Acesso à tabela restaurants com JDBC (JdbcTemplate).
 *
 * Há dois "formatos" de leitura:
 *  - Restaurant (model): a linha completa, incluindo os bytes da foto. Usado para
 *    editar e para servir a imagem.
 *  - RestaurantResponse (dto): dados para a tela, com a média de estrelas e a
 *    quantidade de avaliações calculadas no SQL (AVG/COUNT) e SEM os bytes da foto.
 */
@Repository
public class RestaurantRepository {

    private final JdbcTemplate jdbc;

    public RestaurantRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ---------- Leitura completa (model) ----------

    private static final String SELECT_FULL = """
            SELECT id, name, description, address, cuisine, photo, photo_content_type, created_by, created_at
            FROM restaurants
            """;

    private static final RowMapper<Restaurant> FULL_MAPPER = (rs, rowNum) -> new Restaurant(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description"),
            rs.getString("address"),
            rs.getString("cuisine"),
            rs.getBytes("photo"),
            rs.getString("photo_content_type"),
            rs.getObject("created_by", Long.class),
            rs.getTimestamp("created_at").toInstant());

    // ---------- Leitura resumida (dto com média e contagem) ----------

    /**
     * LEFT JOIN + GROUP BY: cada restaurante aparece uma vez, com a média (AVG) e a
     * quantidade (COUNT) das suas avaliações. COALESCE garante 0 quando não há avaliação.
     */
    private static final String SELECT_SUMMARY = """
            SELECT r.id, r.name, r.description, r.address, r.cuisine,
                   (r.photo IS NOT NULL)              AS has_photo,
                   r.created_at,
                   ROUND(COALESCE(AVG(v.stars), 0), 1) AS average_stars,
                   COUNT(v.id)                        AS review_count
            FROM restaurants r
            LEFT JOIN reviews v ON v.restaurant_id = r.id
            """;

    private static final String GROUP_ORDER = " GROUP BY r.id ORDER BY r.name";

    private static final RowMapper<RestaurantResponse> SUMMARY_MAPPER = (rs, rowNum) -> {
        long id = rs.getLong("id");
        // A foto não trafega na listagem: só a URL para buscá-la depois, se existir
        String photoUrl = rs.getBoolean("has_photo") ? "/api/restaurants/" + id + "/photo" : null;
        return new RestaurantResponse(
                id,
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("address"),
                rs.getString("cuisine"),
                photoUrl,
                rs.getTimestamp("created_at").toInstant(),
                rs.getDouble("average_stars"),
                rs.getLong("review_count"));
    };

    /**
     * SOBRECARGA (overload): dois métodos com o mesmo nome e parâmetros diferentes.
     * Esta versão sem argumentos lista todos os restaurantes.
     */
    public List<RestaurantResponse> findAll() {
        return jdbc.query(SELECT_SUMMARY + GROUP_ORDER, SUMMARY_MAPPER);
    }

    /**
     * SOBRECARGA (overload): esta versão recebe um termo e filtra pelo nome.
     * LOWER dos dois lados torna a busca insensível a maiúsculas/minúsculas e o
     * "%" faz o LIKE casar com qualquer parte do nome. O termo entra como
     * parâmetro do PreparedStatement, nunca concatenado no SQL (evita SQL injection).
     */
    public List<RestaurantResponse> findAll(String search) {
        String sql = SELECT_SUMMARY + " WHERE LOWER(r.name) LIKE LOWER(?)" + GROUP_ORDER;
        return jdbc.query(sql, SUMMARY_MAPPER, "%" + search + "%");
    }

    public Optional<RestaurantResponse> findSummaryById(Long id) {
        List<RestaurantResponse> rows = jdbc.query(SELECT_SUMMARY + " WHERE r.id = ? GROUP BY r.id", SUMMARY_MAPPER, id);
        return rows.stream().findFirst();
    }

    public Optional<Restaurant> findById(Long id) {
        List<Restaurant> rows = jdbc.query(SELECT_FULL + " WHERE id = ?", FULL_MAPPER, id);
        return rows.stream().findFirst();
    }

    public boolean existsById(Long id) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM restaurants WHERE id = ?", Integer.class, id);
        return count != null && count > 0;
    }

    /** Sem id → INSERT; com id → UPDATE. Devolve o objeto com o id preenchido. */
    public Restaurant save(Restaurant r) {
        if (r.id() == null) {
            Long id = jdbc.queryForObject("""
                    INSERT INTO restaurants (name, description, address, cuisine, photo, photo_content_type, created_by, created_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    RETURNING id
                    """, Long.class,
                    r.name(), r.description(), r.address(), r.cuisine(), r.photo(), r.photoContentType(),
                    r.createdBy(), Timestamp.from(r.createdAt()));
            return new Restaurant(id, r.name(), r.description(), r.address(), r.cuisine(), r.photo(),
                    r.photoContentType(), r.createdBy(), r.createdAt());
        }
        jdbc.update("""
                UPDATE restaurants
                SET name = ?, description = ?, address = ?, cuisine = ?, photo = ?, photo_content_type = ?
                WHERE id = ?
                """,
                r.name(), r.description(), r.address(), r.cuisine(), r.photo(), r.photoContentType(), r.id());
        return r;
    }

    /** As avaliações e fotos são apagadas em cascata pelo banco (ON DELETE CASCADE). */
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM restaurants WHERE id = ?", id);
    }
}
