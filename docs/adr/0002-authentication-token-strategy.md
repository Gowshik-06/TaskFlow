# ADR 0002 — Authentication token strategy

- **Status:** Accepted (implementation in Phase 1)
- **Date:** 2026-12-03
- **Deciders:** DayFlow project owner

## Context

DayFlow is multi-user and stores personal and academic data. Tokens must not be
readable by injected scripts, and a leaked refresh token must not grant
permanent access.

## Decision

Use **short-lived JWT access tokens held in memory** and **opaque refresh tokens
delivered in an `HttpOnly` cookie**.

- The access token is kept only in a JavaScript variable / React context.
- It is never written to `localStorage` or `sessionStorage`.
- The refresh token is stored in a `Secure`, `HttpOnly`, `SameSite` cookie in
  production.
- Only a SHA-256 hash of the refresh token is stored in `refresh_tokens`.
- Refresh tokens are rotated on every use; the previous token is revoked.
- Logout revokes the refresh token and clears the cookie.
- Cookie-authenticated operations are protected against CSRF.
- Spring Security builds the authentication context; controllers read the
  authenticated user ID from it.

## Consequences

### Positive

- XSS cannot read the refresh token or the in-memory access token from storage.
- Database compromise does not expose usable refresh tokens.
- Rotation limits replay windows.

### Negative

- A full page reload loses the in-memory access token and requires a refresh
  call before authenticated requests can proceed.
- CSRF protection and cookie settings add configuration complexity.
- Multiple tabs need a coordinated refresh strategy.

## Alternatives considered

- **Tokens in `localStorage`:** rejected because any XSS can exfiltrate them.
- **Long-lived access tokens:** rejected because revocation is difficult.
- **Server-side sessions only:** viable, but the approved architecture specifies
  JWT access tokens with refresh-token rotation.
