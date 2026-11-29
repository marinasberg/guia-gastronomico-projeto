package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import com.projetoads.guia_gastronomico.dao.RestaurantDAO;
import com.projetoads.guia_gastronomico.exception.BadRequestException;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.model.Restaurant;

/** Regras de negócio de restaurantes, com o DAO mockado (sem banco). */
@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0, 0};

    @Mock RestaurantDAO restaurantDAO;
    @InjectMocks RestaurantService service;

    private final Restaurant form = new Restaurant(null, "Cantina", null, "Rua 1", "Italiana");
    private final Restaurant summary = new Restaurant(1L, "Cantina", null, "Rua 1", "Italiana");

    private Restaurant existingWithPhoto() {
        Restaurant r = new Restaurant(1L, "Antigo", null, null, null);
        r.setPhoto(PNG);
        r.setPhotoContentType("image/png");
        return r;
    }

    // ---------- pesquisa ----------

    @Test
    void listWithoutTermUsesFindAll() {
        when(restaurantDAO.findAll()).thenReturn(List.of(summary));

        assertThat(service.list(null)).containsExactly(summary);
        assertThat(service.list("   ")).containsExactly(summary);
        verify(restaurantDAO, never()).findAll(anyString());
    }

    @Test
    void listWithTermUsesOverloadedFindAllWithTrimmedTerm() {
        when(restaurantDAO.findAll("cantina")).thenReturn(List.of(summary));

        assertThat(service.list("  cantina ")).containsExactly(summary);
        verify(restaurantDAO, never()).findAll();
    }

    // ---------- foto ----------

    @Test
    void createStoresValidPhoto() {
        when(restaurantDAO.insert(any())).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            r.setId(1L);
            return r;
        });
        when(restaurantDAO.findById(1L)).thenReturn(summary);
        var photo = new MockMultipartFile("photo", "c.png", "image/png", PNG);

        service.create(form, photo, 9L);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantDAO).insert(captor.capture());
        assertThat(captor.getValue().getPhoto()).isEqualTo(PNG);
        assertThat(captor.getValue().getPhotoContentType()).isEqualTo("image/png");
        assertThat(captor.getValue().getCreatedBy()).isEqualTo(9L);
    }

    @Test
    void createRejectsFakeImage() {
        var fake = new MockMultipartFile("photo", "c.png", "image/png", "nao e imagem".getBytes());

        assertThatThrownBy(() -> service.create(form, fake, 9L))
                .isInstanceOf(BadRequestException.class);
        verify(restaurantDAO, never()).insert(any());
    }

    @Test
    void updateWithoutFileKeepsCurrentPhoto() {
        when(restaurantDAO.findWithPhoto(1L)).thenReturn(existingWithPhoto());
        when(restaurantDAO.findById(1L)).thenReturn(summary);

        service.update(1L, form, null, false);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantDAO).update(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Cantina");
        assertThat(captor.getValue().getPhoto()).isEqualTo(PNG);
    }

    @Test
    void updateWithRemovePhotoClearsIt() {
        when(restaurantDAO.findWithPhoto(1L)).thenReturn(existingWithPhoto());
        when(restaurantDAO.findById(1L)).thenReturn(summary);

        service.update(1L, form, null, true);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurantDAO).update(captor.capture());
        assertThat(captor.getValue().getPhoto()).isNull();
        assertThat(captor.getValue().getPhotoContentType()).isNull();
    }

    @Test
    void getUnknownIdIsNotFound() {
        when(restaurantDAO.findById(42L)).thenReturn(null);

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(NotFoundException.class);
    }
}
