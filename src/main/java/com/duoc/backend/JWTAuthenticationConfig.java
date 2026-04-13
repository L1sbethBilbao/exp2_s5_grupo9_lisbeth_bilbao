package com.duoc.backend;

import com.duoc.backend.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Configuration
public class JWTAuthenticationConfig {

    private final SecretKey jwtSecretKey;
    private final JwtProperties jwtProperties;

    public JWTAuthenticationConfig(SecretKey jwtSecretKey, JwtProperties jwtProperties) {
        this.jwtSecretKey = jwtSecretKey;
        this.jwtProperties = jwtProperties;
    }

    public String getJWTToken(String username) {
        List<GrantedAuthority> grantedAuthorities = AuthorityUtils
                .commaSeparatedStringToAuthorityList("ROLE_USER");

        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", grantedAuthorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        long now = System.currentTimeMillis();
        String token = Jwts.builder()
                .claims()
                .add(claims)
                .subject(username)
                .issuedAt(new Date(now))
                .expiration(new Date(now + jwtProperties.getExpirationMs()))
                .and()
                .signWith(jwtSecretKey)
                .compact();

        return Constants.TOKEN_BEARER_PREFIX + token;
    }
}
