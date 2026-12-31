# Code-B IMS — Management Information & Invoicing System

Internship portfolio project starter built with React, Spring Boot, Spring Security/JWT, Spring Data JPA and MySQL.

## Included
- Separate React/Vite frontend and Spring Boot backend
- MySQL schema and seed/demo instructions
- JWT-based login, role-aware route protection
- Dashboard summary endpoint
- Client and estimate REST API foundations
- Group management with unique names, chain-aware deactivation and reactivation
- Chain/company management with unique GSTINs, active-group assignment and brand-aware deactivation
- Brand management linked to companies, with company/group filters and subzone-aware deactivation
- Subzone management linked to brands, with brand/company/group filters and soft-deactivation
- Estimate-linked payment recording and invoice generation, including PDF download, optional SMTP email, payment status, invoice search and soft deletion
- Environment-based configuration and deployment files
- Step-by-step setup and deployment guide in `SETUP_GUIDE.pdf`

## Important project status
This repository is a structured, runnable **MVP foundation**. It is not yet a production-ready accounting product. Before using it with real customer/payment data, finish and test email verification/reset delivery, GST calculation rules, payment gateway integration and audit/security review. Payments are manually recorded; no real money is collected. Invoice emails are disabled unless SMTP is explicitly configured.

## Requirements
- JDK 17+
- Maven 3.9+
- Node.js 20+
- MySQL 8+ locally (TiDB Cloud Starter is a MySQL-compatible option for a small free demo)
- Eclipse IDE and VS Code

## Local setup
1. Create a MySQL database named `codeb_ims`.
2. Open `backend` as an **Existing Maven Project** in Eclipse.
3. Copy `backend/.env.example` values into environment variables, or edit `backend/src/main/resources/application.properties` for local development.
4. Run `com.codeb.ims.ImsApplication`.
5. In a terminal, run `cd frontend`, `npm install`, `npm run dev`.
6. Open `http://localhost:5173`.

### Invoice setup
- Fresh databases: create the schema with `database/ims_database.sql`.
- Existing databases created from an earlier version: back up the database, connect to the same database configured by `DB_NAME`, then run `database/invoice_migration.sql` once before starting the updated backend. Hibernate's `ddl-auto=update` can add entity fields, but it does not reliably relax the old required `client_id`/`invoice_id` columns needed for estimate-linked prepayments.
- To enable automatic invoice email, set `MAIL_ENABLED=true`, `MAIL_HOST`, and `MAIL_FROM`. For authenticated SMTP, also set `MAIL_USERNAME` and `MAIL_PASSWORD`; `MAIL_PORT` defaults to `587`, `MAIL_SMTP_AUTH` and `MAIL_SMTP_STARTTLS` default to `true`. With mail disabled, invoices are still generated and the UI states that the email was not sent; delivery can be retried from Manage Invoices after SMTP is configured.
- Record one or more payments against an estimate before generating its invoice. The backend enforces the estimate/invoice balance and transfers the recorded estimate payments to the generated invoice. Invoice numbers are unique system-generated identifiers.

Default demo user is NOT seeded. Register the first user using `/api/auth/register`; the registration endpoint creates a `SALES_PERSON`. Promote the first trusted account to `ADMIN` directly in your local database after registration:
`UPDATE users SET role='ADMIN' WHERE email='your-email@example.com';`
Then sign in again.

## Main API routes
- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/dashboard/summary`
- `GET|POST /api/clients`
- `GET|POST /api/estimates`
- `PUT /api/estimates/{id}` (update hierarchy, service, costs or delivery details)
- `DELETE /api/estimates/{id}` (soft-deactivate)
- `PUT /api/estimates/{id}/status` (activate or deactivate)
- `GET|POST /api/groups`
- `PUT /api/groups/{id}` (update name)
- `DELETE /api/groups/{id}` (soft-deactivate; blocked while linked to a chain)
- `PUT /api/groups/{id}/status` (activate or deactivate)
- `GET|POST /api/chains`
- `PUT /api/chains/{id}` (update company, GSTN or group)
- `DELETE /api/chains/{id}` (soft-deactivate; blocked while linked to a brand)
- `PUT /api/chains/{id}/status` (activate or deactivate)
- `GET|POST /api/brands`
- `PUT /api/brands/{id}` (update brand name or linked company)
- `DELETE /api/brands/{id}` (soft-deactivate; blocked while linked to a subzone)
- `PUT /api/brands/{id}/status` (activate or deactivate)
- `GET|POST /api/subzones`
- `PUT /api/subzones/{id}` (update zone name or linked brand)
- `DELETE /api/subzones/{id}` (soft-deactivate)
- `PUT /api/subzones/{id}/status` (activate or deactivate)
- `POST /api/payments` (record a partial or full payment against one estimate or invoice; overpayment is rejected)
- `GET /api/payments/estimates/{estimateId}`
- `GET /api/invoices` (invoice register; search is performed by the UI)
- `POST /api/invoices/from-estimate/{estimateId}` (generate an invoice after payment)
- `GET /api/invoices/{id}/pdf` (download PDF)
- `POST /api/invoices/{id}/email` (send or retry email delivery)
- `PUT /api/invoices/{id}` (update invoice email only)
- `DELETE /api/invoices/{id}` (soft-deactivate)
- `PUT /api/invoices/{id}/status` (activate or deactivate)
- `GET /api/health`

All protected routes require `Authorization: Bearer <token>`.

## Internship presentation
Explain the system as a sales operations platform: client hierarchy → estimate → invoice → payment status. Demonstrate role-based access and dashboard metrics using sample data only.
