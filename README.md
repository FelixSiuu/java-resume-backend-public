# resume

個人履歷／作品集後端 API，供管理後台與公開作品站使用。

技術棧：Java 17、Spring Boot 3.5、MyBatis-Plus（`mybatis-plus-spring-boot3-starter`）、MySQL、Redis、Flyway、JWT（HttpOnly
Cookie）+ XSRF、Spring Mail（SMTP 郵箱驗證／忘記密碼／刪除帳號確認碼／公開留言通知站主）、Alibaba Cloud OSS（頭像／專案封面物件儲存，
`alibabacloud-oss-v2`）、Tinify／TinyPNG API（專案封面超限壓縮，`com.tinify:tinify`）、Spring Boot Actuator（獨立管理埠）。

版本：`3.1.0`

---

## 本地啟動

### 前置需求

- JDK 17+
- Docker / Docker Compose（MySQL、Redis）
- 本專案已含 Maven Wrapper（`./mvnw`）
- 可寄信的 SMTP（開發可用 Gmail App Password 等）

### 步驟

1. 複製環境變數範本：

```bash
cp .env.example .env
```

依需要修改 `.env`（至少確認 `SPRING_JWT_SECRET` 長度 ≥ 32，並填好郵件、OSS 與 Tinify 相關變數）。

2. 啟動依賴服務：

```bash
docker compose up -d
```

會啟動 MySQL（`3306`）與 Redis（`6379`）。

3. 啟動應用（預設 `dev` profile，埠號 `8080`）：

```bash
./mvnw spring-boot:run
```

4. 驗證：

- Swagger UI（僅 dev）：http://localhost:8080/swagger-ui.html
- Actuator（獨立埠，預設 `8081`）：http://localhost:8081/actuator/health
- 或呼叫公開介面，例如：`GET /api/v1/public/{username}/about`

資料庫 schema 由 Flyway 在啟動時自動遷移（`src/main/resources/db/migration`）。

---

## Spring Boot Actuator

用於運維監控與探針，與業務 API（`8080`）分開，預設走管理埠 **`8081`**（可用環境變數 `MANAGEMENT_SERVER_PORT` 覆蓋）。業務埠不會暴露
`/actuator`。

常見用途：

| 路徑                           | 說明                                    |
|------------------------------|---------------------------------------|
| `/actuator/health`           | 整體健康狀態                                |
| `/actuator/health/liveness`  | 存活探針（進程是否還活著）                         |
| `/actuator/health/readiness` | 就緒探針（能否接流量；prod 會一併檢查 DB／Redis）       |
| `/actuator/info`             | 應用資訊（含 Maven `build-info` 產生的 jar 版本） |

- **dev**：可多開 `metrics`、`env` 等方便本機除錯。
- **prod**：僅暴露必要 endpoint（如 `health`、`info`），health 不回傳細節；管理埠應限內網或 health-check 來源。

---

## 環境變數與設定

根目錄 `.env` 會被 `application.yaml` 以 `optional:file:.env` 載入。可參考 `.env.example`：

