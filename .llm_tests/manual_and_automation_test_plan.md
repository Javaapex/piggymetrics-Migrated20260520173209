# Test Plan: PiggyMetrics Account Service Migration

---

## 1. Unit Test Inventory

### 1.1 Core Classes & Assertions

| Class / Function | Test Method | Assertions |
|---|---|---|
| `AccountApplication.main()` | `testApplicationContextLoads` | Spring context loads without exceptions |
| `AuthServiceClient.createUser()` | `testCreateUserRequest` | Correct HTTP method (POST), URL `/uaa/users`, content-type `APPLICATION_JSON_UTF8` |
| `StatisticsServiceClient.updateStatistics()` | `testUpdateStatisticsRequest` | Correct HTTP method (PUT), URL `/statistics/{accountName}`, path variable resolved |
| `StatisticsServiceClientFallback` | `testFallbackInvoked` | Fallback executes silently without throwing; logs or no-ops as expected |
| `Account` domain | `testAccountFieldValidation` | Non-null name, valid income/expense items, currency not null |
| `User` domain | `testUserFieldValidation` | Non-null username/password, proper serialization to JSON |

### 1.2 Sample Unit Test Skeletons

```java
// Context load test
@SpringBootTest
class AccountApplicationTest {
    @Test
    void contextLoads() {
        // Assert: no exception thrown
    }
}

// Feign client contract test
@ExtendWith(MockitoExtension.class)
class AuthServiceClientTest {
    @Test
    void createUser_shouldPostToCorrectEndpoint() {
        FeignClient annotation = AuthServiceClient.class
            .getAnnotation(FeignClient.class);
        assertEquals("auth-service", annotation.name());

        RequestMapping mapping = AuthServiceClient.class
            .getMethod("createUser", User.class)
            .getAnnotation(RequestMapping.class);
        assertEquals(RequestMethod.POST, mapping.method()[0]);
        assertEquals("/uaa/users", mapping.value()[0]);
        assertEquals(MediaType.APPLICATION_JSON_UTF8_VALUE, mapping.consumes()[0]);
    }
}

// Fallback test
@ExtendWith(MockitoExtension.class)
class StatisticsServiceClientFallbackTest {
    @Test
    void updateStatistics_fallback_shouldNotThrow() {
        StatisticsServiceClientFallback fallback = new StatisticsServiceClientFallback();
        assertDoesNotThrow(() -> fallback.updateStatistics("testAccount", new Account()));
    }
}
```

---

## 2. Automated Test Plan

### 2.1 Integration Tests

| Test ID | Scenario | Endpoint | Method | Expected Result |
|---|---|---|---|---|
| INT-01 | Create new account | `/accounts` | POST | HTTP 200/201, account persisted in DB |
| INT-02 | Get existing account | `/accounts/{name}` | GET | HTTP 200, correct account JSON returned |
| INT-03 | Update account | `/accounts/{name}` | PUT | HTTP 200, updated fields reflected |
| INT-04 | Get current account | `/accounts/current` | GET | HTTP 200, authenticated user's account returned |
| INT-05 | Auth service user creation | `/uaa/users` (via Feign) | POST | User created in auth-service; HTTP 200 |
| INT-06 | Statistics update on save | `/statistics/{name}` (via Feign) | PUT | Statistics service receives update |
| INT-07 | Statistics fallback trigger | Simulate statistics-service down | PUT | Fallback invoked; account save still succeeds |
| INT-08 | Unauthorized access | `/accounts/current` (no token) | GET | HTTP 401 Unauthorized |
| INT-09 | Discovery client registration | Eureka `/apps/ACCOUNT-SERVICE` | GET | Service registered and UP |

### 2.2 API Contract Tests (Spring Cloud Contract / Pact)

```yaml
# Example contract: Create Account
request:
  method: POST
  url: /accounts
  headers:
    Authorization: Bearer <valid_token>
    Content-Type: application/json
  body:
    username: "testuser"
    password: "password"
response:
  status: 200
  body:
    name: "testuser"
    incomes: []
    expenses: []
```

### 2.3 Regression Suite

```
regression/
├── smoke/
│   ├── ApplicationStartupTest.java       # App boots, Eureka registers
│   └── HealthEndpointTest.java           # /actuator/health returns UP
├── functional/
│   ├── AccountCRUDTest.java              # Full create/read/update cycle
│   ├── AuthIntegrationTest.java          # Token-secured endpoints
│   └── FeignClientTest.java             # Feign calls with WireMock stubs
├── fallback/
│   └── CircuitBreakerFallbackTest.java   # Hystrix/Resilience4j fallback
└── security/
    ├── OAuth2TokenValidationTest.java    # Valid/invalid/expired tokens
    └── MethodSecurityTest.java          # @PreAuthorize enforcement
```

### 2.4 WireMock Stub Example

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWireMock(port = 0)
class StatisticsServiceClientTest {

    @Test
    void updateStatistics_shouldCallStatisticsService() {
        stubFor(put(urlEqualTo("/statistics/testAccount"))
            .willReturn(aResponse().withStatus(200)));

        // trigger account save that calls statistics client
        // assert WireMock received the PUT request
        verify(putRequestedFor(urlEqualTo("/statistics/testAccount")));
    }
}
```

---

## 3. Manual Test Cases

### TC-M01: Create New User Account

| Step | Action | Expected Result |
|---|---|---|
| 1 | POST `/accounts` with `{"username":"alice","password":"pass123"}` | HTTP 201, response body contains `name: "alice"` |
|