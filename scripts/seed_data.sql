-- =============================================================================
-- MK1 Seed Data  (reference date: 2026-04-24, Friday)
-- 5 users · 10 goals · 19 objectives · ~110 registros
-- All passwords: "password"
-- Run: mysql -u <user> -p <db> < scripts/seed_data.sql
-- =============================================================================
START TRANSACTION;

-- ---------------------------------------------------------------------------
-- Role
-- ---------------------------------------------------------------------------
INSERT INTO roles (nombre)
SELECT 'ROLE_USER' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre = 'ROLE_USER');

SET @role_id = (SELECT id FROM roles WHERE nombre = 'ROLE_USER' LIMIT 1);

-- ---------------------------------------------------------------------------
-- Users  (plain-text passwords are in seed_credentials.txt)
-- All hashes correspond to the plain-text password: "password"
-- ---------------------------------------------------------------------------
INSERT INTO usuarios (username, pwd, email, nombre)
SELECT 'alex_morgan','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','alex_morgan@mk1.app','Alex Morgan'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'alex_morgan');
SET @u1 = (SELECT id FROM usuarios WHERE username = 'alex_morgan' LIMIT 1);
INSERT INTO usuario_roles (usuario_id, rol_id) SELECT @u1, @role_id FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u1 AND rol_id = @role_id);

INSERT INTO usuarios (username, pwd, email, nombre)
SELECT 'sam_rivers','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','sam_rivers@mk1.app','Sam Rivers'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'sam_rivers');
SET @u2 = (SELECT id FROM usuarios WHERE username = 'sam_rivers' LIMIT 1);
INSERT INTO usuario_roles (usuario_id, rol_id) SELECT @u2, @role_id FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u2 AND rol_id = @role_id);

INSERT INTO usuarios (username, pwd, email, nombre)
SELECT 'jamie_cole','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','jamie_cole@mk1.app','Jamie Cole'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'jamie_cole');
SET @u3 = (SELECT id FROM usuarios WHERE username = 'jamie_cole' LIMIT 1);
INSERT INTO usuario_roles (usuario_id, rol_id) SELECT @u3, @role_id FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u3 AND rol_id = @role_id);

INSERT INTO usuarios (username, pwd, email, nombre)
SELECT 'riley_cross','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','riley_cross@mk1.app','Riley Cross'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'riley_cross');
SET @u4 = (SELECT id FROM usuarios WHERE username = 'riley_cross' LIMIT 1);
INSERT INTO usuario_roles (usuario_id, rol_id) SELECT @u4, @role_id FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u4 AND rol_id = @role_id);

INSERT INTO usuarios (username, pwd, email, nombre)
SELECT 'casey_hill','$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG','casey_hill@mk1.app','Casey Hill'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = 'casey_hill');
SET @u5 = (SELECT id FROM usuarios WHERE username = 'casey_hill' LIMIT 1);
INSERT INTO usuario_roles (usuario_id, rol_id) SELECT @u5, @role_id FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u5 AND rol_id = @role_id);

-- ---------------------------------------------------------------------------
-- Goals (metas)
--
-- Streak semantics (StreakService):
--   streak increments when a registro is submitted and ALL objectives for
--   the meta have deadline > startOfDay(today+1).
--   deadline = startOfDay(D+1)  →  objective is due on day D.
--   Overdue = deadline ≤ startOfDay(today)  →  streak resets on next submit.
-- ---------------------------------------------------------------------------

-- alex_morgan: Morning Fitness  – streak 7, consecutive Apr 17–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Morning Fitness', @u1, 7, '2026-04-23 00:00:00');
SET @m1 = LAST_INSERT_ID();

-- alex_morgan: Weekly Review  – streak 3 (three Sundays: Apr 5, Apr 12, Apr 19)
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Weekly Review', @u1, 3, '2026-04-19 00:00:00');
SET @m2 = LAST_INSERT_ID();

-- sam_rivers: Hydration  – streak 14, Apr 10–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Hydration', @u2, 14, '2026-04-23 00:00:00');
SET @m3 = LAST_INSERT_ID();

-- sam_rivers: Strength Training  – streak 4, Apr 20–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Strength Training', @u2, 4, '2026-04-23 00:00:00');
SET @m4 = LAST_INSERT_ID();

