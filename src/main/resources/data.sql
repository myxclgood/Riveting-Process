-- Sample Process Cards
INSERT INTO process_card (name, description, status, version, owner, created_date, updated_date, start_date, end_date, approval_state) VALUES
('Manufacturing Process A', 'Main manufacturing process for Product A', 'ACTIVE', '1.0', 'john.doe', '2024-01-01 10:00:00', '2024-01-15 10:00:00', '2024-01-01 10:00:00', '2024-12-31 23:59:59', 'APPROVED'),
('Manufacturing Process B', 'Secondary manufacturing process for Product B', 'DRAFT', '0.5', 'jane.smith', '2024-02-01 10:00:00', '2024-02-10 10:00:00', '2024-03-01 10:00:00', '2024-12-31 23:59:59', 'PENDING'),
('Quality Control Process', 'Quality control and inspection process', 'ACTIVE', '2.1', 'john.doe', '2024-01-15 10:00:00', '2024-03-01 10:00:00', '2024-01-15 10:00:00', '2024-12-31 23:59:59', 'APPROVED'),
('Assembly Process C', 'Assembly line process for Product C', 'INACTIVE', '1.5', 'bob.johnson', '2023-12-01 10:00:00', '2023-12-15 10:00:00', '2023-12-01 10:00:00', '2024-06-30 23:59:59', 'REJECTED'),
('Testing Process D', 'Testing and validation process', 'ACTIVE', '1.2', 'jane.smith', '2024-02-15 10:00:00', '2024-03-10 10:00:00', '2024-02-15 10:00:00', '2024-12-31 23:59:59', 'APPROVED');

-- Sample Documents
INSERT INTO document (title, content, document_type, status, version, owner, created_date, updated_date, file_path) VALUES
('Design Specification A', 'Detailed design specification for Product A', 'SPECIFICATION', 'PUBLISHED', '1.0', 'john.doe', '2024-01-05 10:00:00', '2024-01-20 10:00:00', '/docs/design-spec-a.pdf'),
('User Manual B', 'User manual for Product B operations', 'MANUAL', 'DRAFT', '0.8', 'jane.smith', '2024-02-05 10:00:00', '2024-02-15 10:00:00', '/docs/user-manual-b.pdf'),
('Technical Report C', 'Technical analysis report', 'REPORT', 'PUBLISHED', '2.0', 'john.doe', '2024-01-10 10:00:00', '2024-02-25 10:00:00', '/docs/tech-report-c.pdf'),
('Standard Operating Procedure', 'SOP for manufacturing', 'SOP', 'ARCHIVED', '3.1', 'bob.johnson', '2023-11-01 10:00:00', '2023-12-01 10:00:00', '/docs/sop-manufacturing.pdf'),
('Safety Guidelines', 'Safety guidelines for operations', 'GUIDELINE', 'PUBLISHED', '1.5', 'jane.smith', '2024-02-20 10:00:00', '2024-03-05 10:00:00', '/docs/safety-guidelines.pdf');

-- Sample ITP Plans
INSERT INTO itp_plan (plan_name, description, status, version, owner, created_date, updated_date, inspection_date, test_type) VALUES
('ITP for Product A', 'Inspection and Test Plan for Product A', 'APPROVED', '1.0', 'john.doe', '2024-01-08 10:00:00', '2024-01-25 10:00:00', '2024-02-01 10:00:00', 'FUNCTIONAL'),
('ITP for Product B', 'Inspection and Test Plan for Product B', 'DRAFT', '0.9', 'jane.smith', '2024-02-08 10:00:00', '2024-02-18 10:00:00', '2024-03-15 10:00:00', 'INTEGRATION'),
('Quality Inspection Plan', 'Quality inspection plan for all products', 'APPROVED', '2.0', 'john.doe', '2024-01-12 10:00:00', '2024-02-28 10:00:00', '2024-03-01 10:00:00', 'QUALITY'),
('Safety Test Plan', 'Safety testing plan', 'IN_REVIEW', '1.3', 'bob.johnson', '2024-01-20 10:00:00', '2024-02-05 10:00:00', '2024-02-20 10:00:00', 'SAFETY'),
('Performance Test Plan', 'Performance testing plan', 'APPROVED', '1.1', 'jane.smith', '2024-02-25 10:00:00', '2024-03-12 10:00:00', '2024-03-20 10:00:00', 'PERFORMANCE');
