package com.astroguide.backend.security;

import com.astroguide.backend.user.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for {@link JwtService}.
 *
 * Tests operate purely in-memory using the same Nimbus encoder/decoder
 * construction as {@link JwtConfig} — no Spring context is loaded.
 */
class JwtServiceTest {

    // 32 zero-bytes encoded as Base64 — matches the test application-test.properties secret.
    private static final String TEST_SECRET_B64 = "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=";

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        byte[] keyBytes = Base64.getDecoder().decode(TEST_SECRET_B64);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");

        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("astroguide"));

        jwtService = new JwtService(encoder, decoder);
    }

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private User buildUser(Long id, String email, String name) {
        // Reflectively set the id because User uses IDENTITY generation and the
        // no-args constructor is protected (Lombok AccessLevel.PROTECTED).
        User user = new User("google-sub-" + id, email, name, null);
        try {
            var field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return user;
    }

    // -------------------------------------------------------------------------
    // generateToken
    // -------------------------------------------------------------------------

    @Test
    void generateToken_returnsNonBlankToken() {
        User user = buildUser(1L, "alice@example.com", "Alice");

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
    }

    @Test
    void generateToken_subjectIsUserId() {
        User user = buildUser(42L, "bob@example.com", "Bob");

        String token = jwtService.generateToken(user);
        Jwt decoded = jwtService.validateToken(token);

        assertThat(decoded.getSubject()).isEqualTo("42");
    }

    @Test
    void generateToken_issuerIsAstroguide() {
        User user = buildUser(1L, "carol@example.com", "Carol");

        String token = jwtService.generateToken(user);
        Jwt decoded = jwtService.validateToken(token);

        assertThat(decoded.getClaimAsString("iss")).isEqualTo("astroguide");
    }

    @Test
    void generateToken_containsEmailAndNameClaims() {
        User user = buildUser(7L, "dave@example.com", "Dave");

        String token = jwtService.generateToken(user);
        Jwt decoded = jwtService.validateToken(token);

        assertThat(decoded.getClaimAsString("email")).isEqualTo("dave@example.com");
        assertThat(decoded.getClaimAsString("name")).isEqualTo("Dave");
    }

    @Test
    void generateToken_expiresInApproximately15Minutes() {
        User user = buildUser(1L, "eve@example.com", "Eve");

        String token = jwtService.generateToken(user);
        Jwt decoded = jwtService.validateToken(token);

        long secondsUntilExpiry = decoded.getExpiresAt().getEpochSecond()
                - decoded.getIssuedAt().getEpochSecond();

        // Allow ±5 seconds of tolerance for test execution time.
        assertThat(secondsUntilExpiry).isBetween(895L, 905L);
    }

    @Test
    void generateToken_algorithmIsHS256() {
        User user = buildUser(1L, "frank@example.com", "Frank");

        String token = jwtService.generateToken(user);
        Jwt decoded = jwtService.validateToken(token);

        assertThat(decoded.getHeaders().get("alg")).isEqualTo("HS256");
    }

    // -------------------------------------------------------------------------
    // validateToken — rejection cases
    // -------------------------------------------------------------------------

    @Test
    void validateToken_rejectsTokenWithWrongIssuer() {
        // Build a token signed with the same key but a different issuer.
        byte[] keyBytes = Base64.getDecoder().decode(TEST_SECRET_B64);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("evil-issuer")
                .subject("1")
                .issuedAt(java.time.Instant.now())
                .expiresAt(java.time.Instant.now().plusSeconds(900))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String badToken = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        assertThatThrownBy(() -> jwtService.validateToken(badToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void validateToken_rejectsExpiredToken() {
        byte[] keyBytes = Base64.getDecoder().decode(TEST_SECRET_B64);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HmacSHA256");
        JwtEncoder encoder = new NimbusJwtEncoder(new ImmutableSecret<>(secretKey));

        java.time.Instant past = java.time.Instant.now().minusSeconds(3600);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("astroguide")
                .subject("1")
                .issuedAt(past)
                .expiresAt(past.plusSeconds(900)) // already expired
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String expiredToken = encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        assertThatThrownBy(() -> jwtService.validateToken(expiredToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void validateToken_rejectsTamperedToken() {
        User user = buildUser(1L, "grace@example.com", "Grace");
        String validToken = jwtService.generateToken(user);

        // Flip a character in the signature segment.
        String[] parts = validToken.split("\\.");
        char original = parts[2].charAt(0);
        char replacement = (original == 'A') ? 'B' : 'A';
        String tamperedToken = parts[0] + "." + parts[1] + "."
                + replacement + parts[2].substring(1);

        assertThatThrownBy(() -> jwtService.validateToken(tamperedToken))
                .isInstanceOf(JwtException.class);
    }

    // -------------------------------------------------------------------------
    // JwtConfig — secret key validation
    // -------------------------------------------------------------------------

    @Test
    void jwtConfig_rejectsSecretShorterThan32Bytes() {
        // 31 bytes (248 bits) — below the minimum.
        byte[] shortKey = new byte[31];
        String shortB64 = Base64.getEncoder().encodeToString(shortKey);

        assertThatThrownBy(() -> {
            JwtConfig config = new JwtConfig();
            config.jwtSecretKey(shortB64);
        }).isInstanceOf(IllegalArgumentException.class)
          .hasMessageContaining("32");
    }

    @Test
    void jwtConfig_acceptsSecretOfExactly32Bytes() {
        byte[] key32 = new byte[32];
        String b64 = Base64.getEncoder().encodeToString(key32);

        JwtConfig config = new JwtConfig();
        SecretKey secretKey = config.jwtSecretKey(b64);

        assertThat(secretKey).isNotNull();
        assertThat(secretKey.getAlgorithm()).isEqualTo("HmacSHA256");
    }
}
