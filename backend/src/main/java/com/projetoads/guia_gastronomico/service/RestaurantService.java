package com.projetoads.guia_gastronomico.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.RestaurantRequest;
import com.projetoads.guia_gastronomico.dto.RestaurantResponse;
import com.projetoads.guia_gastronomico.exception.ApiException;
import com.projetoads.guia_gastronomico.model.Restaurant;
import com.projetoads.guia_gastronomico.repository.RestaurantRepository;

/** Regras de negócio de restaurantes. Só ADMIN chega nos métodos de escrita (ver SecurityConfig). */
@Service
public class RestaurantService {

    private final RestaurantRepository restaurants;

    public RestaurantService(RestaurantRepository restaurants) {
        this.restaurants = restaurants;
    }

    /**
     * Listagem com pesquisa opcional. Sem termo usa findAll(); com termo usa a
     * versão sobrecarregada findAll(String), que filtra pelo nome.
     */
    public List<RestaurantResponse> list(String search) {
        if (search == null || search.isBlank()) {
            return restaurants.findAll();
        }
        return restaurants.findAll(search.trim());
    }

    public RestaurantResponse get(Long id) {
        return restaurants.findSummaryById(id)
                .orElseThrow(() -> ApiException.notFound("Restaurante não encontrado"));
    }

    /** A nota nunca é informada aqui: ela é derivada das avaliações no SQL de listagem. */
    public RestaurantResponse create(RestaurantRequest req, MultipartFile photo, Long adminId) {
        Restaurant restaurant = new Restaurant(null, req.name().trim(), blankToNull(req.description()),
                blankToNull(req.address()), blankToNull(req.cuisine()), null, null, adminId, Instant.now());
        if (hasFile(photo)) {
            ImageValidator.validate(photo);
            restaurant = restaurant.withPhoto(ImageValidator.bytes(photo), photo.getContentType());
        }
        Restaurant saved = restaurants.save(restaurant);
        return get(saved.id());
    }

    /** Sem novo arquivo a foto atual é mantida; com removePhoto=true ela é apagada. */
    public RestaurantResponse update(Long id, RestaurantRequest req, MultipartFile photo, boolean removePhoto) {
        Restaurant existing = restaurants.findById(id)
                .orElseThrow(() -> ApiException.notFound("Restaurante não encontrado"));
        Restaurant updated = existing.withDetails(req.name().trim(), blankToNull(req.description()),
                blankToNull(req.address()), blankToNull(req.cuisine()));
        if (hasFile(photo)) {
            ImageValidator.validate(photo);
            updated = updated.withPhoto(ImageValidator.bytes(photo), photo.getContentType());
        } else if (removePhoto) {
            updated = updated.withPhoto(null, null);
        }
        restaurants.save(updated);
        return get(id);
    }

    /** Usado pelo endpoint que serve a imagem. */
    public Restaurant getWithPhoto(Long id) {
        Restaurant r = restaurants.findById(id)
                .orElseThrow(() -> ApiException.notFound("Restaurante não encontrado"));
        if (!r.hasPhoto()) {
            throw ApiException.notFound("Restaurante sem foto");
        }
        return r;
    }

    public void delete(Long id) {
        if (!restaurants.existsById(id)) {
            throw ApiException.notFound("Restaurante não encontrado");
        }
        restaurants.deleteById(id);
    }

    private static boolean hasFile(MultipartFile f) {
        return f != null && !f.isEmpty();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
