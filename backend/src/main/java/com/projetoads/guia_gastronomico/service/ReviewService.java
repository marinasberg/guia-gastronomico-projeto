package com.projetoads.guia_gastronomico.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.ReviewResponse;
import com.projetoads.guia_gastronomico.dto.ReviewResponse.PhotoResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Review;
import com.projetoads.guia_gastronomico.model.ReviewPhoto;
import com.projetoads.guia_gastronomico.repository.RestaurantRepository;
import com.projetoads.guia_gastronomico.repository.ReviewPhotoRepository;
import com.projetoads.guia_gastronomico.repository.ReviewRepository;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de negócio das avaliações. */
@Service
public class ReviewService {

    static final int MAX_PHOTOS = 5;
    static final int MAX_COMMENT_LENGTH = 2000;

    private final ReviewRepository reviews;
    private final ReviewPhotoRepository photos;
    private final RestaurantRepository restaurants;

    public ReviewService(ReviewRepository reviews, ReviewPhotoRepository photos, RestaurantRepository restaurants) {
        this.reviews = reviews;
        this.photos = photos;
        this.restaurants = restaurants;
    }

    public List<ReviewResponse> listByRestaurant(Long restaurantId) {
        if (!restaurants.existsById(restaurantId)) {
            throw ApiException.notFound("Restaurante não encontrado");
        }
        return reviews.findByRestaurantId(restaurantId).stream().map(this::withPhotos).toList();
    }

    /**
     * Cria a avaliação e grava as fotos. @Transactional faz tudo acontecer em uma
     * única transação JDBC: se uma foto falhar, a avaliação também é desfeita.
     */
    @Transactional
    public ReviewResponse create(Long restaurantId, AuthenticatedUser user, int stars, String comment,
                                 List<MultipartFile> files) {
        if (!restaurants.existsById(restaurantId)) {
            throw ApiException.notFound("Restaurante não encontrado");
        }
        if (stars < 1 || stars > 5) {
            throw ApiException.badRequest("A nota deve ser entre 1 e 5 estrelas");
        }
        if (comment != null && comment.length() > MAX_COMMENT_LENGTH) {
            throw ApiException.badRequest("Comentário excede " + MAX_COMMENT_LENGTH + " caracteres");
        }
        if (reviews.existsByRestaurantAndUser(restaurantId, user.id())) {
            throw ApiException.conflict("Você já avaliou este restaurante");
        }
        // Ignora "slots" vazios do formulário e valida cada arquivo antes de gravar qualquer coisa
        List<MultipartFile> validFiles = files == null ? List.of() : files.stream().filter(f -> !f.isEmpty()).toList();
        if (validFiles.size() > MAX_PHOTOS) {
            throw ApiException.badRequest("Máximo de " + MAX_PHOTOS + " fotos por avaliação");
        }
        validFiles.forEach(ImageValidator::validate);

        String cleanComment = (comment == null || comment.isBlank()) ? null : comment.trim();
        Review saved = reviews.insert(new Review(null, restaurantId, user.id(), stars, cleanComment, Instant.now()));

        for (MultipartFile f : validFiles) {
            photos.insert(new ReviewPhoto(null, saved.id(), f.getContentType(), (int) f.getSize(),
                    ImageValidator.bytes(f)));
        }

        ReviewResponse created = reviews.findResponseById(saved.id())
                .orElseThrow(() -> ApiException.notFound("Avaliação não encontrada"));
        return withPhotos(created);
    }

    /** O dono apaga a própria avaliação; ADMIN pode apagar qualquer uma. */
    public void delete(Long reviewId, AuthenticatedUser user) {
        Review review = reviews.findById(reviewId)
                .orElseThrow(() -> ApiException.notFound("Avaliação não encontrada"));
        if (!review.userId().equals(user.id()) && !user.isAdmin()) {
            throw ApiException.forbidden("Você só pode excluir as suas próprias avaliações");
        }
        reviews.deleteById(reviewId);
    }

    /** Confere que a foto pertence mesmo à avaliação informada na URL. */
    public ReviewPhoto getPhoto(Long reviewId, Long photoId) {
        return photos.findById(photoId)
                .filter(p -> p.reviewId().equals(reviewId))
                .orElseThrow(() -> ApiException.notFound("Foto não encontrada"));
    }

    /** Busca os metadados das fotos da avaliação e monta as URLs. */
    private ReviewResponse withPhotos(ReviewResponse r) {
        List<PhotoResponse> list = photos.findByReviewId(r.id()).stream()
                .map(p -> new PhotoResponse(p.id(), p.contentType(), p.sizeBytes(),
                        "/api/reviews/" + r.id() + "/photos/" + p.id()))
                .toList();
        return r.withPhotos(list);
    }
}
