INSERT INTO departments (id, name, description) VALUES
  (1, 'Engineering', 'Builds and maintains internal and customer-facing systems'),
  (2, 'Human Resources', 'Manages employee lifecycle, policies, and hiring'),
  (3, 'Finance', 'Handles payroll, budgeting, and reimbursement workflows');

INSERT INTO employees (
  id, employee_code, first_name, last_name, email, phone, job_title, hire_date,
  employment_status, base_salary, department_id, manager_id
) VALUES
  (1, 'EMP001', 'Priya', 'Raman', 'priya.raman@stackly.com', '9876543210', 'HR Director', '2022-01-10',
   'ACTIVE', 120000.00, 2, NULL),
  (2, 'EMP002', 'Arjun', 'Menon', 'arjun.menon@stackly.com', '9876543211', 'Engineering Manager', '2022-03-15',
   'ACTIVE', 150000.00, 1, NULL),
  (3, 'EMP003', 'Neha', 'Iyer', 'neha.iyer@stackly.com', '9876543212', 'Backend Developer', '2023-07-03',
   'ACTIVE', 90000.00, 1, 2),
  (4, 'EMP004', 'Rahul', 'Shah', 'rahul.shah@stackly.com', '9876543213', 'Accountant', '2023-10-23',
   'ACTIVE', 80000.00, 3, 1);

INSERT INTO leave_requests (
  id, employee_id, start_date, end_date, leave_type, reason, leave_status, applied_on, approved_on, approved_by, comments
) VALUES
  (1, 3, '2026-04-10', '2026-04-11', 'ANNUAL', 'Family event', 'APPROVED', '2026-04-01', '2026-04-02', 'manager',
   'Approved for planned leave'),
  (2, 4, '2026-04-18', '2026-04-18', 'SICK', 'Medical rest', 'PENDING', '2026-04-18', NULL, NULL, NULL);

INSERT INTO attendance (
  id, employee_id, attendance_date, attendance_status, check_in_time, check_out_time, notes
) VALUES
  (1, 3, '2026-04-01', 'PRESENT', '09:10:00', '18:05:00', 'Worked on payroll APIs'),
  (2, 3, '2026-04-02', 'PRESENT', '09:00:00', '17:58:00', 'Completed API documentation'),
  (3, 3, '2026-04-03', 'PRESENT', '09:05:00', '18:10:00', 'Sprint work'),
  (4, 3, '2026-04-04', 'ABSENT', NULL, NULL, 'Personal emergency'),
  (5, 4, '2026-04-01', 'PRESENT', '09:20:00', '18:00:00', 'Month-end closure'),
  (6, 4, '2026-04-02', 'PRESENT', '09:15:00', '18:02:00', 'Invoice reconciliation');

INSERT INTO payroll (
  id, employee_id, payroll_month, payroll_year, working_days, present_days, approved_leave_days, absent_days, base_salary, net_salary, generated_on
) VALUES
  (1, 3, 3, 2026, 22, 20, 1, 1, 90000.00, 85909.09, '2026-03-31');

INSERT INTO employee_history (
  id, employee_id, event_type, description, changed_by, created_at
) VALUES
  (1, 3, 'ONBOARDED', 'Employee record created during onboarding.', 'hr-admin', TIMESTAMP '2023-07-03 09:00:00'),
  (2, 3, 'LEAVE_REQUESTED', 'Leave request submitted for annual leave.', 'employee', TIMESTAMP '2026-04-01 11:00:00'),
  (3, 3, 'PAYROLL_GENERATED', 'Payroll generated for March 2026.', 'hr-admin', TIMESTAMP '2026-03-31 18:30:00');

ALTER TABLE departments ALTER COLUMN id RESTART WITH 10;
ALTER TABLE employees ALTER COLUMN id RESTART WITH 10;
ALTER TABLE leave_requests ALTER COLUMN id RESTART WITH 10;
ALTER TABLE attendance ALTER COLUMN id RESTART WITH 10;
ALTER TABLE payroll ALTER COLUMN id RESTART WITH 10;
ALTER TABLE employee_history ALTER COLUMN id RESTART WITH 10;
