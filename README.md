# Product's — Product & Inventory Management

A layered **Spring Boot 4 / Java 21** REST API with a responsive HTML + JavaScript dashboard for managing products and stock. All prices are in Indian Rupees (₹ INR).

## Features

- Add, edit and delete products (with confirmation popup after every add / edit / delete)
- Product name accepts letters and spaces only (no numbers)
- Category chosen from a dropdown (Electronics, Clothing, Office Supplies, …)
- Price must be greater than ₹0 (negative values are blocked); quantity must be 0 or more
- Reports: price threshold, category filter, top stocked
- Low-stock alerts (fewer than 10 units)
- Data is stored in a local **H2 file database** — no database installation needed

## Tech stack

Java 21 · Spring Boot 4.1 · Spring Data JPA · Bean Validation · H2 · Lombok · Maven · Bootstrap 5 + vanilla JS

## Project structure

```
productmanagement/
├── pom.xml
├── mvnw / mvnw.cmd / .mvn/          Maven wrapper
├── README.md
├── docs/                            API reference, specifications, REST Client tests (products.http)
└── src/
    ├── main/
    │   ├── java/com/example/productmanagement/
    │   │   ├── ProductmanagementApplication.java
    │   │   ├── controller/          REST endpoints
    │   │   ├── service/ (+ impl/)   business logic
    │   │   ├── repository/          Spring Data JPA
    │   │   ├── entity/  dto/  mapper/
    │   │   ├── exception/           custom + global exception handling
    │   │   └── config/              sample-data initializer
    │   └── resources/
    │       ├── application.properties
    │       ├── schema.sql
    │       └── static/              index.html, css/style.css, js/app.js
    └── test/java/...
```

## Run locally

**Requirements:** JDK 21 (Maven is not required — the wrapper downloads it).

```powershell
# Windows
.\mvnw.cmd spring-boot:run
```
```bash
# macOS / Linux
./mvnw spring-boot:run
```

Or in Spring Tools / VS Code: open `ProductmanagementApplication.java` and click **Run**.

Open **http://localhost:8080** for the dashboard. The H2 console is at http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:file:./data/product_db`, user `sa`, empty password).

The `data/` folder is created on first run and is intentionally not committed to Git.

## API overview

Base URL: `http://localhost:8080/api/v1/products`

| Operation | Method | Endpoint | Status |
| :-- | :-- | :-- | :-- |
| Add product | `POST` | `/api/v1/products` | `201 Created` |
| List products | `GET` | `/api/v1/products` | `200 OK` |
| Get by ID | `GET` | `/api/v1/products/{id}` | `200 OK` |
| Update | `PUT` | `/api/v1/products/{id}` | `200 OK` |
| Delete | `DELETE` | `/api/v1/products/{id}` | `204 No Content` |
| Report: min price | `GET` | `/api/v1/products/reports/price?minPrice=` | `200 OK` |
| Report: category | `GET` | `/api/v1/products/reports/category?category=` | `200 OK` |
| Report: top stock | `GET` | `/api/v1/products/reports/top-stock?limit=` | `200 OK` |

Full request/response examples: [docs/API.md](docs/API.md).


============================================================================

Project ScreenShot

============================================================================

Project Interface :

<img width="1917" height="930" alt="image" src="https://github.com/user-attachments/assets/d0230008-d031-4286-9878-5c46087d552b" />

=============================================================================================

Product Add Section :

<img width="1917" height="937" alt="image" src="https://github.com/user-attachments/assets/e87a1a06-8f6a-4054-b935-c56ff58a053c" />

=============================================================================================


Product Report :
<img width="1917" height="928" alt="image" src="https://github.com/user-attachments/assets/801ae55d-8b5d-46b9-9ed4-9cb7c8498562" />

=============================================================================================


Delete Product :
<img width="1917" height="930" alt="image" src="https://github.com/user-attachments/assets/6414a9d0-0506-409e-83e7-237e539ed351" />

=============================================================================================


LowStock Report :

<img width="1917" height="922" alt="image" src="https://github.com/user-attachments/assets/27b4db7a-9680-4d59-b586-255f9f49d230" />

=============================================================================================


