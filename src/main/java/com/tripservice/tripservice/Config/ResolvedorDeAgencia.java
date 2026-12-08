package com.tripservice.tripservice.Config;

import org.hibernate.cfg.MultiTenancySettings;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Le dice a Hibernate de qué agencia es el pedido, para el filtro de {@code @TenantId} (D1).
 * La agencia sale del token del usuario autenticado. Sin usuario autenticado (login,
 * renovación, alta de agencia) no se filtra: esos casos no leen datos de agencias, y la
 * seguridad no deja pasar ningún otro pedido sin token.
 */
@Component
public class ResolvedorDeAgencia implements CurrentTenantIdentifierResolver<Short>, HibernatePropertiesCustomizer {

    /** Valor que usa Hibernate cuando no hay usuario autenticado: sin filtro. */
    static final Short SIN_AGENCIA = 0;

    @Override
    public Short resolveCurrentTenantIdentifier() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion != null && autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario) {
            return usuario.idSistema();
        }
        return SIN_AGENCIA;
    }

    @Override
    public boolean isRoot(Short agencia) {
        return SIN_AGENCIA.equals(agencia);
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return false;
    }

    @Override
    public void customize(Map<String, Object> propiedades) {
        propiedades.put(MultiTenancySettings.MULTI_TENANT_IDENTIFIER_RESOLVER, this);
    }
}
