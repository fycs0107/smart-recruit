# API Stage 8 (Data Consistency Rules)

## Application Duplicate Rule

One candidate can apply to one job only once.

The rule is enforced in:

- `POST /sys/application/apply`
- `POST /sys/candidate/quickApply`
- `sql/smart_recruit_v5_consistency.sql`

## Duplicate Cleanup SQL

Before running the unique index migration, check existing duplicates:

```sql
SELECT user_id, job_post_id, COUNT(*) AS cnt
FROM biz_application
GROUP BY user_id, job_post_id
HAVING cnt > 1;
```

Keep the earliest application and delete later duplicates if any exist.

