package com.literandltx.jwtoauthdemo.security.oauth2;

import com.literandltx.jwtoauthdemo.config.env.JwtConfig;
import com.literandltx.jwtoauthdemo.config.env.WebPropertiesConfig;
import com.literandltx.jwtoauthdemo.dto.AuthTokenDto;
import com.literandltx.jwtoauthdemo.dto.login.LoginResponseDto;
import com.literandltx.jwtoauthdemo.security.util.SecurityConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2AuthenticationService oAuth2AuthenticationService;
    private final WebPropertiesConfig webPropertiesConfig;
    private final JwtConfig jwtConfig;
    private final JsonMapper jsonMapper;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            log.warn("Unexpected authentication type in OAuth2 success handler: {}",
                    authentication.getClass().getSimpleName());
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        OAuth2User oAuth2User = oauthToken.getPrincipal();
        String provider = oauthToken.getAuthorizedClientRegistrationId();
        String providerUserId = oAuth2User.getName();
        String email = oAuth2User.getAttribute("email");

        log.debug("OAuth2 login principal details: provider={}, providerUserId={}",
                provider, providerUserId);

        AuthTokenDto tokens = oAuth2AuthenticationService.login(provider, providerUserId, email);

        ResponseCookie refreshCookie = refreshCookie(
                tokens.refreshToken(),
                Duration.ofMillis(jwtConfig.refresh().expiration())
        );

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

        LoginResponseDto body = new LoginResponseDto(tokens.accessToken());
        jsonMapper.writeValue(response.getWriter(), body);
    }

    private ResponseCookie refreshCookie(String value, Duration maxAge) {
        return ResponseCookie.from(SecurityConstants.REFRESH_TOKEN_COOKIE_NAME, value)
                .httpOnly(true)
                .secure(webPropertiesConfig.cookie().secure())
                .sameSite(webPropertiesConfig.cookie().sameSite())
                .path("/api/auth")
                .maxAge(maxAge)
                .build();
    }

}
