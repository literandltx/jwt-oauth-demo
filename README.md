## Google OAuth2 Authentication Flow

#### Endpoints
- **Default Login Page (Multi-provider links):** `GET /login`
- **Start Login — Google:** `GET /oauth2/authorization/google`
- **Start Login — GitHub:** `GET /oauth2/authorization/github`
- **Google Callback (redirect URI):** `GET /api/auth/login/oauth2/code/google`
- **GitHub Callback (Redirect URI):** `GET /api/auth/login/oauth2/code/github`
- **Verify email:** `GET /api/auth/verify-email?token=...`

#### Flow
1. The client opens the start login URL.
2. Spring Security redirects to the provider with `redirect_uri` and `state`.
3. The provider redirects back with `code` and `state`.
4. Spring Security exchanges the code and loads the user info. For GitHub, `GitHubOAuth2UserService` also fetches the primary verified email from `/user/emails`.
5. `OAuth2AuthenticationSuccessHandler` finds, links or creates the user, returns the access token as JSON and sets the refresh token in an `HttpOnly` cookie.

A failed login returns `401` with `{"error":"oauth_login_failed"}`.

#### Account linking
- **Provider account already linked:** sign in as that user.
- **Verified local email:** link the provider, keep the password.
- **Unverified local email** (registered with a password, verification link never used): link the provider, replace the password, revoke refresh tokens, mark the email as verified.
- **No local account:** create a verified user with a random password.
- **Deleted user:** login is rejected.

Google and GitHub accounts with the same verified email share one user.

#### Security
- Sessions are `STATELESS` for authentication; protected endpoints require a JWT.
- A temporary HTTP session holds `state` during the flow and is invalidated after login.
- Expired refresh tokens are deleted daily at 03:00 UTC, after a 7-day retention period.

#### Rate Limiting
`RateLimitFilter` limits requests to all endpoints except `/actuator/health`, using fixed window counters.

| Limit | Applies to | Threshold | Key |
|---|---|---|---|
| IP | every request | 100 per 60 s | `rate:ip:{ip}` |
| User | authenticated requests | 300 per 60 s | `rate:user:{userId}` |
| Burst | every request | 10 per 10 s | `rate:burst:{ip}` |

- A request is counted only if all applicable limits allow it.
- A blocked request gets `429 Too Many Requests` with a `Retry-After` header (seconds) and is logged:
  `{"status":"error","message":"Too many requests","retryAfter":<seconds>}`
- An invalid JWT is treated as anonymous, so only the IP and burst limits apply.
- `X-Forwarded-For` is used only when the request comes from a trusted proxy.
- If the limiter filter fails, the request is allowed.

#### Emails
- Registration with a password sends a verification link (valid for 24 hours, single use).
- A welcome email is sent once: after verification, or after OAuth registration or linking to an unverified account.
- Delivery is asynchronous, after the database commit. Failures are only logged.
- `app.mail.provider` selects `smtp` or `log` (local development).

#### Setup
- Register each callback URL (with `http://localhost:8080`) in Google Cloud Console and the GitHub OAuth App.
- GitHub requires the `user:email` scope.

#### Known limitations
- There is no endpoint to resend the verification email.
- Email delivery failures are only logged and not retried.
- Unverified users can still log in with a password.
- HTTP Basic is still enabled.
- There is no password reset, so OAuth-created users cannot set a password.
- There is no email normalization or validation.
- Rate limit counters are in memory: they reset on restart and are not shared between instances.
- The burst limit caps one IP at about 60 requests per minute, so the IP limit of 100 is rarely reached.
- `/login` has no stricter brute-force limit of its own.

## Source
- [RFC 8725](https://www.rfc-editor.org/rfc/rfc8725.html)
- [JWT Best Current Practices (RFC 8725) Explained](https://authparse.com/rfc-8725-jwt-best-current-practices/)
- [JWT Refresh Token Best Practices](https://authparse.com/jwt-refresh-token-best-practices/)
- [How to Revoke a JWT](https://authparse.com/how-to-revoke-a-jwt/)
- [Auth for Web and Mobile: Access + Refresh Token Best Practices](https://7seven7lst.github.io/blog/2026-05-30-auth-web-mobile-access-refresh-token-best-practices)

- [oauth2](https://docs.spring.io/spring-boot/reference/security/oauth2.html)
- [Spring Security – OAuth2 Login](https://www.baeldung.com/spring-security-5-oauth2-login)
- [Implementing OAuth2 with Spring Boot](https://medium.com/@yasiffkhan/implementing-oauth2-with-spring-boot-46a3ecf87911)

- [Scalable rate limiter](https://blog.cloudflare.com/counting-things-a-lot-of-different-things/)
- [Rate limiters](https://stripe.com/blog/rate-limiters)