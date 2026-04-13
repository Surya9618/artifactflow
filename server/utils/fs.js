import fs from "node:fs/promises";
import path from "node:path";

export async function ensureDir(dirPath) {
  await fs.mkdir(dirPath, { recursive: true });
}

export function sanitizeSegment(value) {
  return String(value || "")
    .trim()
    .replace(/[^a-zA-Z0-9._-]+/g, "-")
    .replace(/^-+|-+$/g, "");
}

export function assertPathInsideRoot(rootDir, targetPath) {
  const absoluteRoot = path.resolve(rootDir);
  const absoluteTarget = path.resolve(targetPath);

  if (
    absoluteTarget !== absoluteRoot &&
    !absoluteTarget.startsWith(`${absoluteRoot}${path.sep}`)
  ) {
    throw new Error(`Path "${absoluteTarget}" is outside allowed root "${absoluteRoot}".`);
  }

  return absoluteTarget;
}
