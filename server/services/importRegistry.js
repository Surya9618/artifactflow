import fs from "node:fs/promises";
import path from "node:path";
import { ensureDir } from "../utils/fs.js";

const registryDir = path.resolve(process.cwd(), "data");
const registryPath = path.join(registryDir, "imports.json");

async function ensureRegistry() {
  await ensureDir(registryDir);

  try {
    await fs.access(registryPath);
  } catch {
    await fs.writeFile(registryPath, "[]", "utf8");
  }
}

async function readRecords() {
  await ensureRegistry();
  const content = await fs.readFile(registryPath, "utf8");
  return JSON.parse(content);
}

async function writeRecords(records) {
  await ensureRegistry();
  await fs.writeFile(registryPath, JSON.stringify(records, null, 2), "utf8");
}

export async function saveImportRecord(record) {
  const records = await readRecords();
  const nextRecords = [
    record,
    ...records.filter((item) => item.endpointKey !== record.endpointKey),
  ];

  await writeRecords(nextRecords);
  return record;
}

export async function getImportRecord(endpointKey) {
  const records = await readRecords();
  return records.find((item) => item.endpointKey === endpointKey) || null;
}

export async function listImportRecords() {
  return readRecords();
}
