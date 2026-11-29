package com.projetoads.guia_gastronomico.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Foto anexada a uma avaliação (tabela review_photos).
 *
 * Na listagem o campo data vem null (não carregamos os bytes à toa); ele só é
 * preenchido quando a imagem vai ser exibida. No JSON vai a URL, nunca os bytes.
 */
public class ReviewPhoto {

    private Long id;
    private Long reviewId;
    private String contentType;
    private int sizeBytes;

    @JsonIgnore
    private byte[] data;

    public ReviewPhoto() {
    }

    public ReviewPhoto(Long id, Long reviewId, String contentType, int sizeBytes, byte[] data) {
        this.id = id;
        this.reviewId = reviewId;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.data = data;
    }

    /** Endereço em que o frontend busca a imagem. */
    public String getUrl() {
        return "/api/reviews/" + reviewId + "/photos/" + id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public int getSizeBytes() {
        return sizeBytes;
    }

    public void setSizeBytes(int sizeBytes) {
        this.sizeBytes = sizeBytes;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
