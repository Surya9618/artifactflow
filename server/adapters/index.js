import { fetchFromFilesystem } from "./filesystemAdapter.js";
import { fetchFromGoogleDrive } from "./googleDriveAdapter.js";
import { fetchFromNfs } from "./nfsAdapter.js";
import { fetchFromOneDrive } from "./oneDriveAdapter.js";
import { fetchFromRemoteServer } from "./remoteServerAdapter.js";

const sourceFetchers = {
  filesystem: fetchFromFilesystem,
  "google-drive": fetchFromGoogleDrive,
  nfs: fetchFromNfs,
  "one-drive": fetchFromOneDrive,
  onedrive: fetchFromOneDrive,
  server: fetchFromRemoteServer,
};

export async function fetchPackageFromSource({
  sourceType,
  source,
  storageConfig,
  providerConfig,
}) {
  const fetcher = sourceFetchers[sourceType];

  if (!fetcher) {
    throw new Error(`Unsupported source type '${sourceType}'.`);
  }

  return fetcher({ source, storageConfig, providerConfig });
}
