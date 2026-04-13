import fs from "node:fs";

function buildBasicAuthHeader(username, password) {
  if (!username || !password) {
    return "";
  }

  return `Basic ${Buffer.from(`${username}:${password}`).toString("base64")}`;
}

export async function uploadToNexus({
  nexusConfig,
  filePath,
  nexusPath,
  repository,
  packageName,
  version,
}) {
  if (!nexusConfig.baseUrl) {
    throw new Error("NEXUS_BASE_URL is not configured.");
  }

  const normalizedBaseUrl = nexusConfig.baseUrl.replace(/\/+$/, "");
  const normalizedPath = String(nexusPath || "").replace(/^\/+/, "");
  const resolvedRepository = repository || nexusConfig.repository;

  if (!resolvedRepository) {
    throw new Error("NEXUS_REPOSITORY is not configured.");
  }

  const uploadUrl = `${normalizedBaseUrl}/repository/${resolvedRepository}/${normalizedPath}`;
  const authHeader = buildBasicAuthHeader(
    nexusConfig.username,
    nexusConfig.password
  );

  const response = await fetch(uploadUrl, {
    method: "PUT",
    headers: {
      ...(authHeader ? { Authorization: authHeader } : {}),
      "X-Package-Name": packageName,
      "X-Package-Version": version,
    },
    body: fs.createReadStream(filePath),
    duplex: "half",
  });

  if (!response.ok) {
    const responseText = await response.text();
    throw new Error(
      `Nexus upload failed with ${response.status}: ${responseText || response.statusText}`
    );
  }

  return {
    uploadUrl,
    repository: resolvedRepository,
    nexusPath: normalizedPath,
  };
}
