package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dao.RestaurantDAO;
import com.projetoads.guia_gastronomico.dao.ReviewDAO;
import com.projetoads.guia_gastronomico.dao.ReviewPhotoDAO;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.ConflictException;
import com.projetoads.guia_gastronomico.exception.ForbiddenException;
import com.projetoads.guia_gastronomico.model.Review;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.security.AuthenticatedUser;

/** Regras de negócio das avaliações, com os DAOs mockados (sem banco). */
@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock ReviewDAO reviewDAO;
    @Mock ReviewPhotoDAO photoDAO;
    @Mock RestaurantDAO restaurantDAO;
    @InjectMocks ReviewService service;

    private final AuthenticatedUser owner = new AuthenticatedUser(1L, "o@x.com", Role.USER);
    private final AuthenticatedUser other = new AuthenticatedUser(2L, "u@x.com", Role.USER);
    private final AuthenticatedUser admin = new AuthenticatedUser(9L, "a@x.com", Role.ADMIN);

    private final Review review = new Review(10L, 5L, 1L, 4, "ok");

    @Test
    void nonOwnerCannotDeleteReview() {
        when(reviewDAO.findById(10L)).thenReturn(review);

        assertThatThrownBy(() -> service.delete(10L, other))
                .isInstanceOf(ForbiddenException.class);
        verify(reviewDAO, never()).deleteById(anyLong());
    }

    @Test
    void ownerCanDeleteReview() {
        when(reviewDAO.findById(10L)).thenReturn(review);

        service.delete(10L, owner);

        verify(reviewDAO).deleteById(10L);
    }

    @Test
    void adminCanDeleteAnyReview() {
        when(reviewDAO.findById(10L)).thenReturn(review);

        service.delete(10L, admin);

        verify(reviewDAO).deleteById(10L);
    }

    @Test
    void rejectsStarsOutOfRange() {
        when(restaurantDAO.existsById(5L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(5L, owner, 6, null, List.of()))
                .isInstanceOf(BadRequestException.class);
        verify(reviewDAO, never()).insert(any());
    }

    @Test
    void rejectsSecondReviewForSameRestaurant() {
        when(restaurantDAO.existsById(5L)).thenReturn(true);
        when(reviewDAO.existsByRestaurantAndUser(5L, 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, List.of()))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void rejectsFileThatIsNotAnImageDespiteContentType() {
        when(restaurantDAO.existsById(5L)).thenReturn(true);
        var fake = new MockMultipartFile("photos", "x.png", "image/png", "definitivamente nao e png".getBytes());

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, List.of(fake)))
                .isInstanceOf(BadRequestException.class);
        verify(reviewDAO, never()).insert(any());
    }

    @Test
    void rejectsMoreThanFivePhotos() {
        when(restaurantDAO.existsById(5L)).thenReturn(true);
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0, 0};
        List<MultipartFile> six = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            six.add(new MockMultipartFile("photos", "p" + i + ".png", "image/png", png));
        }

        assertThatThrownBy(() -> service.create(5L, owner, 3, null, six))
                .isInstanceOf(BadRequestException.class);
    }
}
