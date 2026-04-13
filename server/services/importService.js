import fs from "node:fs/promises";
import path from "node:path";
import { fetchPackageFromSource } from "../adapters/index.js";
import { saveImportRecord } from "./importRegistry.js";
import { uploadToNexus } from "./nexusService.js";
import { sanitizeSegment } from "../utils/fs.js";
import { normalizeBoolean } from "../utils/normalize.js";

function buildNexusPath({ packageName, version, fileName, requestedPath }) {
  if (requestedPath) {
    return requestedPath;
  }

  const safeName = sanitizeSegment(packageName);
  const safeVersion = sanitizeSegment(version);
  const safeFileName = sanitizeSegment(fileName);

  return `${safeName}/${safeVersion}/${safeFileName}`;
}

function buildEndpointKey(packageName, version) {
  return `${sanitizeSegment(packageName)}/${sanitizeSegment(version)}`;
}

export async function importPackage({
  payload,
  config,
  uploadedFile,
}) {
  const {
    sourceType,
    source = {},
    packageName,
    version,
    exposeEndpoint = true,
    validateChecksum = false,
    nexusPath,
    nexusRepository,
    packageType = "raw",
    metadata = null,
    notes = "",
  } = payload;

  const normalizedSourceType = String(sourceType || "").trim().toLowerCase();

  if (!normalizedSourceType) {
    throw new Error("sourceType is required.");
  }

  if (!packageName) {
    throw new Error("packageName is required.");
  }

  if (!version) {
    throw new Error("version is required.");
  }

  const shouldExposeEndpoint = normalizeBoolean(exposeEndpoint, true);
  const shouldValidateChecksum = normalizeBoolean(validateChecksum, false);
  const resolvedRepository =
    nexusRepository || payload.targetRepository || config.nexus.repository;

  let packageFile;

  if (normalizedSourceType === "upload") {
    if (!uploadedFile?.path) {
      throw new Error("upload source requires a multipart file field named 'packageFile'.");
    }

    packageFile = {
      filePath: path.resolve(uploadedFile.path),
      fileName: uploadedFile.originalname,
      cleanupRequired: true,
      sourceDetails: {
        type: "upload",
        uploadedFileName: uploadedFile.originalname,
      },
    };
  } else {
    packageFile = await fetchPackageFromSource({
      sourceType: normalizedSourceType,
      source,
      storageConfig: config.storage,
      providerConfig: config.providers,
    });
  }

  try {
    const resolvedNexusPath = buildNexusPath({
      packageName,
      version,
      fileName: packageFile.fileName,
      requestedPath: nexusPath,
    });

    const nexusResult = await uploadToNexus({
      nexusConfig: config.nexus,
      filePath: packageFile.filePath,
      nexusPath: resolvedNexusPath,
      repository: resolvedRepository,
      packageName,
      version,
    });

    const endpointKey = buildEndpointKey(packageName, version);
    const endpointPath = `/api/packages/${endpointKey}`;
    const endpointUrl = shouldExposeEndpoint
      ? `${config.packageEndpointBaseUrl}${endpointPath}`
      : null;

    const record = await saveImportRecord({
      packageName,
      version,
      endpointKey,
      endpointPath: shouldExposeEndpoint ? endpointPath : null,
      endpointUrl,
      nexusPath: nexusResult.nexusPath,
      nexusRepository: nexusResult.repository,
      nexusUrl: nexusResult.uploadUrl,
      sourceType: normalizedSourceType,
      sourceDetails: packageFile.sourceDetails,
      packageType,
      validateChecksum: shouldValidateChecksum,
      metadata,
      notes,
      importedAt: new Date().toISOString(),
    });

    return {
      success: true,
      packageName,
      version,
      endpointPath: record.endpointPath,
      endpointUrl: record.endpointUrl,
      nexus: {
        repository: record.nexusRepository,
        path: record.nexusPath,
        url: record.nexusUrl,
      },
      packageType: record.packageType,
      validateChecksum: record.validateChecksum,
      source: record.sourceDetails,
    };
  } finally {
    if (packageFile.cleanupRequired) {
      await fs.rm(packageFile.filePath, { force: true });
    }
  }
}
