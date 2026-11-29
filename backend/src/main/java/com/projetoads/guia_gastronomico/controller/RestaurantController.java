package com.projetoads.guia_gastronomico.controller;

import java.net.URI;
import java.time.Duration;
import java.util.List;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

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
     * Do formulário multipart só entram no Restaurant os campos de texto. O arquivo
     * "photo" chega separado como MultipartFile (não pode ser convertido em byte[]
     * pelo binder), e id/createdBy nunca vêm do cliente.
     */
    @InitBinder
    void allowOnlyFormFields(WebDataBinder binder) {
        binder.setAllowedFields("name", "description", "address", "cuisine");
    }

    /**
     * Lista todos ou pesquisa pelo nome.
     * GET /api/restaurants           → todos
     * GET /api/restaurants?q=cantina → só os que contêm "cantina" no nome
     */
    @GetMapping
    public List<Restaurant> list(@RequestParam(required = false) String q) {
        return restaurants.list(q);
    }

    @GetMapping("/{id}")
    public Restaurant get(@PathVariable Long id) {
        return restaurants.get(id);
    }

    /** Devolve os bytes da foto com o Content-Type correto, para o <img> da tela. */
    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        Restaurant r = restaurants.getWithPhoto(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(r.getPhotoContentType()))
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(r.getPhoto());
    }

    /** multipart/form-data: name, description, address, cuisine, photo (opcional). Só ADMIN. */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Restaurant> create(@Valid @ModelAttribute Restaurant form,
                                             @RequestParam(required = false) MultipartFile photo) {
        Restaurant created = restaurants.create(form, photo, CurrentUser.get().id());
        return ResponseEntity.created(URI.create("/api/restaurants/" + created.getId())).body(created);
    }

    /** Mesmos campos do create; removePhoto=true apaga a foto atual. Só ADMIN. */
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Restaurant update(@PathVariable Long id,
                             @Valid @ModelAttribute Restaurant form,
                             @RequestParam(required = false) MultipartFile photo,
                             @RequestParam(defaultValue = "false") boolean removePhoto) {
        return restaurants.update(id, form, photo, removePhoto);
    }

    /** Só ADMIN. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        restaurants.delete(id);
        return ResponseEntity.noContent().build();
    }
}
