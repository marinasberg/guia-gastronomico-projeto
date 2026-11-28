package com.projetoads.guia_gastronomico.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Fallback da SPA (React). O build do frontend é copiado para static/ e o
 * index.html passa a ser a única página: as rotas abaixo existem só no
 * navegador (React Router), então o servidor devolve o index.html e o React
 * decide o que renderizar. Tudo que é dado continua vindo de /api/**.
 */
@Controller
public class SpaController {

    @GetMapping({"/", "/login", "/register", "/admin", "/profile", "/restaurants/{id}"})
    public String index() {
        return "forward:/index.html";
    }
}
