package com.projetoads.guia_gastronomico.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dao.RestaurantDAO;
import com.projetoads.guia_gastronomico.dao.ReviewDAO;
import com.projetoads.guia_gastronomico.dao.ReviewPhotoDAO;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.ConflictException;
import com.projetoads.guia_gastronomico.exception.ForbiddenException;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.model.Review;
import com.projetoads.guia_gastronomico.model.ReviewPhoto;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de negócio das avaliações. */
@Service
public class ReviewService {

    static final int MAX_PHOTOS = 5;
    static final int MAX_COMMENT_LENGTH = 2000;

    private final ReviewDAO reviewDAO;
    private final ReviewPhotoDAO photoDAO;
    private final RestaurantDAO restaurantDAO;

    public ReviewService(ReviewDAO reviewDAO, ReviewPhotoDAO photoDAO, RestaurantDAO restaurantDAO) {
        this.reviewDAO = reviewDAO;
        this.photoDAO = photoDAO;
        this.restaurantDAO = restaurantDAO;
    }

    public List<Review> listByRestaurant(Long restaurantId) {
        if (!restaurantDAO.existsById(restaurantId)) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        List<Review> reviews = reviewDAO.findByRestaurantId(restaurantId);
        for (Review r : reviews) {
            r.setPhotos(photoDAO.findByReviewId(r.getId()));
        }
        return reviews;
    }

    /**
     * Valida tudo primeiro (nota, comentário, duplicidade, arquivos) e só depois
     * grava a avaliação e as fotos, para não deixar nada pela metade no banco.
     */
    public Review create(Long restaurantId, AuthenticatedUser user, int stars, String comment,
                         List<MultipartFile> files) {
        if (!restaurantDAO.existsById(restaurantId)) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        if (stars < 1 || stars > 5) {
            throw new BadRequestException("A nota deve ser entre 1 e 5 estrelas");
        }
        if (comment != null && comment.length() > MAX_COMMENT_LENGTH) {
            throw new BadRequestException("Comentário excede " + MAX_COMMENT_LENGTH + " caracteres");
        }
        if (reviewDAO.existsByRestaurantAndUser(restaurantId, user.id())) {
            throw new ConflictException("Você já avaliou este restaurante");
        }

        // Ignora "slots" vazios do formulário e valida cada arquivo antes de gravar qualquer coisa
        List<MultipartFile> validFiles = new ArrayList<>();
        if (files != null) {
            for (MultipartFile f : files) {
                if (!f.isEmpty()) {
                    validFiles.add(f);
                }
            }
        }
        if (validFiles.size() > MAX_PHOTOS) {
            throw new BadRequestException("Máximo de " + MAX_PHOTOS + " fotos por avaliação");
        }
        // Lê e valida todas as fotos antes de gravar: se uma for inválida, nada vai para o banco
        List<byte[]> photoBytes = new ArrayList<>();
        for (MultipartFile f : validFiles) {
            photoBytes.add(ImageValidator.read(f));
        }

        String cleanComment = (comment == null || comment.isBlank()) ? null : comment.trim();
        Review review = reviewDAO.insert(new Review(null, restaurantId, user.id(), stars, cleanComment));

        for (int i = 0; i < validFiles.size(); i++) {
            MultipartFile f = validFiles.get(i);
            photoDAO.insert(new ReviewPhoto(null, review.getId(), f.getContentType(), (int) f.getSize(),
                    photoBytes.get(i)));
        }

        Review created = reviewDAO.findById(review.getId());
        created.setPhotos(photoDAO.findByReviewId(created.getId()));
        return created;
    }

    /** O dono apaga a própria avaliação; ADMIN pode apagar qualquer uma. */
    public void delete(Long reviewId, AuthenticatedUser user) {
        Review review = reviewDAO.findById(reviewId);
        if (review == null) {
            throw new NotFoundException("Avaliação não encontrada");
        }
        if (!review.getUserId().equals(user.id()) && !user.isAdmin()) {
            throw new ForbiddenException("Você só pode excluir as suas próprias avaliações");
        }
        reviewDAO.deleteById(reviewId);
    }

    /** Confere que a foto pertence mesmo à avaliação informada na URL. */
    public ReviewPhoto getPhoto(Long reviewId, Long photoId) {
        ReviewPhoto photo = photoDAO.findById(photoId);
        if (photo == null || !photo.getReviewId().equals(reviewId)) {
            throw new NotFoundException("Foto não encontrada");
        }
        return photo;
    }
}
