package com.projetoads.guia_gastronomico.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Avaliação de um usuário para um restaurante (tabela reviews).
 *
 * authorName, authorPhotoUrl e photos não são colunas: o ReviewDAO preenche o
 * autor com um JOIN em users, e o ReviewService preenche a lista de fotos.
 */
public class Review {

    private Long id;
    private Long restaurantId;
    private Long userId;
    private int stars;
    private String comment;
    private Instant createdAt;

    // Preenchidos na listagem (não são colunas da tabela)
    private String authorName;
    private String authorPhotoUrl;
    private List<ReviewPhoto> photos = new ArrayList<>();

    public Review() {
    }

    public Review(Long id, Long restaurantId, Long userId, int stars, String comment) {
        this.id = id;
        this.restaurantId = restaurantId;
        this.userId = userId;
        this.stars = stars;
        this.comment = comment;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getRestaurantId() {
        return restaurantId;
    }

    public void setRestaurantId(Long restaurantId) {
        this.restaurantId = restaurantId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getStars() {
        return stars;
    }

    public void setStars(int stars) {
        this.stars = stars;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorPhotoUrl() {
        return authorPhotoUrl;
    }

    public void setAuthorPhotoUrl(String authorPhotoUrl) {
        this.authorPhotoUrl = authorPhotoUrl;
    }

    public List<ReviewPhoto> getPhotos() {
        return photos;
    }

    public void setPhotos(List<ReviewPhoto> photos) {
        this.photos = photos;
    }
}
