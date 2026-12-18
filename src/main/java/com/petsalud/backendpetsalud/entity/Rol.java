package com.petsalud.backendpetsalud.entity;

/**
 * Roles del sistema segun el caso: cliente, veterinario y administrador.
 * Spring Security los expone como ROLE_CLIENTE, ROLE_VETERINARIO y ROLE_ADMIN.
 */
public enum Rol {
    CLIENTE,
    VETERINARIO,
    ADMIN
}
