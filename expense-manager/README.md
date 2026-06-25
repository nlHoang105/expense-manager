# He thong quan ly chi tieu ca nhan (REST API)

Du an Spring Boot + MySQL, cung cap REST API de quan ly nhieu nguon tien
(tien mat, ngan hang, vi dien tu), danh muc, va giao dich thu/chi. So du
moi nguon tien duoc tu dong cap nhat khi tao/sua/xoa giao dich.

## 1. Yeu cau he thong

- Java 17 hoac moi hon (kiem tra: `java -version`)
- Maven 3.6+ (kiem tra: `mvn -version`)
- MySQL 8.0+ dang chay tren may

## 2. Cai dat

### Buoc 1: Tao database

Mo MySQL (vi du qua terminal `mysql -u root -p` hoac MySQL Workbench) va chay:

```sql
CREATE DATABASE expense_manager;
```

### Buoc 2: Cau hinh ket noi

Mo file `src/main/resources/application.properties`, sua 2 dong sau cho
khop voi MySQL tren may ban:

```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

### Buoc 3: Chay ung dung

Tai thu muc goc cua du an (noi co file `pom.xml`), chay:

```bash
mvn spring-boot:run
```

Lan dau chay, Hibernate se tu dong tao cac bang `accounts`, `categories`,
`transactions` trong database `expense_manager` (nho cau hinh
`spring.jpa.hibernate.ddl-auto=update`).

Server se chay tai: **http://localhost:8080**

### Buoc 4 (tuy chon): Build file .jar de chay doc lap

```bash
mvn clean package
java -jar target/expense-manager.jar
```

## 3. Cau truc du an

```
expense-manager/
├── pom.xml
├── src/main/java/com/expensemanager/
│   ├── ExpenseManagerApplication.java   # Diem khoi dau
│   ├── entity/        # Account, Category, Transaction (anh xa bang DB)
│   ├── repository/    # Truy van du lieu (Spring Data JPA)
│   ├── dto/            # Du lieu vao/ra qua API (Request/Response)
│   ├── service/        # Logic nghiep vu (tang interface + impl)
│   ├── controller/    # Dinh nghia REST endpoint
│   └── exception/    # Xu ly loi tap trung
└── src/main/resources/
    └── application.properties
```

## 4. Danh sach API

### Nguon tien (`/api/accounts`)

| Method | Endpoint              | Mo ta                              |
|--------|-----------------------|-------------------------------------|
| POST   | `/api/accounts`       | Tao nguon tien moi                  |
| GET    | `/api/accounts`       | Lay danh sach nguon tien            |
| GET    | `/api/accounts/{id}`  | Lay chi tiet 1 nguon tien           |
| PUT    | `/api/accounts/{id}`  | Sua ten/loai nguon tien             |
| DELETE | `/api/accounts/{id}`  | Xoa nguon tien (chua co giao dich)  |

### Danh muc (`/api/categories`)

| Method | Endpoint                          | Mo ta                          |
|--------|------------------------------------|----------------------------------|
| POST   | `/api/categories`                  | Tao danh muc moi                |
| GET    | `/api/categories`                  | Lay tat ca danh muc             |
| GET    | `/api/categories?type=EXPENSE`     | Loc theo loai (INCOME/EXPENSE)  |
| GET    | `/api/categories/{id}`             | Lay chi tiet 1 danh muc         |
| PUT    | `/api/categories/{id}`             | Sua danh muc                    |
| DELETE | `/api/categories/{id}`             | Xoa danh muc                    |

### Giao dich (`/api/transactions`)

| Method | Endpoint                                      | Mo ta                       |
|--------|------------------------------------------------|--------------------------------|
| POST   | `/api/transactions`                            | Tao giao dich moi             |
| GET    | `/api/transactions`                            | Lay tat ca giao dich          |
| GET    | `/api/transactions/{id}`                       | Chi tiet 1 giao dich          |
| GET    | `/api/transactions/account/{accountId}`        | Loc theo nguon tien           |
| GET    | `/api/transactions/category/{categoryId}`      | Loc theo danh muc             |
| GET    | `/api/transactions/range?from=...&to=...`      | Loc theo khoang ngay (yyyy-MM-dd) |
| PUT    | `/api/transactions/{id}`                       | Sua giao dich                 |
| DELETE | `/api/transactions/{id}`                       | Xoa giao dich                 |

### Tong quan (`/api/summary`)

| Method | Endpoint                                    | Mo ta                                           |
|--------|-----------------------------------------------|---------------------------------------------------|
| GET    | `/api/summary`                                | Tong quan thang hien tai                          |
| GET    | `/api/summary?from=2026-01-01&to=2026-01-31`  | Tong quan trong khoang thoi gian tuy chon         |

Ket qua tra ve gom: tong so du tat ca nguon tien, chi tiet so du tung
nguon, tong thu, tong chi, chenh lech thu-chi, va chi tieu nhom theo danh muc.

## 5. Vi du goi API (dung curl)

### Tao nguon tien

```bash
curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "Tien mat", "type": "CASH", "initialBalance": 2000000}'

curl -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"name": "Vietcombank", "type": "BANK", "initialBalance": 15000000}'
```

### Tao danh muc

```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name": "An uong", "type": "EXPENSE"}'

curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name": "Luong", "type": "INCOME"}'
```

### Tao giao dich chi tieu

```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "type": "EXPENSE",
    "amount": 75000,
    "note": "An trua",
    "accountId": 1,
    "categoryId": 1
  }'
```

### Xem tong quan thang nay

```bash
curl http://localhost:8080/api/summary
```

## 6. Logic quan trong can biet

- **So du tu dong cap nhat**: khi tao giao dich `INCOME`, so du nguon
  tien duoc cong them; `EXPENSE` thi tru di. Khi sua/xoa giao dich, he
  thong tu hoan tac tac dong cu truoc khi ap tac dong moi.
- **Khong cho sua truc tiep so du**: API `PUT /api/accounts/{id}` chi
  cho sua ten va loai, khong cho sua `balance` truc tiep — tranh sai
  lech voi lich su giao dich. Muon thay doi so du, hay tao giao dich.
- **Kiem tra so du khi chi tieu**: neu so du khong du, API tra ve loi
  `400 Bad Request` va khong tao giao dich.
- **Khong xoa duoc nguon tien/danh muc da co giao dich**: phai xoa cac
  giao dich lien quan truoc.

## 7. Xu ly loi

Moi loi tra ve theo cau truc JSON dong nhat:

```json
{
  "timestamp": "2026-06-25T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "So du cua 'Tien mat' khong du de thuc hien giao dich nay",
  "details": null
}
```
