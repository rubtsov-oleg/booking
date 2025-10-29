package ru.skillFactory.booking.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.*;

public class JwtAuthoritiesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    private static final String ROLE_PREFIX = "ROLE_";
    private final JwtGrantedAuthoritiesConverter delegate = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> result = new LinkedHashSet<>(delegate.convert(jwt));

        normalizeRole(jwt.getClaimAsString("role"))
                .ifPresent(r -> result.add(new SimpleGrantedAuthority(r)));

        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles != null) {
            roles.stream()
                    .map(this::normalizeRole)
                    .flatMap(Optional::stream)
                    .map(SimpleGrantedAuthority::new)
                    .forEach(result::add);
        }

        List<String> auths = jwt.getClaimAsStringList("authorities");
        if (auths != null) {
            auths.stream()
                    .filter(a -> a != null && !a.isBlank())
                    .map(SimpleGrantedAuthority::new)
                    .forEach(result::add);
        }

        return new ArrayList<>(result);
    }

    private Optional<String> normalizeRole(String raw) {
        if (raw == null) return Optional.empty();
        String r = raw.trim();
        if (r.isEmpty()) return Optional.empty();
        r = r.toUpperCase(Locale.ROOT);
        if (!r.startsWith(ROLE_PREFIX)) r = ROLE_PREFIX + r;
        return Optional.of(r);
    }
}
