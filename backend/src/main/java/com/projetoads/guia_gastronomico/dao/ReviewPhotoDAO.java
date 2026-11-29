package com.projetoads.guia_gastronomico.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.stereotype.Repository;

import com.projetoads.guia_gastronomico.model.ReviewPhoto;

/**
 * DAO da tabela review_photos. HERDA de BaseDAO.
 * O mapRow lê só os metadados (sem a coluna data), que é o que a listagem precisa.
 * findById, usado para exibir a imagem, lê também os bytes e por isso é feito à mão.
 */
@Repository
public class ReviewPhotoDAO extends BaseDAO<ReviewPhoto> {

    public ReviewPhotoDAO(DataSource dataSource) {
        super(dataSource);
    }

    /** Só os metadados: usado para montar a lista de fotos de uma avaliação. */
    public List<ReviewPhoto> findByReviewId(Long reviewId) {
        return buscarLista("SELECT id, review_id, content_type, size_bytes FROM review_photos WHERE review_id = ? ORDER BY id",
                reviewId);
    }

    public ReviewPhoto insert(ReviewPhoto p) {
        Long id = inserir("INSERT INTO review_photos (review_id, content_type, size_bytes, data) VALUES (?, ?, ?, ?)",
                p.getReviewId(), p.getContentType(), p.getSizeBytes(), p.getData());
        p.setId(id);
        return p;
    }

    /** Com os bytes: usado só quando a imagem vai ser exibida. Devolve null se não existir. */
    public ReviewPhoto findById(Long id) {
        String sql = "SELECT id, review_id, content_type, size_bytes, data FROM review_photos WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                ReviewPhoto p = mapRow(rs);
                p.setData(rs.getBytes("data"));
                return p;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar foto", e);
        }
    }

    /** SOBRESCRITA do método abstrato da classe pai: metadados da foto (sem os bytes). */
    @Override
    protected ReviewPhoto mapRow(ResultSet rs) throws SQLException {
        ReviewPhoto p = new ReviewPhoto();
        p.setId(rs.getLong("id"));
        p.setReviewId(rs.getLong("review_id"));
        p.setContentType(rs.getString("content_type"));
        p.setSizeBytes(rs.getInt("size_bytes"));
        return p;
    }
}
