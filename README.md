# Тввитер, лр 7 и 8

```bash
docker compose up -d
cd ums && ./mvnw spring-boot:run
cd twitter && ./mvnw spring-boot:run
```

- ums: `http://localhost:8080` (БД `localhost:5432`, admin `admin@twitter.local` / `admin12345`)
- twitter: `http://localhost:8081` (БД `localhost:5433`)
