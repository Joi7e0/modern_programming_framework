-- Lab 11: what is stored in the Render PostgreSQL (passwords are not selected)
\pset footer off
SELECT current_database() AS database, current_user AS db_user, split_part(version(), ',', 1) AS server;
SELECT installed_rank, version, description, success, installed_on
FROM flyway_schema_history ORDER BY installed_rank;
SELECT id, username, role FROM users ORDER BY id;
SELECT count(*) AS books FROM books;
SELECT id, title, author, pub_year FROM books ORDER BY id DESC LIMIT 5;
SELECT c.id, b.title AS book, u.username AS author, c.text, c.created_at
FROM comments c JOIN books b ON b.id = c.book_id JOIN users u ON u.id = c.user_id
ORDER BY c.id DESC LIMIT 5;
