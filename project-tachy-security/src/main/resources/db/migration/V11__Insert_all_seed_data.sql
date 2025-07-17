-- V11__Insert_all_seed_data.sql

-- This script runs after all schema changes and user password updates.

-- Reset sequences to ensure consistent IDs for seed data
ALTER SEQUENCE users_id_seq RESTART WITH 3;
ALTER SEQUENCE agents_id_seq RESTART WITH 3;
ALTER SEQUENCE conversations_id_seq RESTART WITH 2;
ALTER SEQUENCE messages_id_seq RESTART WITH 4;
ALTER SEQUENCE data_sources_id_seq RESTART WITH 2;
ALTER SEQUENCE report_tasks_id_seq RESTART WITH 21;


-- Insert a default user, who will own all the seed data.
-- Note: The password for 'default@example.com' is 'password', which is set and hashed in V6.
-- We only need to ensure the user exists.
INSERT INTO users (id, name, email, password_hash) VALUES (1, 'Default User', 'default@example.com', 'to-be-updated-by-V6')
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, email = EXCLUDED.email;

-- Insert Agents
INSERT INTO agents (id, name, description, compatible_sources) VALUES
(1, 'Data Analyst', 'An agent specialized in analyzing structured data.', ARRAY['CSV', 'PostgreSQL']),
(2, 'Creative Writer', 'An agent that helps with creative writing tasks.', NULL)
ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description;

-- Insert a sample data source for the default user
INSERT INTO data_sources (id, user_id, name, type, status, description) VALUES
(1, 1, 'Q1 Sales Data', 'CSV', 'Active', 'First quarter sales data for 2024.')

ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, status = EXCLUDED.status;

-- Insert a sample conversation
INSERT INTO conversations (id, user_id, agent_id, title) VALUES
(1, 1, 1, 'Initial analysis of sales data')
ON CONFLICT (id) DO UPDATE SET title = EXCLUDED.title;

-- Insert sample messages
INSERT INTO messages (id, conversation_id, sender_type, content) VALUES
(1, 1, 'user', 'Hi, can you help me analyze my sales data for Q1?'),
(2, 1, 'agent', 'Of course! Please upload your data source.'),
(3, 1, 'user', 'I have uploaded a CSV file named `q1_sales.csv`.')
ON CONFLICT (id) DO NOTHING;

-- Insert 20 sample report tasks, all linked to user_id=1 and data_source_id=1
INSERT INTO report_tasks (user_id, data_source_id, name, status, report_content, duration_ms, created_at, completed_at) VALUES
(1, 1, 'Monthly Sales Summary - Jan', 'Completed', '# January Sales Report\n\n- Total Sales: $120,000\n- Top Product: Widget A', 45000, NOW() - interval '50 days', NOW() - interval '49 days'),
(1, 1, 'Customer Churn Analysis - Q1', 'Completed', '# Q1 Customer Churn\n\n- Churn Rate: 5%\n- Key Reason: Pricing', 120000, NOW() - interval '45 days', NOW() - interval '44 days'),
(1, 1, 'Website Traffic Review - Week 10', 'Processing', '# Traffic Review in Progress\n\nAnalyzing data from Google Analytics...', 90000, NOW() - interval '40 days', NULL),
(1, 1, 'Marketing Campaign ROI - Feb', 'Failed', '# Campaign ROI Failed\n\nError: Could not connect to ad platform API.', 30000, NOW() - interval '35 days', NOW() - interval '35 days'),
(1, 1, 'Inventory Stock Levels', 'Pending', NULL, NULL, NOW() - interval '30 days', NULL),
(1, 1, 'Q2 Financial Forecast', 'Completed', '# Q2 Forecast\n\n- Revenue: $500,000\n- Growth: 15%', 180000, NOW() - interval '28 days', NOW() - interval '27 days'),
(1, 1, 'Social Media Engagement Report', 'Completed', '## Social Media Stats\n\n- Likes: 10k\n- Shares: 2.5k', 60000, NOW() - interval '25 days', NOW() - interval '25 days'),
(1, 1, 'Employee Performance Metrics', 'Processing', 'Compiling HR data, please wait.', NULL, NOW() - interval '22 days', NULL),
(1, 1, 'Product Feedback Aggregation', 'Completed', '### Top Feedback\n\n1. "Love the new feature!"\n2. "Needs dark mode."', 75000, NOW() - interval '20 days', NOW() - interval '19 days'),
(1, 1, 'IT Security Audit', 'Failed', 'Audit failed due to permission issues on server logs.', 240000, NOW() - interval '18 days', NOW() - interval '18 days'),
(1, 1, 'A/B Test Results - New Homepage', 'Pending', NULL, NULL, NOW() - interval '15 days', NULL),
(1, 1, 'Competitor Analysis - March', 'Completed', '## Competitor X Analysis\n\nThey launched a new product line.', 95000, NOW() - interval '14 days', NOW() - interval '13 days'),
(1, 1, 'Logistics & Shipping Cost Report', 'Completed', 'Shipping costs increased by 8% this month.', 55000, NOW() - interval '12 days', NOW() - interval '11 days'),
(1, 1, 'API Performance Monitoring', 'Processing', 'Analyzing API latency and error rates.', NULL, NOW() - interval '10 days', NULL),
(1, 1, 'Server Utilization Report', 'Completed', 'CPU usage is stable at 65% average.', 40000, NOW() - interval '8 days', NOW() - interval '8 days'),
(1, 1, 'User Onboarding Funnel Analysis', 'Pending', NULL, NULL, NOW() - interval '6 days', NULL),
(1, 1, 'Weekly Bug Report Summary', 'Completed', '### Bugs Fixed: 12\n\n- Critical: 2\n- Major: 5\n- Minor: 5', 35000, NOW() - interval '4 days', NOW() - interval '3 days'),
(1, 1, 'Content Marketing Performance', 'Failed', 'Data source CSV is corrupted.', 15000, NOW() - interval '2 days', NOW() - interval '2 days'),
(1, 1, 'Real-time Analytics Dashboard Check', 'Processing', 'Verifying data integrity...', NULL, NOW() - interval '1 day', NULL),
(1, 1, 'Daily System Health Check', 'Completed', 'All systems are operational.', 5000, NOW(), NOW()); 