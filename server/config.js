import path from "node:path";

const resolvePath = (value, fallback) =>
  path.resolve(process.cwd(), value || fallback);
const trimTrailingSlash = (value) => String(value || "").replace(/\/+$/, "");

export const config = {
  port: Number(process.env.PORT || 4000),
  nexus: {
    baseUrl: trimTrailingSlash(process.env.NEXUS_BASE_URL || ""),
    repository: process.env.NEXUS_REPOSITORY || "raw-hosted",
    username: process.env.NEXUS_USERNAME || "",
    password: process.env.NEXUS_PASSWORD || "",
  },
  packageEndpointBaseUrl: trimTrailingSlash(
    process.env.PACKAGE_ENDPOINT_BASE_URL || `http://localhost:${process.env.PORT || 4000}`
  ),
  storage: {
    tempDir: resolvePath(process.env.TEMP_IMPORT_DIR, "storage/temp"),
    uploadsDir: resolvePath(process.env.UPLOAD_IMPORT_DIR, "storage/uploads"),
    allowedFilesystemRoot: resolvePath(
      process.env.ALLOWED_FILESYSTEM_ROOT,
      "storage/source-files"
    ),
    allowedNfsRoot: resolvePath(process.env.ALLOWED_NFS_ROOT, "storage/nfs")
  },
  providers: {
    googleDriveToken: process.env.GOOGLE_DRIVE_ACCESS_TOKEN || "",
    oneDriveToken: process.env.ONEDRIVE_ACCESS_TOKEN || "",
  },
};
