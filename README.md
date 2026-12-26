
## Google OAuth2 Authentication Flow

#### Endpoints
- **Default Login Page (Multi-provider links):** `GET /login`
- **Start Login — Google:** `GET /oauth2/authorization/google`
- **Callback (redirect URI):** `GET /api/auth/login/oauth2/code/google`
- **Verify email (mock):** `GET /api/auth/verify-email?token=...`

[//]: # (- **Start Login — GitHub:** `GET /oauth2/authorization/github`)
[//]: # (- **OAuth2 Callback — GitHub &#40;Redirect URI&#41;:** `GET /api/auth/login/oauth2/code/github`)

#### Flow
1. The client opens `http://localhost:8080/oauth2/authorization/google`.
2. Spring Security redirects to Google with the `redirect_uri` and `state`.
3. Google redirects back to the callback with `code` and `state`.
4. `OAuth2LoginAuthenticationFilter` exchanges the code and loads the user info.
5. `OAuth2AuthenticationSuccessHandler` finds, links or creates the user, returns the access token as JSON and sets the refresh token in an `HttpOnly` cookie.

#### Account linking
- **Google account already linked:** sign in as that user.
- **Verified local email:** link Google, keep the password.
- **Unverified local email:** link Google, replace the password, revoke refresh tokens, mark the email as verified.
- **No local account:** create a verified user with a random password.
- **No verified email from Google:** create a separate `@oauth.local` account. (edge case)
- **Deleted user:** login is rejected.

#### Security
- Sessions are `STATELESS` for authentication; protected endpoints require a JWT.
- A temporary HTTP session holds `state` during the flow and is invalidated after login.

#### Notes
- Register `http://localhost:8080/api/auth/login/oauth2/code/google` as the **Authorized redirect URI** in Google Cloud Console.
- Always start from `/oauth2/authorization/google`, never from the callback URL.
- Email verification is a mock: the link is written to the log and tokens are lost on restart.

## Source
- [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html)
- [JWT Best Current Practices (RFC 8725) Explained](https://authparse.com/rfc-8725-jwt-best-current-practices/)
- [JWT Refresh Token Best Practices](https://authparse.com/jwt-refresh-token-best-practices/)
- [How to Revoke a JWT](https://authparse.com/how-to-revoke-a-jwt/)
- [Auth for Web and Mobile: Access + Refresh Token Best Practices](https://7seven7lst.github.io/blog/2026-05-30-auth-web-mobile-access-refresh-token-best-practices)

- [oauth2](https://docs.spring.io/spring-boot/reference/security/oauth2.html)
- [Spring Security – OAuth2 Login](https://www.baeldung.com/spring-security-5-oauth2-login)
- [Implementing OAuth2 with Spring Boot](https://medium.com/@yasiffkhan/implementing-oauth2-with-spring-boot-46a3ecf87911)