# PennyWise Operations Runbook: Backup, Recovery & Rollback

## 1. Backup & Recovery (Supabase PostgreSQL)
- **RPO (Recovery Point Objective):** 24 hours (daily automated backups on Supabase; upgrade to Supabase Pro for Point-in-Time Recovery / 1-hour RPO).
- **RTO (Recovery Time Objective):** 30 minutes.
- **Manual Logical Backup (`pg_dump`):**
  ```bash
  pg_dump "postgresql://postgres.<PROJECT_REF>:<PASSWORD>@aws-0-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require" \
    --format=custom --no-owner --file=pennywise_backup_$(date +%F).dump
  ```
- **Restore Procedure (`pg_restore`):**
  ```bash
  pg_restore --clean --if-exists --no-owner \
    --dbname="postgresql://postgres.<PROJECT_REF>:<PASSWORD>@aws-0-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require" \
    pennywise_backup_YYYY-MM-DD.dump
  ```
- **Verification:** Periodically restore into a staging Supabase project and run `SELECT count(*) FROM users; SELECT count(*) FROM transactions;` plus `GET /actuator/health`.

## 2. Rollback Strategy
- **Frontend (Vercel):** Open Vercel Dashboard → **Deployments** → select the last known good deployment → **Instant Rollback**.
- **Backend (Render):** Open Render Dashboard → **Events / Deploys** → select the previous healthy commit → **Rollback to this deploy**.
- **Database (Flyway):** All migrations (`V1`–`V4`) are forward-only and additive (no destructive `DROP COLUMN` / `DROP TABLE`). If a release must be rolled back, roll back the Render backend image first; additive columns/indexes remain backward-compatible.
- **Configuration:** Environment variable changes on Render/Vercel take effect on redeploy; keep previous values documented in your secret manager.
