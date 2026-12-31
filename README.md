# Meal Management System

## Project Overview
Meal Management System is a backend application built with Spring Boot and PostgreSQL.
It manages meal groups, members, monthly periods, deposits, bazar expenses, meal logs and member balances.
The goal is to make monthly meal management and financial tracking simple and reliable.

## Technology Stack
- Java
- Spring Boot
- Spring Data JPA
- PostgreSQL
- Maven
- Postman
- Git and GitHub

## Current Project Status
The main backend modules, repositories, DTOs, services and REST controllers have been implemented.
The following controllers are completed and their endpoints have passed Postman testing:
- MealGroupController
- MemberController
- PeriodController
- DepositController
- BazarExpenseController
- MealLogController
- PeriodSummaryController
The existing business logic and financial calculations are implemented in the service layer.

## Current Development Focus
The next target is improving period summary and member balance management.
A new PeriodSummary entity will be introduced to save each member's financial summary, when a period is closed.
The planned balance calculation is:
``Closing Balance = Opening Balance + Deposits - Meal Cost``
``Remaining Balance = Closing Balance - Settlement Amount``
The manager will be able to record a settlement once per member per period or carry the remaining balance
into the next active period.
Positive and negative balances will both be supported.
Historical period summaries will remain available.

## Upcoming Tasks
1. Create PeriodSummary entity and repository. (Done)
2. Update summary DTOs. (Done)
3. Save final member summaries when a period is closed. (Done)
4. Implement the manual settlement endpoint. (Done)
5. Implement the carry-forward endpoint. (Done)
6. Update summary calculations to include opening and remaining balances. (Done)
7. Improve period activation and closure rules. (Not important now)
8. Test the complete monthly workflow using Postman. (in progress)

## Remaining Development
After completing the period summary improvements:
- Unit and integration testing. (in progress)
- Spring Security authentication and authorization.
- API documentation using OpenAPI/Swagger.
- Production configuration and environment management.
- Database migration management.
- Logging and error-handling improvements.
- Deployment preparation.

## Development and Tracking Approach
Development is carried out one task at a time.
Each task will be implemented, tested and committed before moving to the next one.
This README is the project's progress tracker and will be updated after each completed task
to reflect the current status and remaining work.