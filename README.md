# Hospital Appointment Management System

A console-based Java application for managing hospital doctors, patients, appointments, cancellations, and summary/asynchronous reports.

## Features

- **Doctor & Patient Lookup**
  - View all doctors, filter doctors with fees above `600`, and sort doctors by consultation fee.
  - Search doctors by specialization (case-insensitive).
  - Search patients by ID.
- **Appointment Management**
  - Book appointments with date (`yyyy-MM-dd`) and time (`HH:mm`) validation and double-booking checks for active (`BOOKED`) slots.
  - Display all appointments, search appointments by ID, cancel appointments, and list today's appointments.
- **Reporting**
  - Generate a hospital report showing total, booked, and cancelled appointments, total revenue (`Rs.`), and booked appointment counts per doctor.
  - Generate an asynchronous report using `ExecutorService`, `Callable`, and `Future` to calculate booked appointment counts and total revenue concurrently.

## Tech Stack

- **Language:** Java (Java 16+ recommended for `record` types and switch expressions)
- **Key APIs:** `java.time` (`LocalDate`, `LocalTime`), `java.util.stream`, `java.util.Optional`, `java.util.concurrent` (`ExecutorService`, `Callable`, `Future`)

