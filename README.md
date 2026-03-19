# Fullstack 2026 — Spring Boot + React

> Project by **Sergio Lema** — [YouTube: The Dev World](https://www.youtube.com/@thedevworld) · [Blog: sergiolema.dev](https://sergiolema.dev)

---

## Project Structure

```
fullstack-2026/
├── backend/                         # Spring Boot 4.x application
│   ├── compose.yaml                 # Docker Compose — Postgres (managed by Spring Boot)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/sergio/fullstack/backend/
│       │   │   ├── controllers/     # REST controllers (UserController, ItemController)
│       │   │   ├── dtos/            # Java Records — request/response contracts
│       │   │   ├── entities/        # JPA entities (User, Item)
│       │   │   ├── repositories/    # Spring Data JPA repositories
│       │   │   └── services/        # Business logic (interface + impl)
│       │   └── resources/
│       │       └── application.properties
│       └── test/
│           ├── java/.../
│           │   ├── BackendApplicationTests.java   # Integration test (Testcontainers)
│           │   ├── controllers/                   # WebMvcTest slice tests
│           │   └── services/                      # Unit tests (Mockito)
│           └── resources/
│               └── application.properties         # Overrides for test (disables Docker Compose)
│
└── frontend/                        # React 19 + Vite + TypeScript application
    ├── vite.config.ts               # Vite proxy — routes /api to localhost:8080
    └── src/
        ├── api/                     # Typed fetch helpers (users.ts, items.ts)
        ├── types/                   # TypeScript interfaces mirroring Java records
        │   ├── user.ts
        │   └── item.ts
        ├── components/              # React components (UserList, ItemList)
        ├── App.tsx
        └── main.tsx
```

---

## Prerequisites

| Tool | Version |
|------|---------|
| Java | 21+ |
| Maven | via `./mvnw` wrapper |
| Node.js | 20+ |
| Docker | running via Lima, Colima, or Docker Desktop |

---

## How to Start

### Backend

Docker Compose is managed automatically by Spring Boot. Just run the application — it will start the Postgres container, detect a free port, and inject the datasource configuration on its own.

```bash
cd backend
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

The UI will be available at `http://localhost:5173`. All `/api` calls are proxied to the backend — no CORS configuration needed.

### Both Together

Open two terminals and run each command above in parallel.

---

## API Endpoints

### Users — `/api/users`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/users` | List all users |
| `GET` | `/api/users/{id}` | Get user by id |
| `POST` | `/api/users` | Create a user |
| `PUT` | `/api/users/{id}` | Update a user |
| `DELETE` | `/api/users/{id}` | Delete a user |

### Items — `/api/items`

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/items` | List all items |
| `GET` | `/api/items/{id}` | Get item by id |
| `GET` | `/api/items/user/{userId}` | Get items by user |
| `POST` | `/api/items` | Create an item |
| `PUT` | `/api/items/{id}` | Update an item |
| `DELETE` | `/api/items/{id}` | Delete an item |

---

## How to Test

### Run all backend tests

```bash
cd backend
./mvnw test
```

This runs three categories of tests:

| Test class | Type | Tool |
|------------|------|------|
| `BackendApplicationTests` | Integration — full Spring context + real Postgres | Testcontainers |
| `*ControllerTest` | Web layer slice — HTTP/JSON contract | `@WebMvcTest` + Mockito |
| `*ServiceTest` | Unit — business logic isolation | Mockito |

### Run a specific test class

```bash
./mvnw test -Dtest=UserServiceTest
```

### Frontend type checking

```bash
cd frontend
npm run build   # runs tsc then vite build
```

---

## Configuring Testcontainers with Lima (or any non-standard Docker socket)

Testcontainers' Surefire-forked JVM does **not** automatically inherit environment variables such as `DOCKER_HOST`. The following steps are required.

### 1. Locate your Lima Docker socket

```bash
echo $DOCKER_HOST
# unix:///Users/<you>/docker.sock  (Lima default)
# unix:///Users/<you>/.colima/default/docker.sock  (Colima)
```

### 2. Create `~/.testcontainers.properties`

This file is always read by Testcontainers regardless of how the JVM was started.

```properties
# Point to the Lima/Colima socket
docker.host=unix:///Users/<you>/docker.sock

# Disable Ryuk — the resource-reaper container that Lima cannot start
# because it requires privileged access to the Docker socket from inside a container
ryuk.disabled=true
```

### 3. Pass `DOCKER_HOST` and `TESTCONTAINERS_RYUK_DISABLED` through Maven Surefire

`~/.testcontainers.properties` handles most cases, but the Surefire plugin forks a new JVM process. Pass the values explicitly to guarantee they are inherited:

```xml
<!-- pom.xml -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <environmentVariables>
            <TESTCONTAINERS_RYUK_DISABLED>true</TESTCONTAINERS_RYUK_DISABLED>
            <DOCKER_HOST>${env.DOCKER_HOST}</DOCKER_HOST>
        </environmentVariables>
    </configuration>
</plugin>
```

### 4. Disable Spring Boot Docker Compose in tests

Docker Compose starts Postgres at runtime. Tests use Testcontainers instead, so Docker Compose must be disabled to avoid a conflict:

```properties
# src/test/resources/application.properties
spring.docker.compose.enabled=false
```

### 5. Integration test setup (`@ServiceConnection`)

Spring Boot's `@ServiceConnection` reads the container's host/port and injects the datasource automatically — no manual `application.properties` overrides needed:

```java
@SpringBootTest
@Testcontainers
class BackendApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:latest");

    @Test
    void contextLoads() {}
}
```

---

## Episode 1 — 2026 Stack Explained

[Youtube video](https://youtu.be/BD_SeOOD3t4)

### 1. Spring Docker Compose — Zero-Config Infrastructure

**The old way:** a separate `docker-compose.yml` you had to run manually before starting the app. Forget to run it and you get a `ConnectionRefusedException`.

**The 2026 way:** add the `spring-boot-docker-compose` dependency. Spring Boot detects `compose.yaml` at startup, calls the Docker API, starts the services, and **injects the datasource URL automatically**. There is nothing to configure in `application.properties`.

```yaml
# compose.yaml
services:
  postgres:
    image: 'postgres:latest'
    environment:
      - 'POSTGRES_DB=dev_db'
      - 'POSTGRES_PASSWORD=secret'
      - 'POSTGRES_USER=sergio'
    ports:
      - '5432'          # no host port — Spring picks a free one
