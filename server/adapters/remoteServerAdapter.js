import path from "node:path";
import { ensureDir } from "../utils/fs.js";
import { saveResponseBodyToFile } from "../utils/download.js";

export async function fetchFromRemoteServer({ source, storageConfig }) {
  if (!source.url) {
    throw new Error("server source requires 'url'.");
  }

  await ensureDir(storageConfig.tempDir);

  const url = new URL(source.url);
  const fileName =
    source.fileName || path.basename(url.pathname) || `package-${Date.now()}.bin`;
  const tempPath = path.join(storageConfig.tempDir, `${Date.now()}-${fileName}`);

  const response = await fetch(source.url, {
    method: "GET",
    headers: source.headers || {},
  });

  if (!response.ok || !response.body) {
    throw new Error(
      `Failed to download remote package: ${response.status} ${response.statusText}`
    );
  }

  await saveResponseBodyToFile(response, tempPath);

  return {
    filePath: tempPath,
    fileName,
    cleanupRequired: true,
    sourceDetails: {
      type: "server",
      url: source.url,
    },
  };
}
