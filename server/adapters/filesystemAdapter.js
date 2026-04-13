import fs from "node:fs/promises";
import path from "node:path";
import { assertPathInsideRoot } from "../utils/fs.js";

export async function fetchFromFilesystem({ source, storageConfig }) {
  if (!source.path) {
    throw new Error("filesystem source requires 'path'.");
  }

  const absolutePath = assertPathInsideRoot(
    storageConfig.allowedFilesystemRoot,
    source.path
  );

  await fs.access(absolutePath);

  return {
    filePath: absolutePath,
    fileName: path.basename(absolutePath),
    cleanupRequired: false,
    sourceDetails: {
      type: "filesystem",
      path: absolutePath,
    },
  };
}
