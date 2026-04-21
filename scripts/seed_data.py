#!/usr/bin/env python3
"""Generate realistic seed SQL for MK1 backend.

This script creates 10 users, each with a varying number of metas, objetivos,
and registros. Meta streak fields are computed from generated daily completion
history using the same completion rule used by the app: quantity >= targetValue.

Usage:
  python3 scripts/seed_data.py
  python3 scripts/seed_data.py --output scripts/seed_data.sql
"""

from __future__ import annotations

import argparse
import datetime as dt
import random
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Optional, Tuple


PASSWORD_BCRYPT = "$2a$10$7EqJtq98hPqEX7fNZaFWoO5QJ5f5iQ5e0MyoVo9hw3rroWAtxE6C"
PASSWORD_PLAIN = "password"
ROLE_NAME = "ROLE_USER"


@dataclass
class MetaSeed:
    id: int
    nombre: str
    usuario_id: int
    current_streak: int
    last_streak_day: Optional[dt.datetime]


@dataclass
class ObjetivoSeed:
    id: int
    deadline: dt.datetime
    meta_id: int
    day_mask: int
    target_value: float
    nombre: str
    unit: str
    week_rep: int
    start_date: dt.datetime


@dataclass
class RegistroSeed:
    id: int
    fecha_registro: dt.datetime
    quantity: float
    objetivo_id: int


def ts(value: dt.datetime) -> str:
    return value.strftime("%Y-%m-%d %H:%M:%S")


def sql_escape(value: str) -> str:
    return value.replace("'", "''")


