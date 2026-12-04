# API Reference — Product's

Base URL: `http://localhost:8080/api/v1/products` (all prices in ₹ INR)

## Detailed Endpoint Specifications

### 1. Add Product
* **Method:** `POST`
* **URL:** `http://localhost:8080/api/v1/products`
* **Headers:** `Content-Type: application/json`
* **Request Body:**
  ```json
  {
    "productName": "Wireless Mechanical Keyboard",
    "category": "Electronics",
    "price": 129.99,
    "quantity": 25
  }
  ```
* **Response Status:** `201 Created`
* **Response Body:**
  ```json
  {
    "productId": 1,
    "productName": "Wireless Mechanical Keyboard",
    "category": "Electronics",
    "price": 129.99,
    "quantity": 25
  }
  ```

---

### 2. Display All Products
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/v1/products`
* **Request Body:** None
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  [
    {
      "productId": 1,
      "productName": "Wireless Mechanical Keyboard",
      "category": "Electronics",
      "price": 129.99,
      "quantity": 25
    },
    {
      "productId": 2,
      "productName": "USB-C Multiport Hub",
      "category": "Electronics",
      "price": 45.50,
      "quantity": 4
    }
  ]
  ```

---

### 3. Get Product By ID
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/v1/products/1`
* **Request Body:** None
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  {
    "productId": 1,
    "productName": "Wireless Mechanical Keyboard",
    "category": "Electronics",
    "price": 129.99,
    "quantity": 25
  }
  ```

---

### 4. Update Product
* **Method:** `PUT`
* **URL:** `http://localhost:8080/api/v1/products/1`
* **Headers:** `Content-Type: application/json`
* **Request Body:**
  ```json
  {
    "productName": "Wireless Mechanical Keyboard (RGB Pro)",
    "category": "Electronics",
    "price": 149.99,
    "quantity": 30
  }
  ```
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  {
    "productId": 1,
    "productName": "Wireless Mechanical Keyboard (RGB Pro)",
    "category": "Electronics",
    "price": 149.99,
    "quantity": 30
  }
  ```

---

### 5. Delete Product
* **Method:** `DELETE`
* **URL:** `http://localhost:8080/api/v1/products/1`
* **Request Body:** None
* **Response Status:** `204 No Content`
* **Response Body:** *(Empty)*

---

### 6. Report: Minimum Price Filter
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/v1/products/reports/price?minPrice=50.00`
* **Request Body:** None
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  [
    {
      "productId": 1,
      "productName": "Wireless Mechanical Keyboard",
      "category": "Electronics",
      "price": 129.99,
      "quantity": 25
    }
  ]
  ```

---

### 7. Report: Category Filter (Case-Insensitive)
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/v1/products/reports/category?category=electronics`
* **Request Body:** None
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  [
    {
      "productId": 1,
      "productName": "Wireless Mechanical Keyboard",
      "category": "Electronics",
      "price": 129.99,
      "quantity": 25
    }
  ]
  ```

---

### 8. Report: Top Stock Filter
* **Method:** `GET`
* **URL:** `http://localhost:8080/api/v1/products/reports/top-stock?limit=2`
* **Request Body:** None
* **Response Status:** `200 OK`
* **Response Body:**
  ```json
  [
    {
      "productId": 1,
      "productName": "Wireless Mechanical Keyboard",
      "category": "Electronics",
      "price": 129.99,
      "quantity": 25
    },
    {
      "productId": 3,
      "productName": "Ergonomic Office Chair",
      "category": "Furniture",
      "price": 289.00,
      "quantity": 15
    }
  ]
  ```

---

## ⚠️ Error Handling & Validations

### 1. Validation Error (`400 Bad Request`)
Triggered when fields fail Jakarta validations (e.g. empty strings, `price <= 0.00`, or `quantity < 0`):
* **Endpoint:** `POST /api/v1/products`
* **Request Body:**
  ```json
  {
    "productName": "",
    "category": "",
    "price": -10.00,
    "quantity": -5
  }
  ```
* **Response Status:** `400 Bad Request`
* **Response Body:**
  ```json
  {
    "timestamp": "2026-11-14T14:30:00.000",
    "status": 400,
    "error": "Validation Failed",
    "message": "Validation failed for one or more fields",
    "fieldErrors": {
      "productName": "Product name is required",
      "category": "Category is required",
      "price": "Price must be greater than 0.00",
      "quantity": "Quantity must be greater than or equal to 0"
    }
  }
  ```

### 2. Not Found Error (`404 Not Found`)
Triggered when querying, updating, or deleting a non-existent ID:
* **Endpoint:** `GET /api/v1/products/99999`
* **Response Status:** `404 Not Found`
* **Response Body:**
  ```json
  {
    "timestamp": "2026-11-14T14:30:00.000",
    "status": 404,
    "error": "Not Found",
    "message": "Product not found with ID: 99999"
  }
  ```

---

## 🧪 Testing Tools Included

* **VS Code REST Client:** Open [products.http](products.http) and click **"Send Request"** above each scenario.
* **Postman:** Import [products.http](products.http) directly into Postman via the **Import** button.
* **Chrome Browser:** Paste any `GET` URL (e.g. `http://localhost:8080/api/v1/products`) directly in the address bar.

## Category and validation improvements

- The Add/Edit Product category field provides suggestions for common categories and categories already used in the inventory.
- Users can type a new category; successfully saved custom categories are remembered in the current browser using local storage.
- Category suggestions are deduplicated without regard to letter case.
- Product names and categories are whitespace-normalized by the backend.
- Product name and category lengths are validated by both the browser and the API (100 and 60 characters respectively).
- The form validates positive prices and whole-number quantities before submitting.

Custom category suggestions are browser-specific. The selected category itself is stored with the product in the H2 database, so it remains part of the product record when the application is opened elsewhere.
