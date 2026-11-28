package com.projetoads.guia_gastronomico.controller;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.ReviewResponse;
import com.projetoads.guia_gastronomico.model.ReviewPhoto;
import com.projetoads.guia_gastronomico.security.CurrentUser;
import com.projetoads.guia_gastronomico.service.ReviewService;

/** Avaliações e suas fotos. Todas as rotas exigem usuário autenticado. */
@RestController
@RequestMapping("/api")
public class ReviewController {

    private final ReviewService reviews;

    public ReviewController(ReviewService reviews) {
        this.reviews = reviews;
    }

    @GetMapping("/restaurants/{restaurantId}/reviews")
    public List<ReviewResponse> list(@PathVariable Long restaurantId) {
        return reviews.listByRestaurant(restaurantId);
    }

    /** multipart/form-data: stars (1–5), comment, photos (opcional, até 5 imagens). */
    @PostMapping(value = "/restaurants/{restaurantId}/reviews", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ReviewResponse> create(@PathVariable Long restaurantId,
                                                 @RequestParam int stars,
                                                 @RequestParam(required = false) String comment,
                                                 @RequestParam(required = false) List<MultipartFile> photos) {
        ReviewResponse created = reviews.create(restaurantId, CurrentUser.get(), stars, comment, photos);
        return ResponseEntity.created(URI.create("/api/reviews/" + created.id())).body(created);
    }

    /** Dono da avaliação ou ADMIN (regra aplicada no ReviewService). */
    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> delete(@PathVariable Long reviewId) {
        reviews.delete(reviewId, CurrentUser.get());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reviews/{reviewId}/photos/{photoId}")
    public ResponseEntity<byte[]> photo(@PathVariable Long reviewId, @PathVariable Long photoId) {
        ReviewPhoto photo = reviews.getPhoto(reviewId, photoId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(photo.contentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)))
                .body(photo.data());
    }
}
