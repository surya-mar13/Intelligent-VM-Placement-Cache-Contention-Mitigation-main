# Intelligent-VM-Placement-Cache-Contention-Mitigation
Optimizes VM placement using the Adaptive ABC algorithm and mitigates cache contention to improve resource utilization and performance in cloud data centers.

## Database configuration

Set `INTELLIGENT_VM_DATABASE_URL` to a PostgreSQL connection URL before starting the application. For example, in PowerShell:

```powershell
$env:INTELLIGENT_VM_DATABASE_URL = "postgresql://USER:PASSWORD@HOST/DATABASE?sslmode=require"
```

Use the newly rotated Neon connection string. Do not commit credentials or paste them into source files.
