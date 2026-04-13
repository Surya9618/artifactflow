import fs from "node:fs/promises";
import path from "node:path";
import { assertPathInsideRoot } from "../utils/fs.js";

export async function fetchFromNfs({ source, storageConfig }) {
  if (!source.path) {
    throw new Error("nfs source requires 'path'.");
  }

  const absolutePath = assertPathInsideRoot(storageConfig.allowedNfsRoot, source.path);
  await fs.access(absolutePath);

  return {
    filePath: absolutePath,
    fileName: path.basename(absolutePath),
    cleanupRequired: false,
    sourceDetails: {
      type: "nfs",
      path: absolutePath,
    },
  };
}