-- jamie_cole: Reading Habit  – streak 6, Apr 17–Apr 23 (weekday O8 + Sunday O9)
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Reading Habit', @u3, 6, '2026-04-23 00:00:00');
SET @m5 = LAST_INSERT_ID();

-- jamie_cole: Mindfulness  – streak 0 (broken: last logged Apr 13, missed Apr 14+)
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Mindfulness', @u3, 0, '2026-04-13 00:00:00');
SET @m6 = LAST_INSERT_ID();

-- riley_cross: Language Learning  – streak 10, Apr 14–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Language Learning', @u4, 10, '2026-04-23 00:00:00');
SET @m7 = LAST_INSERT_ID();

-- riley_cross: Coding Practice  – streak 5, Apr 17–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Coding Practice', @u4, 5, '2026-04-23 00:00:00');
SET @m8 = LAST_INSERT_ID();

-- casey_hill: Healthy Eating  – streak 3 (Apr 20–Apr 22); Apr 23 missed → OVERDUE
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Healthy Eating', @u5, 3, '2026-04-22 00:00:00');
SET @m9 = LAST_INSERT_ID();

-- casey_hill: Sleep Schedule  – streak 9, Apr 15–Apr 23
INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day)
VALUES ('Sleep Schedule', @u5, 9, '2026-04-23 00:00:00');
SET @m10 = LAST_INSERT_ID();

-- ---------------------------------------------------------------------------
-- Objectives (objetivos)
--
-- dayMask bit encoding:  bit0=Mon  bit1=Tue  bit2=Wed  bit3=Thu  bit4=Fri  bit5=Sat  bit6=Sun
--   127 = every day          (all bits)
--    31 = Mon–Fri             (bits 0–4)
--    21 = Mon / Wed / Fri    (bits 0,2,4)
--    10 = Tue / Thu          (bits 1,3)
--    64 = Sunday only        (bit 6)
--
-- deadline = startOfDay(D+1) means the objective is due on day D.
--   '2026-04-25 00:00:00'  →  due today Fri Apr 24 (pending)
--   '2026-04-27 00:00:00'  →  due Sun Apr 26 (future)
--   '2026-04-29 00:00:00'  →  due Tue Apr 28 (future)
--   '2026-04-24 00:00:00'  →  due Thu Apr 23 → OVERDUE today
--   '2026-04-15 00:00:00'  →  due Tue Apr 14 → OVERDUE (broken streak)
-- ---------------------------------------------------------------------------

-- ── alex_morgan · Morning Fitness (m1) ──────────────────────────────────────

-- O1: Daily Run – every day; last done Thu Apr 23, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Daily Run', @m1, 5.0, 'km', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o1 = LAST_INSERT_ID();

-- O2: Morning Pushups – Mon–Fri; last done Thu Apr 23, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Morning Pushups', @m1, 40.0, 'reps', 'DAILY_QUOTA', 31, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o2 = LAST_INSERT_ID();

-- ── alex_morgan · Weekly Review (m2) ────────────────────────────────────────

-- O3: Journal & Reflection – Sundays; last done Sun Apr 19, next due Sun Apr 26
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Journal & Reflection', @m2, 1.0, 'hours', 'DAILY_QUOTA', 64, 1, '2026-04-01 00:00:00', '2026-04-27 00:00:00');
SET @o3 = LAST_INSERT_ID();

-- ── sam_rivers · Hydration (m3) ─────────────────────────────────────────────

-- O4: Water intake – every day; last done Thu Apr 23, pending today
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Water intake', @m3, 2.0, 'liters', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o4 = LAST_INSERT_ID();

-- ── sam_rivers · Strength Training (m4) ─────────────────────────────────────

-- O5: Barbell Squats – Mon/Wed/Fri; last done Wed Apr 22, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Barbell Squats', @m4, 60.0, 'kg', 'DAILY_QUOTA', 21, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o5 = LAST_INSERT_ID();

-- O6: Pull-ups – Tue/Thu; last done Thu Apr 23, next due Tue Apr 28
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Pull-ups', @m4, 25.0, 'reps', 'DAILY_QUOTA', 10, 1, '2026-04-01 00:00:00', '2026-04-29 00:00:00');
SET @o6 = LAST_INSERT_ID();

-- O7: Shoulder Press – Mon/Wed/Fri; last done Wed Apr 22, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Shoulder Press', @m4, 40.0, 'kg', 'DAILY_QUOTA', 21, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o7 = LAST_INSERT_ID();

