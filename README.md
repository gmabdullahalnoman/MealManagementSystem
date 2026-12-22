# Meal Management System

## Project Overview

Meal Management System is a backend application built with Spring Boot and PostgreSQL. It is designed to manage shared meal groups, members, monthly periods, deposits, bazar expenses, meal logs and member balance summaries.
The system helps manage monthly meal operations and calculate each member's financial position based on deposits and meal consumption.

## Technology Stack

- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Bean Validation
- Maven
- Git and GitHub
- Postman

## Current Project Structure

The application follows a layered architecture:

- Entity Layer: Database entities and relationships.
- Repository Layer: Database operations and queries.
- DTO Layer: Request and response data transfer objects.
- Service Layer: Business logic and calculations.
- Controller Layer: REST API endpoints.
- Exception Handling: Centralized exception handling using custom exceptions and GlobalExceptionHandler.

## Implemented Modules

The following entities and repositories have been implemented:

- MealGroup
- Member
- Period
- Deposit
- BazarExpense
- MealLog
Request and response DTOs, validation rules, repository queries and service-layer business logic have also been implemented.

The following services are available:

- MealGroupService
- MemberService
- PeriodService
- DepositService
- BazarExpenseService
- MealLogService
- PeriodSummaryService
Financial calculations use BigDecimal with RoundingMode.HALF_UP.

## REST Controllers and API Testing

The following REST controllers have been implemented:

- MealGroupController
- MemberController
- PeriodController
- DepositController
- BazarExpenseController
- MealLogController
- PeriodSummaryController

All currently implemented controller endpoints have been tested successfully using Postman.
The tested endpoints cover the main CRUD operations, period management, member management, deposits, expenses, meal logs and period summary retrieval.

## Period Summary and Balance Management

The current PeriodSummaryService calculates member balances using deposit and meal-cost information.
The planned improvement is to introduce a persistent PeriodSummary entity to maintain each member's financial summary for every period.
The intended balance calculation will be:
`Closing Balance = Opening Balance + Total Deposits - Meal Cost`

`Remaining Balance = Closing Balance - Settlement Amount`
Positive balances represent money owed to a member, while negative balances represent money owed by a member.

## Planned Financial Workflow

When a period is closed, the system will calculate and save the final summary for every member.
After closing a period, the manager will have two ways to handle outstanding balances.
1. Manual Settlement
The manager can record the settlement amount against each member. Each member's settlement record can only be submitted once per period. Partial or full settlement will be supported through the recorded amount.
2. Balance Carry-Forward
The manager can carry remaining positive or negative balances into the next active period within the same meal group.
The system will calculate the remaining balances automatically and use them as opening balances in the next period.
If all member balances are zero, the system will indicate that there is nothing to carry forward.
The historical summary of a completed period will remain available.

## Planned Implementation Tasks

- Create the PeriodSummary entity and repository.
- Update the summary request and response DTOs.
- Extend PeriodSummaryService to save final period summaries.
- Add the manual settlement endpoint.
- Add the balance carry-forward endpoint.
- Update period activation and closure rules.
- Update summary calculations to include opening and remaining balances.
- Test the complete monthly workflow using Postman.

## Remaining Development Work

After the period summary improvements:

- Unit and integration testing.
- Spring Security authentication and authorization.
- Group-level role management.
- OpenAPI/Swagger API documentation.
- Production configuration and environment variables.
- Database schema migrations.
- CORS configuration.
- Structured logging.
- Containerization and deployment preparation.

## Development Approach

Development is being carried out incrementally.
Each task is implemented and tested before moving to the next task. Postman is used for API testing, and completed tasks are committed and pushed to Git.
The main priority is to maintain correct business logic, reliable financial calculations and consistent historical records.