```

The `ports: - '5432'` syntax (no host side) tells Docker to assign a random free port, eliminating the classic "Port 5432 already in use" error.

---

### 2. Virtual Threads (Project Loom) — One Line to Scale

**The old way:** reactive programming (WebFlux, Project Reactor) to avoid blocking OS threads under load. The result was complex, hard-to-debug code for problems that most apps never actually have.

**The 2026 way:** one property.

```properties
# application.properties
spring.threads.virtual.enabled=true
```

Spring Boot replaces Tomcat's thread pool and all task executors with Virtual Threads. You write plain blocking code; the JVM schedules millions of virtual threads on a handful of carrier threads. `Thread.sleep()` is no longer a sin.

When to still consider reactive: CPU-bound workloads (image processing, crypto). For everything else — fetching from a database and returning JSON — Virtual Threads win on simplicity.

---

### 3. React 19 + Vite — The React Compiler Takes Over

**The old way:** manual performance optimization with `useMemo` and `useCallback`. Developers added these hooks everywhere, often incorrectly (wrong dependency arrays), making things slower and harder to read.

**The 2026 way:** the React Compiler analyses the component tree and memoizes automatically. Write components as plain functions.

```tsx
// No useMemo, no useCallback — just logic
function UserList() {
  const [users, setUsers] = useState<UserResponse[]>([]);
  // ...
}
```

Vite provides near-instant HMR and a production build in seconds.

---

### 4. Zero-CORS Development via Vite Proxy

**The old way:** `@CrossOrigin("*")` on every controller, or a global `CorsConfiguration` that invariably got copy-pasted into production.

**The 2026 way:** Vite forwards `/api` requests to the Spring Boot server. The browser sees a single origin (`localhost:5173`) and never issues a CORS pre-flight.

```ts
// vite.config.ts
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',
      changeOrigin: true,
    },
  },
},
```

React code calls `/api/users` with no port, no hostname. This also mirrors a typical production setup where a gateway or Nginx sits in front of both services.

---

### 5. Type-Safe Contract — Java Records ↔ TypeScript Interfaces

**The old way:** a Java DTO on one side, a TypeScript interface on the other, manually kept in sync. One field rename later and the frontend shows `undefined`.

**The 2026 way:** define the contract once as a Java record, mirror it immediately in TypeScript. In a future episode this will be automated with OpenAPI Generator.

```java
// Java record — immutable, no Lombok needed
public record UserResponse(
    Long id,
    String name,
    String email,
    LocalDateTime joinedAt
) {}
```

```ts
// TypeScript interface — exact mirror
export interface UserResponse {
  id: number;
  name: string;
  email: string;
  joinedAt: string;   // LocalDateTime serialises to ISO-8601 string
}
```

Rule: if you rename a field in the Java record, you rename it in the TypeScript interface in the same commit. No exceptions.

---

## Episode 2 — Modern State Management

[Youtube video](https://youtu.be/4F9XwCTbYgw)

### The Problem with the Old Approach

The classic `useState` + `useEffect` pattern treats server data as local component state. This leads to:

- **Duplicated requests** — two components needing the same user each fire their own fetch.
- **Manual status flags** — every component carries its own `loading`, `error`, `data` state.
- **No cache** — every mount triggers a network round-trip, even for data fetched seconds ago.
- **No rollback** — optimistic updates are either missing or hand-rolled per component.

---

### 1. TanStack Query — Server State Separation

`@tanstack/react-query` is installed and a `QueryClientProvider` wraps the app in `main.tsx`. All server data now lives in a shared, application-wide cache. Two components calling `useUsers()` share one request and one cache entry — no prop drilling, no context wiring.

```ts
// src/hooks/useUsers.ts
export const useUsers = () =>
  useQuery({ queryKey: ['users'], queryFn: getUsers, staleTime: 1000 * 60 * 5 });

