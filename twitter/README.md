# twitter

```bash
# из корня репозитория
docker compose up -d
cd ums && ./mvnw spring-boot:run
cd ../twitter && ./mvnw spring-boot:run
```

Порт `8081`, БД `localhost:5433`. Нужен запущенный ums.
