package com.projetoads.guia_gastronomico.controller;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dto.RestaurantRequest;
import com.projetoads.guia_gastronomico.dto.RestaurantResponse;
import com.projetoads.guia_gastronomico.model.Restaurant;
import com.projetoads.guia_gastronomico.security.CurrentUser;
import com.projetoads.guia_gastronomico.service.RestaurantService;

import jakarta.validation.Valid;

/** CRUD de restaurantes. Quem pode chamar cada rota está definido no SecurityConfig. */
@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurants;

    public RestaurantController(RestaurantService restaurants) {
        this.restaurants = restaurants;
    }

    /**
     * Lista todos ou pesquisa pelo nome.
     * GET /api/restaurants           → todos
     * GET /api/restaurants?q=cantina → só os que contêm "cantina" no nome
     */
    @GetMapping
    public List<RestaurantResponse> list(@RequestParam(required = false) String q) {
        return restaurants.list(q);
    }

    @GetMapping("/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        return restaurants.get(id);
    }

    /** Devolve os bytes da foto com o Content-Type correto, para o <img> da tela. */
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        Restaurant r = restaurants.getWithPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(r.photoContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(r.photo());
    }

    /** multipart/form-data: name, description, address, cuisine, photo (opcional). Só ADMIN. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<RestaurantResponse> create(@Valid @ModelAttribute RestaurantRequest req,
                                                     @RequestParam(required = false) MultipartFile photo) {
        RestaurantResponse created = restaurants.create(req, photo, CurrentUser.get().id());
        return ResponseEntity.created(URI.create("/api/restaurants/" + created.id())).body(created);
    }

    /** Mesmos campos do create; removePhoto=true apaga a foto atual. Só ADMIN. */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RestaurantResponse update(@PathVariable Long id,
                                     @Valid @ModelAttribute RestaurantRequest req,
                                     @RequestParam(required = false) MultipartFile photo,
                                     @RequestParam(defaultValue = "false") boolean removePhoto) {
        return restaurants.update(id, req, photo, removePhoto);
    }

    /** Só ADMIN. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        restaurants.delete(id);
        return ResponseEntity.noContent().build();
    }
}