-- ── jamie_cole · Reading Habit (m5) ─────────────────────────────────────────

-- O8: Read 20 pages – Mon–Fri; last done Thu Apr 23, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Read 20 pages', @m5, 20.0, 'pages', 'DAILY_QUOTA', 31, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o8 = LAST_INSERT_ID();

-- O9: Weekend Long Read – Sundays; last done Sun Apr 19, next due Sun Apr 26
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Weekend Long Read', @m5, 50.0, 'pages', 'DAILY_QUOTA', 64, 1, '2026-04-01 00:00:00', '2026-04-27 00:00:00');
SET @o9 = LAST_INSERT_ID();

-- ── jamie_cole · Mindfulness (m6) ───────────────────────────────────────────

-- O10: Morning Meditation – every day; last done Mon Apr 13 → OVERDUE (deadline Apr 14)
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Morning Meditation', @m6, 10.0, 'minutes', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-15 00:00:00');
SET @o10 = LAST_INSERT_ID();

-- ── riley_cross · Language Learning (m7) ────────────────────────────────────

-- O11: Duolingo – every day; last done Thu Apr 23, pending today
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Duolingo', @m7, 15.0, 'minutes', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o11 = LAST_INSERT_ID();

-- O12: Vocabulary Cards – Mon/Wed/Fri; last done Wed Apr 22, pending today Fri Apr 24
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Vocabulary Cards', @m7, 20.0, 'words', 'DAILY_QUOTA', 21, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o12 = LAST_INSERT_ID();

-- O13: Grammar Exercises – Tue/Thu; last done Thu Apr 23, next due Tue Apr 28
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Grammar Exercises', @m7, 30.0, 'minutes', 'DAILY_QUOTA', 10, 1, '2026-04-01 00:00:00', '2026-04-29 00:00:00');
SET @o13 = LAST_INSERT_ID();

-- ── riley_cross · Coding Practice (m8) ──────────────────────────────────────

-- O14: LeetCode – Mon–Fri; last done Thu Apr 23, pending today
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('LeetCode', @m8, 1.0, 'problems', 'DAILY_QUOTA', 31, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o14 = LAST_INSERT_ID();

-- O15: Side Project – Tue/Thu; last done Thu Apr 23, next due Tue Apr 28
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Side Project', @m8, 1.0, 'hours', 'DAILY_QUOTA', 10, 1, '2026-04-01 00:00:00', '2026-04-29 00:00:00');
SET @o15 = LAST_INSERT_ID();

-- ── casey_hill · Healthy Eating (m9) ────────────────────────────────────────

-- O16: 5 servings veggies – every day; done Wed Apr 22, Thu Apr 23 missed → OVERDUE
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('5 servings veggies', @m9, 5.0, 'servings', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-24 00:00:00');
SET @o16 = LAST_INSERT_ID();

-- O17: No junk food – every day; done Wed Apr 22, Apr 23 missed → OVERDUE
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('No junk food', @m9, 1.0, 'check', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-24 00:00:00');
SET @o17 = LAST_INSERT_ID();

-- O18: Meal prep – Sundays; last done Sun Apr 19, next due Sun Apr 26
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('Meal prep', @m9, 1.0, 'sessions', 'DAILY_QUOTA', 64, 1, '2026-04-01 00:00:00', '2026-04-27 00:00:00');
SET @o18 = LAST_INSERT_ID();

-- ── casey_hill · Sleep Schedule (m10) ───────────────────────────────────────

-- O19: In bed by 11pm – every day; last done Thu Apr 23, pending today
INSERT INTO objetivos (nombre, meta_id, target_value, unit, type, day_mask, week_rep, start_date, streak_deadline)
VALUES ('In bed by 11pm', @m10, 1.0, 'sessions', 'DAILY_QUOTA', 127, 1, '2026-04-01 00:00:00', '2026-04-25 00:00:00');
SET @o19 = LAST_INSERT_ID();

-- ---------------------------------------------------------------------------
-- Registros
-- All quantities meet or exceed targetValue.
-- Dates are within the streak window or provide plausible history.
-- ---------------------------------------------------------------------------

-- ── O1: Daily Run (5.0 km, every day) ───────────────────────────────────────
-- Streak window: Fri Apr 17 → Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-17 07:20:00', 5.3);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-18 07:35:00', 5.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-19 07:45:00', 6.1);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-20 07:10:00', 5.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-21 07:25:00', 5.2);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-22 07:15:00', 5.8);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o1, '2026-04-23 07:20:00', 5.0);

-- ── O2: Morning Pushups (40 reps, Mon–Fri) ──────────────────────────────────
-- Active days in streak window: Fri Apr 17, Mon Apr 20 → Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o2, '2026-04-17 07:50:00', 45.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o2, '2026-04-20 07:45:00', 50.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o2, '2026-04-21 07:55:00', 42.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o2, '2026-04-22 07:40:00', 48.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o2, '2026-04-23 07:50:00', 40.0);

