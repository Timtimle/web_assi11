# WebSocket Support Chat

24110008 - Nguyen Gia Bao

Java 17, Spring Boot, WebSocket, Spring Data JPA, H2.

## Chay
Trong thu muc chua `pom.xml`:

```bash
mvn clean spring-boot:run
```

- Khach hang: http://localhost:8096
- Nhan vien ho tro: http://localhost:8096/support

Mo 2 tab: nhap ten va gui tin o trang khach hang; mo trang ho tro de tra loi. Tin nhan duoc luu trong H2 (`chat-support-db.mv.db`).

## Co che WebSocket
Trinh duyet gui HTTP Upgrade de mo ket noi WebSocket `/ws/chat`. Sau handshake, hai ben giu ket noi TCP hai chieu. Khi co tin nhan, Spring WebSocket handler luu vao database va day su kien ngay den cac tab lien quan (khong can polling). Khi tai lai trang, server gui lich su tu H2. Giao thuc JSON gom `hello`, `send`, `open`, `set-status`; su kien tra ve gom `ready`, `history`, `message`, `conversation-list`, `conversation-updated`, `error`.

Du an demo khong co dang nhap nhan vien, chi nen chay noi bo de kiem thu.