def build_seed() -> Tuple[List[str], List[MetaSeed], List[ObjetivoSeed], List[RegistroSeed]]:
    rng = random.Random(366)

    users: List[str] = []
    metas: List[MetaSeed] = []
    objetivos: List[ObjetivoSeed] = []
    registros: List[RegistroSeed] = []

    units = [
        ("km", [5.0, 8.0, 10.0]),
        ("liters", [1.5, 2.0, 2.5]),
        ("hours", [1.0, 1.5, 2.0]),
        ("pages", [20.0, 30.0, 40.0]),
        ("kg", [50.0, 70.0, 100.0]),
        ("reps", [20.0, 30.0, 40.0]),
        ("minutes", [30.0, 45.0, 60.0]),
        ("steps", [6000.0, 8000.0, 10000.0]),
    ]

    goal_names = [
        "Fitness",
        "Hydration",
        "Study",
        "Reading",
        "Strength",
        "Routine",
        "Cardio",
        "Wellness",
        "Sleep",
        "Focus",
    ]

    objective_name_by_unit = {
        "km": ["Run", "Walk", "Cycling"],
        "liters": ["Water intake", "Hydration"],
        "hours": ["Deep work", "Practice session"],
        "pages": ["Read", "Documentation review"],
        "kg": ["Lift", "Deadlift volume"],
        "reps": ["Pushups", "Bodyweight sets"],
        "minutes": ["Meditation", "Stretching"],
        "steps": ["Daily steps", "Walking target"],
    }

    today = dt.date.today()

    next_meta_id = 1
    next_objetivo_id = 1
    next_registro_id = 1

    for user_idx in range(1, 11):
        username = f"seed_user_{user_idx:02d}"
        users.append(username)

        metas_count = 1 + (user_idx % 3)  # 1..3 metas per user

        for m in range(metas_count):
            horizon_days = rng.randint(12, 24)
            end_date = today - dt.timedelta(days=rng.randint(0, 3))
            start_date = end_date - dt.timedelta(days=horizon_days - 1)

            # Build daily completion map with a deterministic trailing streak length.
            trailing_streak_target = rng.randint(0, min(8, horizon_days // 2 + 1))
            day_completion: Dict[dt.date, bool] = {}
            all_days = [start_date + dt.timedelta(days=d) for d in range(horizon_days)]

            for day in all_days:
                day_completion[day] = rng.random() < 0.62

            # Force trailing streak pattern for consistent, realistic streaks.
            for i, day in enumerate(reversed(all_days)):
                if i < trailing_streak_target:
                    day_completion[day] = True
                elif i == trailing_streak_target:
                    day_completion[day] = False
                    break

            # Create objectives and registers by day.
            for day in all_days:
                objectives_that_day = 1 + (rng.randint(0, 2))
                complete_day = day_completion[day]
                failed_objective_index = rng.randint(0, objectives_that_day - 1)

                for oi in range(objectives_that_day):
                    unit, targets = rng.choice(units)
                    target_value = rng.choice(targets)
                    objective_label = rng.choice(objective_name_by_unit[unit])
                    objetivo_name = f"{objective_label} {day.isoformat()}"

                    objetivo = ObjetivoSeed(
                        id=next_objetivo_id,
                        deadline=dt.datetime.combine(day, dt.time.min),
                        meta_id=next_meta_id,
                        day_mask=127,
                        target_value=float(target_value),
                        nombre=objetivo_name,
                        unit=unit,
                        week_rep=1,
                        start_date=dt.datetime.combine(day - dt.timedelta(days=rng.randint(3, 20)), dt.time.min),
                    )
                    objetivos.append(objetivo)

                    should_complete = complete_day or oi != failed_objective_index
                    if should_complete:
                        # 1-2 registros, with at least one meeting threshold.
                        registros_count = 1 + (1 if rng.random() < 0.35 else 0)
                        for rix in range(registros_count):
                            if rix == registros_count - 1:
                                quantity = round(target_value + rng.uniform(0.0, target_value * 0.45), 2)
                            else:
                                quantity = round(max(0.1, target_value * rng.uniform(0.25, 0.95)), 2)
                            hour = rng.randint(6, 22)
                            minute = rng.randint(0, 59)
                            registros.append(
                                RegistroSeed(
                                    id=next_registro_id,
                                    fecha_registro=dt.datetime.combine(day, dt.time(hour, minute)),
                                    quantity=quantity,
                                    objetivo_id=next_objetivo_id,
                                )
                            )
                            next_registro_id += 1
                    else:
                        # Failed objective: either no register or only under-threshold records.
                        if rng.random() < 0.75:
                            registros_count = 1 + (1 if rng.random() < 0.2 else 0)
                            for _ in range(registros_count):
                                quantity = round(max(0.1, target_value * rng.uniform(0.15, 0.95)), 2)
                                hour = rng.randint(6, 22)
                                minute = rng.randint(0, 59)
                                registros.append(
                                    RegistroSeed(
                                        id=next_registro_id,
                                        fecha_registro=dt.datetime.combine(day, dt.time(hour, minute)),
                                        quantity=quantity,
                                        objetivo_id=next_objetivo_id,
                                    )
                                )
                                next_registro_id += 1

                    next_objetivo_id += 1

            # Derive streak fields from completion history.
            latest_completed_day = max((d for d, ok in day_completion.items() if ok), default=None)

            current_streak = 0
            cursor = end_date
            while day_completion.get(cursor, False):
                current_streak += 1
                cursor -= dt.timedelta(days=1)

            meta_name = f"{goal_names[(user_idx + m) % len(goal_names)]} - U{user_idx:02d}"
            metas.append(
                MetaSeed(
                    id=next_meta_id,
                    nombre=meta_name,
                    usuario_id=user_idx,
                    current_streak=current_streak,
                    last_streak_day=dt.datetime.combine(latest_completed_day, dt.time.min)
                    if latest_completed_day
                    else None,
                )
            )
            next_meta_id += 1

    return users, metas, objetivos, registros


def render_sql(users: List[str], metas: List[MetaSeed], objetivos: List[ObjetivoSeed], registros: List[RegistroSeed]) -> str:
    lines: List[str] = []
    lines.append("-- Seed data for MK1 backend")
    lines.append("-- Generated by scripts/seed_data.py")
    lines.append("START TRANSACTION;")
    lines.append("")

    lines.append("-- Append-only seed script: does NOT delete existing data")
    lines.append("")

    lines.append("INSERT INTO roles (nombre)")
    lines.append(f"SELECT '{ROLE_NAME}' FROM DUAL")
    lines.append(f"WHERE NOT EXISTS (SELECT 1 FROM roles WHERE nombre = '{ROLE_NAME}');")
    lines.append(f"SET @role_user_id = (SELECT id FROM roles WHERE nombre = '{ROLE_NAME}' ORDER BY id LIMIT 1);")
    lines.append("")

    lines.append(f"-- Users (password for all users is: {PASSWORD_PLAIN})")
    for idx, username in enumerate(users, start=1):
        email = f"{username}@example.com"
        nombre = f"User {idx:02d}"
        lines.append(
            "INSERT INTO usuarios (username, pwd, email, nombre) "
            f"SELECT '{username}', '{PASSWORD_BCRYPT}', '{email}', '{nombre}' "
            f"FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM usuarios WHERE username = '{username}');"
        )
        lines.append(f"SET @u{idx} = (SELECT id FROM usuarios WHERE username = '{username}' ORDER BY id DESC LIMIT 1);")
        lines.append(
            "INSERT INTO usuario_roles (usuario_id, rol_id) "
            f"SELECT @u{idx}, @role_user_id FROM DUAL "
            f"WHERE @u{idx} IS NOT NULL AND @role_user_id IS NOT NULL "
            f"AND NOT EXISTS (SELECT 1 FROM usuario_roles WHERE usuario_id = @u{idx} AND rol_id = @role_user_id);"
        )
    lines.append("")

    lines.append("-- Metas")
    for m in metas:
        last_streak = f"'{ts(m.last_streak_day)}'" if m.last_streak_day else "NULL"
        lines.append(
            "INSERT INTO metas (nombre, usuario_id, current_streak, last_streak_day) "
            f"VALUES ('{sql_escape(m.nombre)}', @u{m.usuario_id}, {m.current_streak}, {last_streak});"
        )
        lines.append(f"SET @m{m.id} = LAST_INSERT_ID();")
    lines.append("")

    lines.append("-- Objetivos")
    for o in objetivos:
        lines.append(
            "INSERT INTO objetivos "
            "(deadline, meta_id, day_mask, target_value, nombre, unit, week_rep, start_date) "
            f"VALUES ('{ts(o.deadline)}', @m{o.meta_id}, {o.day_mask}, {o.target_value:.2f}, "
            f"'{sql_escape(o.nombre)}', '{sql_escape(o.unit)}', {o.week_rep}, '{ts(o.start_date)}');"
        )
        lines.append(f"SET @o{o.id} = LAST_INSERT_ID();")
    lines.append("")

    lines.append("-- Registros")
    for r in registros:
        lines.append(
            "INSERT INTO registros (fecha_registro, quantity, objetivo_id) "
            f"VALUES ('{ts(r.fecha_registro)}', {r.quantity:.2f}, @o{r.objetivo_id});"
        )
    lines.append("")

    lines.append("COMMIT;")
    lines.append("")
    lines.append(
        f"-- Summary: {len(users)} users, {len(metas)} metas, {len(objetivos)} objetivos, {len(registros)} registros"
    )

    return "\n".join(lines)


def main() -> None:
    parser = argparse.ArgumentParser(description="Generate seed SQL for MK1 backend")
    parser.add_argument(
        "--output",
        default="scripts/seed_data.sql",
        help="Output SQL file path (default: scripts/seed_data.sql)",
    )
    parser.add_argument(
        "--credentials-output",
        default="scripts/seed_credentials.txt",
        help="Output credentials file path (default: scripts/seed_credentials.txt)",
    )
    args = parser.parse_args()

    users, metas, objetivos, registros = build_seed()
    sql = render_sql(users, metas, objetivos, registros)

    out_path = Path(args.output)
    out_path.parent.mkdir(parents=True, exist_ok=True)
    out_path.write_text(sql, encoding="utf-8")

    credentials_path = Path(args.credentials_output)
    credentials_path.parent.mkdir(parents=True, exist_ok=True)
    credentials_lines = ["# Seed user credentials", "# username,password"]
    credentials_lines.extend([f"{u},{PASSWORD_PLAIN}" for u in users])
    credentials_path.write_text("\n".join(credentials_lines) + "\n", encoding="utf-8")

    print(f"Wrote seed SQL to {out_path}")
    print(f"Wrote credentials to {credentials_path}")
    print(
        "Generated counts: "
        f"users={len(users)}, metas={len(metas)}, objetivos={len(objetivos)}, registros={len(registros)}"
    )


if __name__ == "__main__":
    main()