export const useUser = (id: number) =>
  useQuery({ queryKey: ['users', id], queryFn: () => getUserById(id), staleTime: 1000 * 60 * 5 });
```

The query key `['users', id]` is both the cache key and the invalidation target. Any mutation that calls `invalidateQueries({ queryKey: ['users'] })` will refetch every query whose key starts with `'users'`.

---

### 2. Cache Hydration — Eliminating the Loading Flash

The classic SPA loading spinner happens because the JS loads, the component mounts, and only then does the fetch fire. With hydration, the cache is pre-populated before the first render using data provided by the server (SSR payload or initial JSON embedded in the page):

```ts
// src/pages/UserPage.tsx
if (serverUserData) {
  queryClient.setQueryData(['users', userId], serverUserData);
}
const { data: user } = useUser(userId); // cache is already warm — no spinner
```

On the backend, a **Spring Data Projection** was added to `UserRepository`. Instead of loading the full `User` entity (including `joinedAt` and any future associations), it fetches only the three fields needed for the initial payload:

```java
// UserRepository.java
@Query("SELECT u.id as id, u.name as name, u.email as email FROM User u WHERE u.id = :id")
UserProjection findProjectedById(@Param("id") Long id);
```

```java
// UserProjection.java
public interface UserProjection {
    Long getId();
    String getName();
    String getEmail();
}
```

Spring Data maps the JPQL result to the interface automatically — no extra DTO class needed.

---

### 3. Optimistic Updates with Rollback

Users hate waiting. If they delete a row, it should disappear instantly. If the server rejects the operation, the row should silently reappear. This is the full battle-tested pattern used for `useDeleteUser` and `useUpdateUser`:

```
onMutate  → cancel in-flight queries (step 1)
          → snapshot the current cache value (step 2)
          → apply the change to the cache immediately (step 3)
onError   → restore the snapshot (step 4, silent rollback)
onSettled → invalidate the query (step 5, re-sync with DB)
```

`onSettled` runs on both success and error, guaranteeing the cache always ends in sync with the database regardless of what happened.

---

### 4. Enterprise-Tuned QueryClient (`src/lib/queryClient.ts`)

Leaving TanStack Query on its defaults means `staleTime: 0` — every component mount triggers a refetch. The right values depend on the domain:

```ts
const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      staleTime: 1000 * 30,           // data is fresh for 30s
      gcTime: 1000 * 60 * 60,         // keep unused cache entries for 1 hour
      retry: (failureCount, error) => {
        if (error?.status === 404) return false; // don't retry Not Found
        return failureCount < 3;
      },
      refetchOnWindowFocus: process.env.NODE_ENV === 'production',
    },
  },
});
```

`staleTime` is the most important knob. A real-time dashboard might set it to `0`. A documentation site might use `1000 * 60 * 60`. The point is to configure it deliberately based on how often the underlying data actually changes.

---

### Files Added / Modified

| File | Change |
|------|--------|
| `frontend/src/lib/queryClient.ts` | New — enterprise-tuned `QueryClient` |
| `frontend/src/hooks/useUsers.ts` | New — `useUsers()` and `useUser(id)` query hooks |
| `frontend/src/hooks/useUserMutations.ts` | New — `useCreateUser`, `useDeleteUser`, `useUpdateUser` with optimistic updates |
| `frontend/src/pages/UserPage.tsx` | New — cache hydration demo component |
| `frontend/src/components/UserList.tsx` | Migrated from `useState`/`useEffect` to TanStack Query hooks |
| `frontend/src/main.tsx` | Added `QueryClientProvider` |
| `backend/.../repositories/UserProjection.java` | New — Spring Data Projection interface |
| `backend/.../repositories/UserRepository.java` | Added `findProjectedById` with `@Query` |
