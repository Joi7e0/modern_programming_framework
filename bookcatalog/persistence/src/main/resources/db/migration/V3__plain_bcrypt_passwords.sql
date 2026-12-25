-- Лаба 9: Spring Security перевіряє паролі через BCryptPasswordEncoder, який чекає хеш без префікса {bcrypt}.
-- Прибираємо префікс у тестових користувачів з V2 (пароль лишається той самий: "password").
UPDATE users
SET password = SUBSTRING(password, 9)
WHERE password LIKE '{bcrypt}%';
