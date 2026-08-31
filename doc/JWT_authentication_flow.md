HTTP Request
     │
     ↓
Authorization: Bearer JWT
     │
     ↓
JwtAuthenticationFilter
     │
     ↓
Validate JWT
     │
     ↓
Extract email
     │
     ↓
Find UserAccount
     │
     ↓
Find UserRole
     │
     ↓
SecurityContext
     │
     ↓
Controller


# After 15 minutes

Access Token
     │
     ├── Valid
     │     ↓
     │   API works
     │
     └── Expired
           ↓
       401 Unauthorized

Backend sends refreshToken

Refresh Token
      │
      ↓
Find in database
      │
      ↓
Check expiration
      │
      ↓
Get UserAccount
      │
      ↓
Generate NEW Access Token
      │
      ↓
Return LoginResponse

# Access Token vs Refresh Token

- Access Token
JWT
Short lifetime
15 minutes
Used for API authorization

- Refresh Token
Random/opaque token
Long lifetime
7 days
Used only to obtain a new access token
Stored in database