-- ── O3: Journal & Reflection (1.0 h, Sundays) ───────────────────────────────
-- Three consecutive Sundays
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o3, '2026-04-05 20:00:00', 1.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o3, '2026-04-12 20:30:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o3, '2026-04-19 19:45:00', 1.2);

-- ── O4: Water intake (2.0 L, every day) ─────────────────────────────────────
-- Streak window: Fri Apr 10 → Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-10 21:00:00', 2.3);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-11 21:00:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-12 21:00:00', 2.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-13 21:00:00', 2.1);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-14 21:00:00', 2.4);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-15 21:00:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-16 21:00:00', 2.2);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-17 21:00:00', 2.6);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-18 21:00:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-19 21:00:00', 2.3);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-20 21:00:00', 2.1);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-21 21:00:00', 2.8);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-22 21:00:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o4, '2026-04-23 21:00:00', 2.2);

-- ── O5: Barbell Squats (60.0 kg, Mon/Wed/Fri) ───────────────────────────────
-- History + streak window: Mon Apr 13, Wed Apr 15, Fri Apr 17, Mon Apr 20, Wed Apr 22
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o5, '2026-04-13 18:00:00', 65.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o5, '2026-04-15 18:10:00', 62.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o5, '2026-04-17 18:00:00', 67.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o5, '2026-04-20 18:05:00', 60.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o5, '2026-04-22 18:15:00', 65.0);

-- ── O6: Pull-ups (25 reps, Tue/Thu) ─────────────────────────────────────────
-- History + streak window: Tue Apr 14, Thu Apr 16, Tue Apr 21, Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o6, '2026-04-14 18:30:00', 27.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o6, '2026-04-16 18:25:00', 30.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o6, '2026-04-21 18:35:00', 25.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o6, '2026-04-23 18:20:00', 28.0);

-- ── O7: Shoulder Press (40.0 kg, Mon/Wed/Fri) ───────────────────────────────
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o7, '2026-04-13 18:45:00', 42.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o7, '2026-04-15 18:50:00', 40.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o7, '2026-04-17 18:40:00', 45.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o7, '2026-04-20 18:55:00', 40.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o7, '2026-04-22 18:45:00', 42.5);

-- ── O8: Read 20 pages (Mon–Fri) ─────────────────────────────────────────────
-- Streak starts Fri Apr 17; weekday active days: Apr 17, Apr 20–23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o8, '2026-04-17 22:00:00', 22.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o8, '2026-04-20 22:00:00', 25.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o8, '2026-04-21 22:10:00', 20.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o8, '2026-04-22 22:00:00', 30.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o8, '2026-04-23 22:05:00', 21.0);

-- ── O9: Weekend Long Read (50 pages, Sundays) ────────────────────────────────
-- Two consecutive Sundays anchor the reading streak contribution
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o9, '2026-04-12 15:00:00', 55.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o9, '2026-04-19 15:30:00', 60.0);

-- ── O10: Morning Meditation (10 min, every day) — BROKEN ─────────────────────
-- Last completed Mon Apr 13; Apr 14+ missed; deadline left at Apr 14 → OVERDUE
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-06 08:00:00', 12.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-07 08:05:00', 10.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-08 08:00:00', 15.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-09 08:10:00', 10.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-10 08:00:00', 11.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-11 08:05:00', 10.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-12 08:00:00', 13.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o10, '2026-04-13 08:00:00', 10.0);

-- ── O11: Duolingo (15 min, every day) ────────────────────────────────────────
-- Streak window: Tue Apr 14 → Thu Apr 23 (10 days)
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-14 19:00:00', 20.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-15 19:00:00', 15.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-16 19:00:00', 18.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-17 19:00:00', 22.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-18 19:00:00', 15.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-19 19:00:00', 17.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-20 19:00:00', 16.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-21 19:00:00', 20.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-22 19:00:00', 15.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o11, '2026-04-23 19:00:00', 18.0);

