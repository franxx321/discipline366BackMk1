# Seed Data Scripts

## `seed_data.py`

Generates a realistic SQL seed file for the MK1 backend with:

- 10 users
- varying number of metas per user (1 to 3)
- varying number of objetivos and registros per meta/day
- objective units (`unit`) populated with realistic values (`km`, `liters`, `hours`, etc.)
- `meta.current_streak` and `meta.last_streak_day` derived from generated register history

Completion rule used while generating consistency:

- objective is completed when `quantity >= targetValue` on that objective due day

## Usage

Generate SQL file:

```bash
python3 scripts/seed_data.py
```

This also generates `scripts/seed_credentials.txt` with original uploaded credentials.

Generate SQL to a custom path:

```bash
python3 scripts/seed_data.py --output /tmp/mk1_seed.sql
```

Generate SQL and credentials to custom paths:

```bash
python3 scripts/seed_data.py --output /tmp/mk1_seed.sql --credentials-output /tmp/mk1_seed_credentials.txt
```

Apply generated SQL to MySQL (example):

```bash
mysql -h 127.0.0.1 -P 3321 -u myuser -psecret mydatabase < scripts/seed_data.sql
```

Notes:

- Script is append-only and does not delete existing data.
- Existing users with usernames `seed_user_01` to `seed_user_10` are reused; missing ones are created.
- All seeded users get role `ROLE_USER`.
- Original password for all seeded users is `password`.
- Credentials are written to `scripts/seed_credentials.txt`.

need