# Spring Boot Backend

This backend currently supports:

- `nfs` imports from an allowed root path
- `sftp` imports from a remote SFTP server
- upload into a Nexus raw-hosted repository
- exposed package endpoints at `/api/packages/{packageName}/{version}`

## Endpoints

- `GET /api/health`
- `GET /api/imports`
- `POST /api/imports`
- `GET /api/packages/{packageName}/{version}`
- `GET /api/packages/{packageName}/{version}?metadata=true`

## Example request

```json
{
  "sourceType": "nfs",
  "source": {
    "path": "releases/app.zip"
  },
  "packageName": "app",
  "version": "1.0.0",
  "packageType": "raw",
  "nexusRepository": "raw-hosted",
  "exposeEndpoint": true
}
```

```json
{
  "sourceType": "sftp",
  "source": {
    "host": "sftp.example.com",
    "port": 22,
    "username": "svc_user",
    "password": "secret",
    "remotePath": "/incoming/app.zip"
  },
  "packageName": "app",
  "version": "1.0.0",
  "packageType": "raw"
}
```

## Note

Maven is not installed in this environment, so I could scaffold the Spring Boot project but not run a real build here.

## Logging

- standard application logs go to console and to the file configured by `app.logging.app-file`
- structured import audit logs go to console and to the file configured by `app.logging.import-audit-file`
- both log file locations are configurable through:
  - `APP_LOG_FILE`
  - `IMPORT_AUDIT_LOG_FILE`

Example overrides:

```powershell
$env:APP_LOG_FILE="D:\logs\artifactflow\application.log"
$env:IMPORT_AUDIT_LOG_FILE="D:\logs\artifactflow\import-audit.log"
```

For OpenShift, point those variables to a mounted writable path, or keep console logging and use the platform log collector.
