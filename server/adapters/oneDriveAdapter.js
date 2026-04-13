import path from "node:path";
import { ensureDir } from "../utils/fs.js";
import { saveResponseBodyToFile } from "../utils/download.js";

function buildOneDriveDownloadUrl(source) {
  if (source.downloadUrl) {
    return source.downloadUrl;
  }

  if (source.itemPath) {
    return `https://graph.microsoft.com/v1.0/me/drive/root:/${source.itemPath}:/content`;
  }

  throw new Error("one-drive source requires 'itemPath' or 'downloadUrl'.");
}

export async function fetchFromOneDrive({ source, storageConfig, providerConfig }) {
  await ensureDir(storageConfig.tempDir);

  const downloadUrl = buildOneDriveDownloadUrl(source);
  const fileName =
    source.fileName || path.basename(source.itemPath || "") || `onedrive-${Date.now()}.bin`;
  const tempPath = path.join(storageConfig.tempDir, `${Date.now()}-${fileName}`);

  const response = await fetch(downloadUrl, {
    headers: providerConfig.oneDriveToken
      ? { Authorization: `Bearer ${providerConfig.oneDriveToken}` }
      : {},
  });

  if (!response.ok || !response.body) {
    throw new Error(
      `OneDrive download failed: ${response.status} ${response.statusText}`
    );
  }

  await saveResponseBodyToFile(response, tempPath);

  return {
    filePath: tempPath,
    fileName,
    cleanupRequired: true,
    sourceDetails: {
      type: "one-drive",
      itemPath: source.itemPath || null,
      downloadUrl,
    },
  };
}
