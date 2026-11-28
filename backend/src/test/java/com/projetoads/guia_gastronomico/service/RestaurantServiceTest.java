package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;

import com.projetoads.guia_gastronomico.dto.RestaurantRequest;
import com.projetoads.guia_gastronomico.dto.RestaurantResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Restaurant;
import com.projetoads.guia_gastronomico.repository.RestaurantRepository;

/** Regras de negócio de restaurantes, com o repositório mockado (sem banco). */
@ExtendWith(MockitoExtension.class)
class RestaurantServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0, 0};

    @Mock RestaurantRepository restaurants;
    @InjectMocks RestaurantService service;

    private final RestaurantRequest req = new RestaurantRequest("Cantina", null, "Rua 1", "Italiana");
    private final Restaurant existing = new Restaurant(1L, "Antigo", null, null, null, PNG, "image/png", 9L, Instant.now());
    private final RestaurantResponse summary = new RestaurantResponse(1L, "Cantina", null, "Rua 1", "Italiana",
            "/api/restaurants/1/photo", Instant.now(), 0, 0);

    // ---------- pesquisa ----------

    @Test
    void listWithoutTermUsesFindAll() {
        when(restaurants.findAll()).thenReturn(List.of(summary));

        assertThat(service.list(null)).containsExactly(summary);
        assertThat(service.list("   ")).containsExactly(summary);
        verify(restaurants, never()).findAll(anyString());
    }

    @Test
    void listWithTermUsesOverloadedFindAllWithTrimmedTerm() {
        when(restaurants.findAll("cantina")).thenReturn(List.of(summary));

        assertThat(service.list("  cantina ")).containsExactly(summary);
        verify(restaurants, never()).findAll();
    }

    // ---------- foto ----------

    @Test
    void createStoresValidPhoto() {
        when(restaurants.save(any())).thenAnswer(inv -> {
            Restaurant r = inv.getArgument(0);
            return new Restaurant(1L, r.name(), r.description(), r.address(), r.cuisine(), r.photo(),
                    r.photoContentType(), r.createdBy(), r.createdAt());
        });
        when(restaurants.findSummaryById(1L)).thenReturn(Optional.of(summary));
        var photo = new MockMultipartFile("photo", "c.png", "image/png", PNG);

        service.create(req, photo, 9L);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurants).save(captor.capture());
        assertThat(captor.getValue().photo()).isEqualTo(PNG);
        assertThat(captor.getValue().photoContentType()).isEqualTo("image/png");
    }

    @Test
    void createRejectsFakeImage() {
        var fake = new MockMultipartFile("photo", "c.png", "image/png", "nao e imagem".getBytes());

        assertThatThrownBy(() -> service.create(req, fake, 9L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(restaurants, never()).save(any());
    }

    @Test
    void updateWithoutFileKeepsCurrentPhoto() {
        when(restaurants.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurants.findSummaryById(1L)).thenReturn(Optional.of(summary));

        service.update(1L, req, null, false);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurants).save(captor.capture());
        assertThat(captor.getValue().name()).isEqualTo("Cantina");
        assertThat(captor.getValue().photo()).isEqualTo(PNG);
    }

    @Test
    void updateWithRemovePhotoClearsIt() {
        when(restaurants.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurants.findSummaryById(1L)).thenReturn(Optional.of(summary));

        service.update(1L, req, null, true);

        ArgumentCaptor<Restaurant> captor = ArgumentCaptor.forClass(Restaurant.class);
        verify(restaurants).save(captor.capture());
        assertThat(captor.getValue().photo()).isNull();
        assertThat(captor.getValue().photoContentType()).isNull();
    }

    @Test
    void getUnknownIdIsNotFound() {
        when(restaurants.findSummaryById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.NOT_FOUND));
    }
}
