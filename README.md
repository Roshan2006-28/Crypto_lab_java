# CRYPTO LAB - Multi Cipher Encryption System

Full stack cryptography learning laboratory built with Spring Boot REST API + Supabase PostgreSQL + HTML/CSS/JavaScript frontend.

## Folder Structure

```text
cryptolab/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/cryptolab/
│       ├── controller/  (AuthController, CryptoController, HistoryController)
│       ├── service/     (UserService, CryptoService)
│       ├── repository/  (UserRepository, HistoryRepository)
│       ├── model/       (User, CryptoHistory)
│       ├── dto/         (AuthDTOs, CryptoDTOs)
│       ├── crypto/      (all algorithm classes)
│       └── config/      (SecurityConfig, JwtUtil)
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── dashboard.html
│   ├── encrypt.html
│   ├── decrypt.html
│   ├── algorithms.html
│   ├── history.html
│   ├── style.css
│   └── app.js
└── database/
    └── schema.sql
```

## Backend API

- `POST /api/auth/register` -> create user (`name`, `email`, `username`, `password`)
- `POST /api/auth/login` -> authenticate (`username`, `password`)
- `POST /api/crypto/encrypt` -> encrypt text + save history
- `POST /api/crypto/decrypt` -> decrypt text + save history
- `GET /api/crypto/algorithms` -> list supported algorithms
- `GET /api/history` -> fetch user operation history
- `GET /api/history/stats` -> dashboard counts

## Database Schema (Supabase PostgreSQL)

- `users(id UUID PK, name, email, username, password)`
- `crypto_history(id UUID PK, user_id, input_text, cipher_type, key_value, encrypted_text, decrypted_text, created_at)`

## Supported Algorithms

- Caesar Cipher
- Additive Cipher
- Multiplicative Cipher
- Affine Cipher
- Autokey Cipher
- Rail Fence Cipher
- Columnar Transposition Cipher
- One Time Pad
- Stream Cipher (XOR)
- Block Cipher (substitution demo)
- RSA Cryptosystem
- ElGamal Cryptosystem
- Digital Signature Scheme
- Entropy Calculation

## Run Locally

1) Create Supabase project and run `database/schema.sql` in SQL Editor.

2) Configure `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://db.YOUR_PROJECT_REF.supabase.co:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=YOUR_DB_PASSWORD
jwt.secret=YOUR_LONG_SECRET_KEY_AT_LEAST_32_CHARS
```

3) Start backend:

```bash
cd backend
mvn spring-boot:run
```

4) Serve frontend:

```bash
cd frontend
python -m http.server 5500
```

5) Open `http://localhost:5500/index.html`.
