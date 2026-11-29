package com.projetoads.guia_gastronomico.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.Restaurant;

/**
 * DAO da tabela restaurants. HERDA de BaseDAO.
 *
 * Há dois SELECTs diferentes:
 *  - RESUMO (mapRow): usado nas listagens e no detalhe. Não traz os bytes da foto
 *    e já calcula a média de estrelas (AVG) e a quantidade de avaliações (COUNT)
 *    com um LEFT JOIN em reviews + GROUP BY.
 *  - COMPLETO (findWithPhoto): traz a linha inteira, incluindo a foto. Usado para
 *    editar e para servir a imagem. Como o mapeamento é diferente do mapRow,
 *    esse método escreve o JDBC "à mão".
 */
@Repository
public class RestaurantDAO extends BaseDAO<Restaurant> {

    private static final String SELECT_RESUMO = """
            SELECT r.id, r.name, r.description, r.address, r.cuisine, r.created_by, r.created_at,
                   (r.photo IS NOT NULL) AS has_photo,
                   ROUND(COALESCE(AVG(v.stars), 0), 1) AS average_stars,
                   COUNT(v.id) AS review_count
            FROM restaurants r
            LEFT JOIN reviews v ON v.restaurant_id = r.id
            """;

    public RestaurantDAO(DataSource dataSource) {
        super(dataSource);
    }

    /**
     * SOBRECARGA (overload): dois métodos com o mesmo nome e parâmetros diferentes.
     * Esta versão sem argumentos lista todos os restaurantes.
     */
    public List<Restaurant> findAll() {
        return buscarLista(SELECT_RESUMO + " GROUP BY r.id ORDER BY r.name");
    }

    /**
     * SOBRECARGA (overload): esta versão recebe um termo e filtra pelo nome.
     * LOWER dos dois lados torna a busca insensível a maiúsculas/minúsculas e o
     * "%" faz o LIKE casar com qualquer parte do nome. O termo entra como
     * parâmetro do PreparedStatement, nunca concatenado no SQL (evita SQL injection).
     */
    public List<Restaurant> findAll(String search) {
        return buscarLista(SELECT_RESUMO + " WHERE LOWER(r.name) LIKE LOWER(?) GROUP BY r.id ORDER BY r.name",
                "%" + search + "%");
    }

    /** Resumo (sem foto, com média e contagem) de um restaurante, ou null. */
    public Restaurant findById(Long id) {
        return buscarUm(SELECT_RESUMO + " WHERE r.id = ? GROUP BY r.id", id);
    }

    public boolean existsById(Long id) {
        return existe("SELECT COUNT(*) FROM restaurants WHERE id = ?", id);
    }

    /** Insere e devolve o mesmo objeto com o id gerado pelo banco. */
    public Restaurant insert(Restaurant r) {
        Long id = inserir("""
                INSERT INTO restaurants (name, description, address, cuisine, photo, photo_content_type, created_by, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """,
                r.getName(), r.getDescription(), r.getAddress(), r.getCuisine(), r.getPhoto(),
                r.getPhotoContentType(), r.getCreatedBy(), Timestamp.from(r.getCreatedAt()));
        r.setId(id);
        return r;
    }

    public void update(Restaurant r) {
        executar("""
                UPDATE restaurants
                SET name = ?, description = ?, address = ?, cuisine = ?, photo = ?, photo_content_type = ?
                WHERE id = ?
                """,
                r.getName(), r.getDescription(), r.getAddress(), r.getCuisine(), r.getPhoto(),
                r.getPhotoContentType(), r.getId());
    }

    /** As avaliações e fotos são apagadas em cascata pelo banco (ON DELETE CASCADE). */
    public void deleteById(Long id) {
        executar("DELETE FROM restaurants WHERE id = ?", id);
    }

    /** Linha completa, incluindo os bytes da foto, ou null. */
    public Restaurant findWithPhoto(Long id) {
        String sql = "SELECT id, name, description, address, cuisine, photo, photo_content_type, created_by, created_at "
                   + "FROM restaurants WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Restaurant r = new Restaurant();
                r.setId(rs.getLong("id"));
                r.setName(rs.getString("name"));
                r.setDescription(rs.getString("description"));
                r.setAddress(rs.getString("address"));
                r.setCuisine(rs.getString("cuisine"));
                r.setPhoto(rs.getBytes("photo"));
                r.setPhotoContentType(rs.getString("photo_content_type"));
                r.setCreatedBy(rs.getObject("created_by", Long.class));
                r.setCreatedAt(rs.getTimestamp("created_at").toInstant());
                return r;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar restaurante com foto", e);
        }
    }

    /** SOBRESCRITA do método abstrato da classe pai: linha do SELECT_RESUMO → Restaurant. */
    @Override
    protected Restaurant mapRow(ResultSet rs) throws SQLException {
        Restaurant r = new Restaurant();
        r.setId(rs.getLong("id"));
        r.setName(rs.getString("name"));
        r.setDescription(rs.getString("description"));
        r.setAddress(rs.getString("address"));
        r.setCuisine(rs.getString("cuisine"));
        r.setCreatedBy(rs.getObject("created_by", Long.class));
        r.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        r.setAverageStars(rs.getDouble("average_stars"));
        r.setReviewCount(rs.getLong("review_count"));
        // A foto não trafega na listagem: só a URL para buscá-la depois, se existir
        if (rs.getBoolean("has_photo")) {
            r.setPhotoUrl("/api/restaurants/" + r.getId() + "/photo");
        }
        return r;
    }
}