| 變數                                     | 說明                                                                             |
|----------------------------------------|--------------------------------------------------------------------------------|
| `MYSQL_ROOT_PASSWORD`                  | Compose 啟動 MySQL 用的 root 密碼                                                    |
| `MYSQL_DATABASE`                       | 自動建立的資料庫名稱                                                                     |
| `SPRING_DB_USERNAME` / `SPRING_DB_PWD` | 應用連線 DB 的帳密                                                                    |
| `SPRING_DATABASE`                      | 應用使用的資料庫名稱                                                                     |
| `SPRING_JWT_SECRET`                    | JWT 簽名密鑰（至少 32 字元）                                                             |
| `SPRING_MAIL_HOST`                     | SMTP 主機（如 `smtp.gmail.com`）                                                    |
| `SPRING_MAIL_PORT`                     | SMTP 埠（預設 `587`）                                                               |
| `SPRING_MAIL_USERNAME`                 | SMTP 登入帳號                                                                      |
| `SPRING_MAIL_PASSWORD`                 | SMTP 密碼／App Password                                                           |
| `SPRING_MAIL_FROM`                     | 信件 From（建議與登入帳號一致）                                                             |
| `APP_FRONTEND_BASE_URL`                | 前端基底網址（驗證信／重設密碼連結用，如 `https://web-profolio-admin.vercel.app`）                  |
| `MANAGEMENT_SERVER_PORT`               | Actuator 管理埠（預設 `8081`）                                                        |
| `OSS_REGION`                           | OSS 地域（如 `cn-hongkong`）                                                        |
| `OSS_BUCKET`                           | 桶名稱                                                                            |
| `OSS_ENDPOINT`                         | **公網** endpoint 主機名（無 `https://`；用於拼公開圖片 URL，如 `oss-cn-hongkong.aliyuncs.com`） |
| `OSS_ENDPOINT_INTERNAL`                | **內網** endpoint（prod 同地域 ECS 上傳／下載／刪除用）                                        |
| `OSS_ACCESS_KEY` / `OSS_ACCESS_SECRET` | RAM 存取金鑰（建議最小權限，勿用主帳號）                                                         |
| `TINIFY_API_KEY`                       | [Tinify](https://tinypng.com/developers) API key（專案封面上傳超過 2MB 時壓縮用；勿提交真實金鑰）    |

環境設定檔：

- 開發：`src/main/resources/application-dev.yaml`（預設 active；OSS Client 走公網 `OSS_ENDPOINT`）
- 正式：`src/main/resources/application-prod.yaml`（例如 `java -jar … --spring.profiles.active=prod`；OSS Client 走
  `OSS_ENDPOINT_INTERNAL`）

開發環境 Cookie／TTL 相關（`jwt.cookie`）摘要：

- `ACCESS_TOKEN`：短期 access JWT（如 30 分鐘）
- `REFRESH_TOKEN`：refresh（rememberMe 長／短 TTL 不同）
- `XSRF_TOKEN`：CSRF 雙 Cookie 比對用
- CORS 允許來源：`http://localhost:3000`、`http://localhost:5173`（見 `app.cors.allowed-origins`）

正式環境請在 `application-prod.yaml` 對齊 cookie 名稱、TTL，並將 CORS 設為實際前端網域；API 需走 **HTTPS**（`Secure`
Cookie）。郵件、`APP_FRONTEND_BASE_URL`、OSS 與 `TINIFY_API_KEY` 亦須設定。prod 時 ECS 與桶須**同地域**，內網 endpoint 才可用；公開
URL 仍依公網
`OSS_ENDPOINT` 拼接。

---

## 主要 API

基礎路徑 `/api/v1`。**路徑、請求／回應欄位、錯誤碼以 Swagger 為準**（僅 dev）：http://localhost:8080/swagger-ui.html

| 前綴 | 說明 |
|------|------|
| `/api/v1/auth/**` | 註冊、登入、captcha、refresh／logout、郵箱驗證、忘記密碼、刪帳發碼等 |
| `/api/v1/account/**` | 改密、綁定／查詢郵箱、軟刪帳戶（需登入） |
| `/api/v1/myInfo/**` | 履歷內容 CRUD、專案／封面、頭像（需登入） |
| `/api/v1/resume` | 履歷預覽／PDF 匯出（需登入） |
| `/api/v1/public/{username}/**` | 公開履歷讀取、頭像 URL、留言提交（免登入／免 XSRF） |

公開聯絡會依可見性過濾欄位。跨站帶 Cookie 時請用 `credentials: 'include'`（或 axios `withCredentials: true`）。

---

## API 語系（Locale）

全站依下列優先序解析請求語系，結果寫入 `LocaleContextHolder`：

```text
?lang=xxx  >  Accept-Language  >  預設 en
```

支援：`en`、`zh-HK`、`zh-CN`（`?lang=` 亦接受 `zh_HK`／大小寫變體）。

- **公開 API**：依當前語系回業務文案；缺譯文 fallback `en`。JSON 不多出語言欄。
- **後台 API**：回全部語言欄（`*ZhHk`／`*ZhCn`）。
- **錯誤／校驗訊息**：同一 Locale。
- **帳戶郵箱狀態 `nextStepMessage`、驗證／重設／刪除帳號郵件**：同一 Locale。

範例：`GET /api/v1/public/{username}/about?lang=zh-HK`

---

## 公開留言（Contact Message）

訪客可對站主留言（`POST …/public/{username}/messages`）：寫入 `contact_message` 後寄通知信。免登入／免 XSRF；契約見 Swagger。

- 同一訪客 email **60 秒**冷卻（Redis）；**429** `RATE_LIMITED`（`data.cd`），成功亦回 `cd`。
- 前端對此 `POST` **不應**自動重試，以免重複留言。
- 先寫庫再寄信。收件人為站主聯絡 email，沒有則 `app.mail.from`；`Reply-To` 為留言者；**不**自動回覆訪客。
- 寄信失敗仍回成功（留言已入庫），並記錄 `notify_status`。

---

## 頭像與 Alibaba Cloud OSS

頭像二進位存 **OSS**；DB `avatar` 存 `image_path` 等中繼資料，**不再**寫入 `image_data` BLOB。僅有舊 BLOB、`image_path` 為空視為無頭像，需重傳。

- 物件 key（**僅新上傳**）：`{spring.profiles.active}/avatars/{userId}/{millis}.{jpg|jpeg|png}`
- 公開 URL：`https://{OSS_BUCKET}.{OSS_ENDPOINT}/{image_path}`
- 業務上限 **2MB**（JPEG／PNG）；Servlet multipart 全域 **5MB**（與封面共用）。
- GET 回 URL（非 binary）；履歷預覽／PDF 由後端下載後嵌 base64，失敗則略過頭像。

行為：上傳先 put 再寫 DB；重傳先寫新再清舊；刪除先 DB 再 OSS（OSS 失敗只 log）。路徑與欄位見 Swagger。

---

## 專案封面與 Alibaba Cloud OSS

每專案最多一張封面，與頭像同一 OSS 桶；封面接口獨立於專案 JSON CRUD（先建專案再上傳）。列表用縮圖、詳情用原圖，前端直連 OSS。

物件 key：`{spring.profiles.active}/projects/{userId}/{projectId}/{uuid}.{ext}`。契約見 Swagger（`Project` tag）。

### 上傳大小與 Tinify

寫入 OSS 前依大小分流（multipart 硬上限 **5MB**）：

| 原始大小 | 行為 |
|----------|------|
| ≤ **2MB** | 不經 Tinify，直接上傳 |
| **2–5MB** | 經 [Tinify](https://tinypng.com/developers) 壓縮後再上傳；壓完仍 >2MB 或壓縮失敗則拒絕（**不**默默直傳超大檔） |
| > **5MB** | 直接拒絕，不打 Tinify |

- DB 的型別／大小以**最終上傳**為準；金鑰 `TINIFY_API_KEY`。
- Tinify 為同步外呼，建議將此上傳的前端／反向代理 timeout 調到 30–60s。

行為：上傳／更換必要時先壓縮 → put → 更新 DB → 清舊物件；刪封面／刪專案會清對應 OSS。

### 上線注意（OSS）

- 桶需公網可讀（或 CDN）；RAM 金鑰具備 Put／Get／Delete。
- `prod` 用內網 endpoint（ECS 與桶同地域）；`OSS_ENDPOINT` 填公網主機名（無 `https://`）供拼公開 URL。
- 封面壓縮另需有效 `TINIFY_API_KEY`（額度見 [Tinify Developers](https://tinypng.com/developers)）。

---

## 郵箱綁定與驗證

註冊與補綁會寫入 pending email 並寄驗證信。信內連結指向前端，並帶寄出當下的語言前綴：

`{APP_FRONTEND_BASE_URL}/{lang}/verify-email?token={rawToken}`

`lang` 為 `en`、`zh-HK` 或 `zh-CN`。主旨與內文依同一請求語系。前端再呼叫驗證接口；token 綁定 `user_id`，且須與當前 `user.email` 一致。契約見 Swagger。

`PUT /account/update-email` 摘要：同信已驗證 → 拒絕；同信未驗證 → 重寄；換信 → 覆蓋並寄新信。寄信前作廢同 purpose 舊 token。`email_token` 以 `purpose` 區分 `VERIFY`／`RESET`／`DELETE`（約 15 分鐘、單次使用）。郵箱狀態 `nextStepMessage` 依請求語系回傳，請另查帳戶接口，勿只依賴登入當下 VO。

---

## 忘記密碼與重設

未登入時以**已驗證郵箱**重設；身分靠信內一次性 `RESET` token（DB 存 hash）。與已登入改密分開。契約見 Swagger。

```text
captcha → forgot-password → 郵件連結
→ validate-reset-token → reset-password
```

- 僅已驗證且未軟刪才實際寄信；成功訊息固定（避免探測帳號）。
- 連結：`{APP_FRONTEND_BASE_URL}/{lang}/reset-password?token=…`；主旨與內文依寄出當下請求語系。開頁先校驗 token（不消耗），再重設。
- 成功後撤銷該用戶全部 refresh 並清 Cookie。
- 同一 email（小寫）**60 秒**冷卻；**429** `RATE_LIMITED`（`data.cd`）；captcha 錯不延長冷卻。

| | 忘記密碼 | 已登入改密 |
|--|----------|------------|
| 身分 | 信箱 `RESET` token | Access Cookie + 舊密碼 |
| 登入態 | 不需要 | 需要 |

---

## 刪除帳號（Email 確認碼）

已登入刪帳：先向已驗證郵箱索取短確認碼，再軟刪。`DELETE` token 綁定**當前** `user_id` 與 email（換信後舊碼失效）。契約見 Swagger。

```text
GET delete-token（寄短碼）→ DELETE /account（帶確認碼）
```

- 郵件為手輸短碼（非連結）；主旨與內文依寄出當下請求語系；約 15 分鐘、單次使用。
- 同一 `userId` **60 秒**冷卻；**429** 帶 `data.cd`。
- 成功後清 resume Redis、撤銷全部 refresh、清 Cookie。

| | 刪除帳號 | 忘記密碼 |
|--|----------|----------|
| 登入態 | 需要 | 不需要 |
| Captcha | 否 | 是 |
| 郵件 | 短確認碼 | 長 token 連結 |
| 冷卻鍵 | `userId` | `email` |

---

## 錯誤回應契約

失敗時回**正確 HTTP status** + 與成功相同的 `BaseVo` 信封（`isSuccess`／`code`／`message`／`data`）。完整 `code` 以 Swagger／`ErrorMap` 為準。

| HTTP | 前端建議 |
|------|----------|
| **400** | 留在當頁顯示 `message`（驗證／業務參數等） |
| **401**／**403** | 導回重新登入 |
| **404** | 依情境提示 |
| **409** | 提示資源衝突 |
| **429** | 讀 `data.cd` 倒數（發信／留言冷卻等） |
| **500** | 通用錯誤提示 |

- 業務失敗：`BusinessException` + `ErrorMap` → `GlobalExceptionHandler`；少數帶 `data`（如 429 的 `CoolDownVo`）。
- Auth／XSRF 攔截器失敗也回同一套 JSON。
- `@Valid` → 400；未預查的唯一鍵衝突 → 409。

---

## 認證與安全行為

本專案**不以 JSON body 回傳 access／refresh JWT**，改以瀏覽器 Cookie 持有憑證。

### Captcha（Session）

- `GET /auth/captcha` 將驗證碼寫入伺服器 Session（瀏覽器持有 `JSESSIONID`；跨站需 `credentials: 'include'`）。
- `login`、`forgot-password` 在 **captcha 比對成功後立即** `session.removeAttribute`，與後續業務成敗無關；同一碼不可重用，每次請求需重新取圖。

### Cookie

| Cookie          | HttpOnly | 用途                                            |
|-----------------|----------|-----------------------------------------------|
| `ACCESS_TOKEN`  | 是        | 短效 JWT，守衛 `/myInfo`、`/account` 等受保護介面         |
| `REFRESH_TOKEN` | 是        | 不透明 refresh；hash 存 DB；`Path` 為 `/api/v1/auth` |
| `XSRF_TOKEN`    | 否*       | 與請求頭比對，防 CSRF                                 |

\*跨站（例如 Vercel → 獨立 API 網域）時，前端通常**無法**用 `document.cookie` 讀取 API 網域的 Cookie。登入／refresh 成功後請使用回應
body 中的 `xsrfToken`，並在後續變更類請求帶上對應 header（如 `Xsrf-Token`）。

跨站 Cookie 需 `Secure` + `SameSite=None`；正式環境 API 必須 HTTPS。

下列路徑不經 Auth／XSRF 攔截：`register`、`login`、`captcha`、`logout`、`refresh`、`verify-email`、`forgot-password`、
`validate-reset-token`、`reset-password`，以及 `/api/v1/public/**`。

### Access + Refresh 與 rememberMe

- **登入**一律寫入 refresh 紀錄（DB 存 SHA-256 hash，明文只在 Cookie）。
- `rememberMe: true`：refresh Cookie 設較長 `Max-Age`；絕對過期時間 `expires_at` 在登入時寫死。
- `rememberMe: false`：refresh Cookie **不設 Max-Age**（瀏覽器 session）；DB 仍有較短的 `expires_at`。關掉瀏覽器後通常無法再
  refresh。
- Access 過期後，前端呼叫 `POST /api/v1/auth/refresh`：校驗未撤銷且未超過 `expires_at`，再輪替 refresh 並下發新的
  access／xsrf。`expires_at` **不會**因 refresh 而延長。
- 登出會撤銷**當前** refresh（若有）並清 Cookie。
- 改密、**重設密碼**、刪除帳戶會呼叫 `invalidateSession`：清 Cookie，並撤銷該用戶**全部** refresh。

### 帳戶軟刪

`DELETE /account`（需有效刪除確認碼）為軟刪：改寫 username、清空 email、設 `deleted_at`，並清除該用戶 resume 快取與刪帳發碼冷卻。約
**30 天**寬限期後由排程硬刪關聯資料（外鍵 CASCADE）。

### CORS

僅允許設定檔中的來源，且 `allowCredentials: true`。不可使用 `Access-Control-Allow-Origin: *` 搭配 Cookie。
