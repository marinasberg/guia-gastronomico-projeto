package com.projetoads.guia_gastronomico.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.projetoads.guia_gastronomico.dao.RestaurantDAO;
import com.projetoads.guia_gastronomico.exception.NotFoundException;
import com.projetoads.guia_gastronomico.model.Restaurant;

/** Regras de negócio de restaurantes. Só ADMIN chega nos métodos de escrita (ver SecurityConfig). */
@Service
public class RestaurantService {

    private final RestaurantDAO restaurantDAO;

    public RestaurantService(RestaurantDAO restaurantDAO) {
        this.restaurantDAO = restaurantDAO;
    }

    /**
     * Listagem com pesquisa opcional. Sem termo usa findAll(); com termo usa a
     * versão sobrecarregada findAll(String), que filtra pelo nome.
     */
    public List<Restaurant> list(String search) {
        if (search == null || search.isBlank()) {
            return restaurantDAO.findAll();
        }
        return restaurantDAO.findAll(search.trim());
    }

    public Restaurant get(Long id) {
        Restaurant r = restaurantDAO.findById(id);
        if (r == null) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        return r;
    }

    /** A nota nunca é informada aqui: ela é derivada das avaliações no SQL de listagem. */
    public Restaurant create(Restaurant form, MultipartFile photo, Long adminId) {
        Restaurant restaurant = new Restaurant(null, form.getName().trim(), blankToNull(form.getDescription()),
                blankToNull(form.getAddress()), blankToNull(form.getCuisine()));
        restaurant.setCreatedBy(adminId);
        if (hasFile(photo)) {
            ImageValidator.validate(photo);
            restaurant.setPhoto(ImageValidator.bytes(photo));
            restaurant.setPhotoContentType(photo.getContentType());
        }
        restaurantDAO.insert(restaurant);
        return get(restaurant.getId());
    }

    /** Sem novo arquivo a foto atual é mantida; com removePhoto=true ela é apagada. */
    public Restaurant update(Long id, Restaurant form, MultipartFile photo, boolean removePhoto) {
        Restaurant existing = restaurantDAO.findWithPhoto(id);
        if (existing == null) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        existing.setName(form.getName().trim());
        existing.setDescription(blankToNull(form.getDescription()));
        existing.setAddress(blankToNull(form.getAddress()));
        existing.setCuisine(blankToNull(form.getCuisine()));
        if (hasFile(photo)) {
            ImageValidator.validate(photo);
            existing.setPhoto(ImageValidator.bytes(photo));
            existing.setPhotoContentType(photo.getContentType());
        } else if (removePhoto) {
            existing.setPhoto(null);
            existing.setPhotoContentType(null);
        }
        restaurantDAO.update(existing);
        return get(id);
    }

    /** Usado pelo endpoint que serve a imagem. */
    public Restaurant getWithPhoto(Long id) {
        Restaurant r = restaurantDAO.findWithPhoto(id);
        if (r == null) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        if (!r.hasPhoto()) {
            throw new NotFoundException("Restaurante sem foto");
        }
        return r;
    }

    public void delete(Long id) {
        if (!restaurantDAO.existsById(id)) {
            throw new NotFoundException("Restaurante não encontrado");
        }
        restaurantDAO.deleteById(id);
    }

    private static boolean hasFile(MultipartFile f) {
        return f != null && !f.isEmpty();
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