-- ── O12: Vocabulary Cards (20 words, Mon/Wed/Fri) ────────────────────────────
-- Active days in streak window: Wed Apr 15, Fri Apr 17, Mon Apr 20, Wed Apr 22
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o12, '2026-04-15 19:30:00', 25.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o12, '2026-04-17 19:30:00', 20.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o12, '2026-04-20 19:30:00', 28.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o12, '2026-04-22 19:30:00', 22.0);

-- ── O13: Grammar Exercises (30 min, Tue/Thu) ─────────────────────────────────
-- Active days in streak window: Tue Apr 14, Thu Apr 16, Tue Apr 21, Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o13, '2026-04-14 19:45:00', 35.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o13, '2026-04-16 19:45:00', 30.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o13, '2026-04-21 19:50:00', 40.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o13, '2026-04-23 19:45:00', 32.0);

-- ── O14: LeetCode (1 problem, Mon–Fri) ──────────────────────────────────────
-- Streak window: Fri Apr 17, Mon Apr 20 → Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o14, '2026-04-17 20:00:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o14, '2026-04-20 20:00:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o14, '2026-04-21 20:10:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o14, '2026-04-22 20:00:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o14, '2026-04-23 20:05:00', 3.0);

-- ── O15: Side Project (1.0 h, Tue/Thu) ──────────────────────────────────────
-- History: Thu Apr 16; streak window: Tue Apr 21, Thu Apr 23
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o15, '2026-04-16 20:30:00', 1.5);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o15, '2026-04-21 20:30:00', 2.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o15, '2026-04-23 20:45:00', 1.5);

-- ── O16: 5 servings veggies (every day) — OVERDUE ────────────────────────────
-- Mon Apr 13–Fri Apr 17 (history), skip Sat Apr 18–Sun Apr 19 (reset),
-- Mon Apr 20–Wed Apr 22 (streak 3); Apr 23 missed → deadline expired → overdue
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-13 21:00:00', 6.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-14 21:00:00', 5.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-15 21:00:00', 7.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-16 21:00:00', 5.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-17 21:00:00', 6.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-20 21:00:00', 5.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-21 21:00:00', 6.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o16, '2026-04-22 21:00:00', 5.0);

-- ── O17: No junk food (every day) — OVERDUE ──────────────────────────────────
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-13 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-14 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-15 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-16 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-17 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-20 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-21 21:05:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o17, '2026-04-22 21:05:00', 1.0);

-- ── O18: Meal prep (1 session, Sundays) ──────────────────────────────────────
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o18, '2026-04-12 11:00:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o18, '2026-04-19 11:30:00', 1.0);

-- ── O19: In bed by 11pm (every day) ──────────────────────────────────────────
-- Streak window: Wed Apr 15 → Thu Apr 23 (9 days)
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-15 22:50:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-16 22:45:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-17 22:55:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-18 22:40:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-19 23:00:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-20 22:50:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-21 22:45:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-22 22:55:00', 1.0);
INSERT INTO registros (objetivo_id, fecha_registro, quantity) VALUES (@o19, '2026-04-23 22:50:00', 1.0);

COMMIT;

-- =============================================================================
-- Summary
--   5 users · 10 metas · 19 objectives · ~111 registros
--
-- Active streaks today (Friday 2026-04-24):
--   alex_morgan  · Morning Fitness    streak=7   O1+O2 pending today
--   alex_morgan  · Weekly Review      streak=3   next due Sun Apr 26
--   sam_rivers   · Hydration          streak=14  O4 pending today
--   sam_rivers   · Strength Training  streak=4   O5+O7 pending today (squats/press)
--   jamie_cole   · Reading Habit      streak=6   O8 pending today
--   jamie_cole   · Mindfulness        streak=0   BROKEN — O10 deadline expired Apr 14
--   riley_cross  · Language Learning  streak=10  O11+O12 pending today
--   riley_cross  · Coding Practice    streak=5   O14 pending today
--   casey_hill   · Healthy Eating     streak=3   WILL BREAK — O16+O17 overdue since Apr 23
--   casey_hill   · Sleep Schedule     streak=9   O19 pending today
-- =============================================================================