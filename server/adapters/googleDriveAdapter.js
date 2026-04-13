import path from "node:path";
import { ensureDir } from "../utils/fs.js";
import { saveResponseBodyToFile } from "../utils/download.js";

function buildGoogleDriveDownloadUrl(source) {
  if (source.downloadUrl) {
    return source.downloadUrl;
  }

  if (source.fileId) {
    return `https://www.googleapis.com/drive/v3/files/${source.fileId}?alt=media`;
  }

  throw new Error("google-drive source requires 'fileId' or 'downloadUrl'.");
}

export async function fetchFromGoogleDrive({ source, storageConfig, providerConfig }) {
  await ensureDir(storageConfig.tempDir);

  const downloadUrl = buildGoogleDriveDownloadUrl(source);
  const fileName = source.fileName || `gdrive-${source.fileId || Date.now()}.bin`;
  const tempPath = path.join(storageConfig.tempDir, `${Date.now()}-${fileName}`);

  const response = await fetch(downloadUrl, {
    headers: providerConfig.googleDriveToken
      ? { Authorization: `Bearer ${providerConfig.googleDriveToken}` }
      : {},
  });

  if (!response.ok || !response.body) {
    throw new Error(
      `Google Drive download failed: ${response.status} ${response.statusText}`
    );
  }

  await saveResponseBodyToFile(response, tempPath);

  return {
    filePath: tempPath,
    fileName,
    cleanupRequired: true,
    sourceDetails: {
      type: "google-drive",
      fileId: source.fileId || null,
      downloadUrl,
    },
  };
}
