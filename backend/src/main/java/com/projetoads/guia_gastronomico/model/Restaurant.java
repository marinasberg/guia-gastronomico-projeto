package com.projetoads.guia_gastronomico.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Restaurante (tabela restaurants).
 *
 * Os campos photoUrl, averageStars e reviewCount não existem na tabela: são
 * preenchidos pelo RestaurantDAO na listagem (a média e a contagem vêm de um
 * AVG/COUNT no SQL). Os bytes da foto nunca vão no JSON (@JsonIgnore); a tela
 * recebe só a URL e busca a imagem em outra requisição.
 */
public class Restaurant {

    private Long id;

    @NotBlank
    @Size(max = 150)
    private String name;

    @Size(max = 2000)
    private String description;

    @Size(max = 255)
    private String address;

    @Size(max = 60)
    private String cuisine;

    @JsonIgnore
    private byte[] photo;

    private String photoContentType;
    private Long createdBy;
    private Instant createdAt;

    // Calculados na listagem (não são colunas da tabela)
    private String photoUrl;
    private double averageStars;
    private long reviewCount;

    public Restaurant() {
    }

    public Restaurant(Long id, String name, String description, String address, String cuisine) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.address = address;
        this.cuisine = cuisine;
        this.createdAt = Instant.now();
    }

    public boolean hasPhoto() {
        return photo != null && photo.length > 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public byte[] getPhoto() {
        return photo;
    }

    public void setPhoto(byte[] photo) {
        this.photo = photo;
    }

    public String getPhotoContentType() {
        return photoContentType;
    }

    public void setPhotoContentType(String photoContentType) {
        this.photoContentType = photoContentType;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public double getAverageStars() {
        return averageStars;
    }

    public void setAverageStars(double averageStars) {
        this.averageStars = averageStars;
    }

    public long getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(long reviewCount) {
        this.reviewCount = reviewCount;
    }
}
