# Event Management System

Spring Boot + Hibernate/JPA + MySQL + Thymeleaf application for planning and running events:
venue booking, guest management, catering and event scheduling.

## Features
- Three roles: **ADMIN**, **ORGANIZER**, **CLIENT** (form login, BCrypt passwords, CSRF protection)
- **Venue booking** with double-booking detection and capacity checks
- **Event lifecycle**: Requested -> Confirmed -> Completed (or Cancelled), payment tracking, organizer assignment
- **Guest management**: guest list, RSVP status, plus-ones, meal preference, check-in, CSV export,
  headcount versus venue capacity, and a **public RSVP link** (no login) for each confirmed event
- **Catering**: admin-managed packages, per-event orders, automatic cost calculation
- **Event schedule** (agenda) validated to fall inside the event time
- **Automatic pricing**: venue price per started day + catering
- **Dashboard** and **reports** (status, type, venue utilisation, revenue) with CSV download
- Admin screens for venues, catering packages and users

## Roles
| Role | Can do |
|---|---|
| Client | Request and edit own events (while requested), manage guests, catering and agenda, cancel own events |
| Organizer | See unassigned and own events, confirm/complete, mark paid, check guests in, reports |
| Admin | Everything, plus venues, catering packages, users, organizer assignment, delete events |

## Data model (8 tables)
users, venues, events, guests, catering_packages, event_catering, schedule_items

## Run
1. Install JDK 17+ and MySQL.
2. Put your MySQL password in `src/main/resources/application.properties` (copy from `application.properties.example`).
3. `./mvnw spring-boot:run` and open http://localhost:8082 (the database `event_db` is created automatically).

Demo logins: `admin / admin123`, `organizer1 / org123`, `client1 / client123`.

## Tests
`./mvnw test`

## Future work
Online payments, email delivery of invitations, calendar view, file uploads for contracts and floor plans.
