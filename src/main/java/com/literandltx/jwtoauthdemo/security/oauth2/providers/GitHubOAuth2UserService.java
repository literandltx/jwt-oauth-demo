package com.literandltx.jwtoauthdemo.security.oauth2.providers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class GitHubOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestClient restClient = RestClient.create();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {
        OAuth2User user = delegate.loadUser(request);
        if (!"github".equals(request.getClientRegistration().getRegistrationId())) {
            return user;
        }

        Map<String, Object> attributes = new HashMap<>(user.getAttributes());
        attributes.remove("email");

        fetchEmails(request.getAccessToken().getTokenValue()).stream()
                .filter(e -> e.primary() && e.verified())
                .findFirst()
                .ifPresent(e -> {
                    attributes.put("email", e.email());
                    attributes.put("email_verified", true);
                });

        return new DefaultOAuth2User(user.getAuthorities(), attributes, "id");
    }

    private List<GitHubEmail> fetchEmails(String accessToken) {
        try {
            List<GitHubEmail> emails = restClient.get()
                    .uri("https://api.github.com/user/emails")
                    .headers(headers -> headers.setBearerAuth(accessToken))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return emails != null ? emails : List.of();
        } catch (RestClientException e) {
            throw new OAuth2AuthenticationException(new OAuth2Error("github_email_failed"), e);
        }
    }

    private record GitHubEmail(String email, boolean primary, boolean verified) {}
}