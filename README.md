# Package Import App

This project contains:

- a React intake portal in `src/`
- a Node/Express backend in `server/`
- a package import flow that can pull artifacts from `filesystem`, `nfs`, `google-drive`, `one-drive`, `server`, or direct browser upload
- Nexus upload support plus a user-facing package endpoint
- Run it with `npm run server` or `npm run dev`.

Note: As of now only NFS & SFTP were implemented in this app

## Backend setup

1. Code is in backend folder
2. Run the Spring Application class "PackageImportBackendApplication" to test the backend on http://localhost:7000

## Nexus
- We need a nexus repo running and configured in application.yaml

## Main backend endpoints

- `POST /api/imports`
- `POST /api/imports/upload`
- `GET /api/imports`
- `GET /api/packages/:packageName/:version`
- `GET /api/packages/:packageName/:version?metadata=true`

## Example JSON import request

```json
{
  "sourceType": "filesystem",
  "source": {
    "path": "storage/source-files/demo/app.zip"
  },
  "packageName": "my-application",
  "version": "1.0.0",
  "nexusRepository": "raw-hosted",
  "nexusPath": "packages/my-application/1.0.0/app.zip",
  "packageType": "raw",
  "exposeEndpoint": true,
  "validateChecksum": true,
  "metadata": {
    "team": "platform"
  },
  "notes": "first backend import flow"
}
```

## Supported source payloads

### Filesystem

```json
{
  "sourceType": "filesystem",
  "source": {
    "path": "storage/source-files/demo/app.zip"
  }
}
```

### NFS

```json
{
  "sourceType": "nfs",
  "source": {
    "path": "storage/nfs/demo/app.zip"
  }
}
```

### Google Drive

```json
{
  "sourceType": "google-drive",
  "source": {
    "fileId": "drive-file-id",
    "fileName": "app.zip"
  }
}
```

### OneDrive

```json
{
  "sourceType": "one-drive",
  "source": {
    "itemPath": "Shared/app.zip",
    "fileName": "app.zip"
  }
}
```

### Remote Server

```json
{
  "sourceType": "server",
  "source": {
    "url": "https://example.com/packages/app.zip"
  }
}
```

### Browser upload

Send `multipart/form-data` to `POST /api/imports/upload` with:

- `packageFile`
- `packageName`
- `version`
- `nexusRepository`
- `nexusPath`
- `packageType`
- `exposeEndpoint`
- `validateChecksum`
