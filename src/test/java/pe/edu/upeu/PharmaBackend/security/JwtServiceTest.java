package pe.edu.upeu.PharmaBackend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRETO_TEST =
            "ILPEwcQMZU9TnjpXzv/hRWNoC9n1Imz+nPTBwMZH7TBX9n7f7XagfIgD7LhCEFZNclj1zxfx9FbVvbpfH45HOA==";

    @Test
    void generaYValidaTokenConAuthorities() {
        JwtService jwtService = new JwtService(SECRETO_TEST, 60);
        User user = new User(
                "admin",
                "hash",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("CATALOGO_ESCRIBIR"))
        );

        String token = jwtService.generarToken(user);
        Claims claims = jwtService.leerClaims(token);

        assertThat(jwtService.extraerUsername(token)).isEqualTo("admin");
        assertThat(claims.get("authorities", List.class))
                .containsExactlyInAnyOrder("ROLE_ADMIN", "CATALOGO_ESCRIBIR");
        assertThat(jwtService.getExpiracionSegundos()).isEqualTo(3600L);
    }

    @Test
    void rechazaTokenAlterado() {
        JwtService jwtService = new JwtService(SECRETO_TEST, 60);

        assertThatThrownBy(() -> jwtService.leerClaims("token.invalido.firmado"))
                .isInstanceOf(JwtException.class);
    }
}
