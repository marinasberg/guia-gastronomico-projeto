package com.projetoads.guia_gastronomico.model;

/**
 * Perfis de acesso do sistema. Gravado como texto na coluna users.role.
 *  - USER   : avalia restaurantes e gerencia o próprio perfil.
 *  - ADMIN  : tudo de USER + gerencia restaurantes + promove usuários a ADMIN.
 *  - MASTER : tudo de ADMIN + vê os admins e pode remover o perfil ADMIN de qualquer um.
 *             Existe um só, criado a partir de ADMIN_EMAIL/ADMIN_PASSWORD no .env.
 */
public enum Role {
    USER, ADMIN, MASTER
}
