package com.projetoads.guia_gastronomico.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.projetoads.guia_gastronomico.dto.ChangePasswordRequest;
import com.projetoads.guia_gastronomico.dto.UpdateNameRequest;
import com.projetoads.guia_gastronomico.dto.UserResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Role;
import com.projetoads.guia_gastronomico.model.User;
import com.projetoads.guia_gastronomico.repository.UserRepository;

/** Regras do perfil (nome, senha, foto), com repositório e encoder mockados. */
@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0, 0, 0, 0, 0, 0, 0, 0, 0};

    @Mock UserRepository users;
    @Mock PasswordEncoder encoder;
    @InjectMocks ProfileService service;

    private final User ana = new User(2L, "Ana", "ana@x.com", "hash", Role.USER, null, null, Instant.now());

    @Test
    void changePasswordRejectsWrongCurrentPassword() {
        when(users.findById(2L)).thenReturn(Optional.of(ana));
        when(encoder.matches("errada", "hash")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(2L, new ChangePasswordRequest("errada", "nova123")))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(users, never()).updatePassword(anyLong(), anyString());
    }

    @Test
    void changePasswordStoresNewHashWhenCurrentMatches() {
        when(users.findById(2L)).thenReturn(Optional.of(ana));
        when(encoder.matches("atual", "hash")).thenReturn(true);
        when(encoder.encode("nova123")).thenReturn("novo-hash");

        service.changePassword(2L, new ChangePasswordRequest("atual", "nova123"));

        verify(users).updatePassword(2L, "novo-hash");
    }

    @Test
    void updateNameTrimsAndReturnsUpdatedUser() {
        User renamed = new User(2L, "Ana Souza", "ana@x.com", "hash", Role.USER, null, null, Instant.now());
        when(users.findById(2L)).thenReturn(Optional.of(ana), Optional.of(renamed));

        UserResponse res = service.updateName(2L, new UpdateNameRequest("  Ana Souza  "));

        verify(users).updateName(2L, "Ana Souza");
        assertThat(res.name()).isEqualTo("Ana Souza");
        assertThat(res.photoUrl()).isNull();
    }

    @Test
    void updatePhotoRejectsFakeImage() {
        when(users.findById(2L)).thenReturn(Optional.of(ana));
        var fake = new MockMultipartFile("photo", "a.png", "image/png", "nao e imagem".getBytes());

        assertThatThrownBy(() -> service.updatePhoto(2L, fake))
                .isInstanceOfSatisfying(ApiException.class, e -> assertThat(e.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
        verify(users, never()).updatePhoto(anyLong(), any(), any());
    }

    @Test
    void updatePhotoStoresBytesAndExposesUrl() {
        User withPhoto = new User(2L, "Ana", "ana@x.com", "hash", Role.USER, PNG, "image/png", Instant.now());
        when(users.findById(2L)).thenReturn(Optional.of(ana), Optional.of(withPhoto));

        UserResponse res = service.updatePhoto(2L, new MockMultipartFile("photo", "a.png", "image/png", PNG));

        verify(users).updatePhoto(eq(2L), eq(PNG), eq("image/png"));
        assertThat(res.photoUrl()).isEqualTo("/api/users/2/photo");
    }
}
