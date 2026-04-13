import express from "express";
import { config } from "../config.js";
import { getImportRecord } from "../services/importRegistry.js";

const router = express.Router();

router.get("/:packageName/:version", async (req, res) => {
  const endpointKey = `${req.params.packageName}/${req.params.version}`;
  const record = await getImportRecord(endpointKey);

  if (!record || !record.endpointPath) {
    return res.status(404).json({
      error: "Package endpoint not found.",
    });
  }

  const baseUrl = config.nexus.baseUrl.replace(/\/+$/, "");
  const nexusDownloadUrl = `${baseUrl}/repository/${record.nexusRepository}/${record.nexusPath}`;

  if (req.query.metadata === "true") {
    return res.json({
      packageName: record.packageName,
      version: record.version,
      endpointUrl: record.endpointUrl,
      downloadUrl: nexusDownloadUrl,
      nexusRepository: record.nexusRepository,
      nexusPath: record.nexusPath,
    });
  }

  return res.redirect(302, nexusDownloadUrl);
});

export default router;
