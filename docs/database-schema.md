# Database Schema and ER Diagram

## Core Tables

- `departments`
- `employees`
- `leave_requests`
- `attendance`
- `payroll`
- `employee_history`

## Relationships

- One department has many employees.
- One employee can manage many employees.
- One employee has many leave requests.
- One employee has many attendance entries.
- One employee has many payroll records.
- One employee has many history log entries.

## ER Diagram

```mermaid
erDiagram
    DEPARTMENTS ||--o{ EMPLOYEES : contains
    EMPLOYEES ||--o{ EMPLOYEES : manages
    EMPLOYEES ||--o{ LEAVE_REQUESTS : submits
    EMPLOYEES ||--o{ ATTENDANCE : records
    EMPLOYEES ||--o{ PAYROLL : receives
    EMPLOYEES ||--o{ EMPLOYEE_HISTORY : logs

    DEPARTMENTS {
        bigint id PK
        varchar name UK
        varchar description
    }

    EMPLOYEES {
        bigint id PK
        varchar employee_code UK
        varchar first_name
        varchar last_name
        varchar email UK
        varchar phone
        varchar job_title
        date hire_date
        varchar employment_status
        decimal base_salary
        bigint department_id FK
        bigint manager_id FK
    }

    LEAVE_REQUESTS {
        bigint id PK
        bigint employee_id FK
        date start_date
        date end_date
        varchar leave_type
        varchar reason
        varchar leave_status
        date applied_on
        date approved_on
        varchar approved_by
        varchar comments
    }

    ATTENDANCE {
        bigint id PK
        bigint employee_id FK
        date attendance_date
        varchar attendance_status
        time check_in_time
        time check_out_time
        varchar notes
    }

    PAYROLL {
        bigint id PK
        bigint employee_id FK
        int payroll_month
        int payroll_year
        int working_days
        int present_days
        int approved_leave_days
        int absent_days
        decimal base_salary
        decimal net_salary
        date generated_on
    }

    EMPLOYEE_HISTORY {
        bigint id PK
        bigint employee_id FK
        varchar event_type
        varchar description
        varchar changed_by
        timestamp created_at
    }
```

## Schema Notes

- `employees.employee_code` and `employees.email` are unique to prevent duplicate employee records.
- `attendance` keeps one row per employee per date.
- `payroll` keeps one row per employee per month and year.
- `employee_history` is append-only so lifecycle events remain auditable.
