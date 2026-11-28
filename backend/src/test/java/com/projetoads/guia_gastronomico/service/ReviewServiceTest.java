package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Review;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.repository.RestaurantRepository;
import com.projetoads.guia_gastronomico.repository.ReviewPhotoRepository;
import com.projetoads.guia_gastronomico.repository.ReviewRepository;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de negócio das avaliações, com os repositórios mockados (sem banco). */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock ReviewRepository reviews;
    @Mock ReviewPhotoRepository photos;
    @Mock RestaurantRepository restaurants;
    @InjectMocks ReviewService service;

    private final AuthenticatedUser owner = new AuthenticatedUser(1L, "o@x.com", Role.USER);
    private final AuthenticatedUser other = new AuthenticatedUser(2L, "u@x.com", Role.USER);
    private final AuthenticatedUser admin = new AuthenticatedUser(9L, "a@x.com", Role.ADMIN);
    private final Review review = new Review(10L, 5L, 1L, 4, "ok", Instant.now());

    @Test
    void nonOwnerCannotDeleteReview() {
        when(reviews.findById(10L)).thenReturn(Optional.of(review));

        assertThatThrownBy(() -> service.delete(10L, other))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.FORBIDDEN));
        verify(reviews, never()).deleteById(anyLong());
    }

    @Test
    void ownerCanDeleteReview() {
        when(reviews.findById(10L)).thenReturn(Optional.of(review));

        service.delete(10L, owner);

        verify(reviews).deleteById(10L);
    }

    @Test
    void adminCanDeleteAnyReview() {
        when(reviews.findById(10L)).thenReturn(Optional.of(review));

        service.delete(10L, admin);

        verify(reviews).deleteById(10L);
    }

    @Test
    void rejectsStarsOutOfRange() {
        when(restaurants.existsById(5L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(5L, owner, 6, null, List.of()))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(reviews, never()).insert(any());
    }

    @Test
    void rejectsSecondReviewForSameRestaurant() {
        when(restaurants.existsById(5L)).thenReturn(true);
        when(reviews.existsByRestaurantAndUser(5L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, List.of()))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void rejectsFileThatIsNotAnImageDespiteContentType() {
        when(restaurants.existsById(5L)).thenReturn(true);
        var fake = new MockMultipartFile("photos", "x.png", "image/png", "definitivamente nao e png".getBytes());

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, List.of(fake)))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(reviews, never()).insert(any());
    }

    @Test
    void rejectsMoreThanFivePhotos() {
        when(restaurants.existsById(5L)).thenReturn(true);
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0, 0};
        List<MockMultipartFile> six = java.util.stream.IntStream.range(0, 6)
                .mapToObj(i -> new MockMultipartFile("photos", "p" + i + ".png", "image/png", png)).toList();

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, List.copyOf(six)))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }
}
