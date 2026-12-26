
## Google OAuth2 Authentication Flow

#### Endpoints
- **Default Login Page (Multi-provider links):** `GET /login`
- **Start Login — Google:** `GET /oauth2/authorization/google`
- **OAuth2 Callback — Google (Redirect URI):** `GET /api/auth/login/oauth2/code/google`

[//]: # (- **Start Login — GitHub:** `GET /oauth2/authorization/github`)
[//]: # (- **OAuth2 Callback — GitHub &#40;Redirect URI&#41;:** `GET /api/auth/login/oauth2/code/github`)

#### Flow
1. The client redirects the user to `http://localhost:8080/oauth2/authorization/google`.
2. Spring Security redirects the user to Google's sign-in page with `redirect_uri=http://localhost:8080/api/auth/login/oauth2/code/google`.
3. After successful login, Google redirects back to `/api/auth/login/oauth2/code/google` with an authorization `code` and `state`.
4. `OAuth2LoginAuthenticationFilter` intercepts the callback (configured via `redirectionEndpoint().baseUri("/api/auth/login/oauth2/code/*")`), exchanges the code for user info, and builds the `OAuth2AuthenticationToken`.
5. `OAuth2AuthenticationSuccessHandler` handles the authenticated user (currently returns JSON with `provider`, `providerUserId`, and `email`).

#### Notes
- Register `http://localhost:8080/api/auth/login/oauth2/code/google` as the **Authorized redirect URI** in Google Cloud Console (not `/oauth2/authorization/google`).
- Never navigate directly to `/api/auth/login/oauth2/code/google`; always start the flow from `/oauth2/authorization/google` so the OAuth2 session state is created.

## Source
- [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html)
- [JWT Best Current Practices (RFC 8725) Explained](https://authparse.com/rfc-8725-jwt-best-current-practices/)
- [JWT Refresh Token Best Practices](https://authparse.com/jwt-refresh-token-best-practices/)
- [How to Revoke a JWT](https://authparse.com/how-to-revoke-a-jwt/)
- [Auth for Web and Mobile: Access + Refresh Token Best Practices](https://7seven7lst.github.io/blog/2026-05-30-auth-web-mobile-access-refresh-token-best-practices)

- [oauth2](https://docs.spring.io/spring-boot/reference/security/oauth2.html)
- [Spring Security – OAuth2 Login](https://www.baeldung.com/spring-security-5-oauth2-login)
- [Implementing OAuth2 with Spring Boot](https://medium.com/@yasiffkhan/implementing-oauth2-with-spring-boot-46a3ecf87911)