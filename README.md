# Meal & Expense Ledger Backend

Spring Boot and PostgreSQL backend service for managing shared meal groups, members, billing periods, deposits, bazar expenses, meal logs, and period balance summaries.

## Tech Stack

- **Language & Framework:** Java, Spring Boot, Spring Data JPA, Bean Validation
- **Database:** PostgreSQL
- **Build & Tooling:** Maven, Git, Postman

## Project Status & Roadmap

### Completed
- **Data Model (6 Tables):** `MealGroup`, `Member`, `Period`, `Deposit`, `BazarExpense`, and `MealLog` entities with relational mappings.
- **Repositories:** Spring Data JPA repositories with group/period/member filters and aggregate sum queries.
- **DTOs & Validation:** Request/Response DTOs, balance/summary DTOs (`MemberBalanceResponse`, `PeriodSummaryResponse`), and validation annotations.
- **Exception Handling:** Custom domain exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `BusinessRuleException`, `BadRequestException`) and `GlobalExceptionHandler`.
- **Service Layer:** `MealGroupService`, `MemberService`, `PeriodService`, `DepositService`, `BazarExpenseService`, `MealLogService`, and `PeriodSummaryService` (`BigDecimal` with `RoundingMode.HALF_UP`).

### Remaining for Production
- [ ] **REST Controllers:** `@RestController` endpoints with `@Valid` for all resources and period summaries.
- [ ] **Service & Handler Fixes:**
    - Fix `MealLogService.checkDuplicateMealLogExcludingId` to exclude the current record ID (`!log.getId().equals(id)`).
    - Unify period status casing (`active` vs `ACTIVE`) and `Optional<Period>` repository return type in `PeriodService`.
    - Add `updatedAt` mapping in `MemberService` and a fallback `Exception.class` handler in `GlobalExceptionHandler`.
- [ ] **Security & Authorization:** Spring Security authentication and group role checks (`ADMIN` vs `MEMBER`).
- [ ] **Testing & API Docs:** Unit/integration tests (especially `PeriodSummaryService`), Postman collection, and OpenAPI/Swagger docs.
- [ ] **Production Hardening:** Externalized env config (`application-prod.yml`), schema migrations, CORS policy, structured logging, and containerization.