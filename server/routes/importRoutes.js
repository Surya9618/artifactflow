import express from "express";
import multer from "multer";
import { config } from "../config.js";
import { importPackage } from "../services/importService.js";
import { listImportRecords } from "../services/importRegistry.js";
import { ensureDir } from "../utils/fs.js";

const router = express.Router();

await ensureDir(config.storage.uploadsDir);

const upload = multer({
  dest: config.storage.uploadsDir,
});

router.get("/", (_req, res) => {
  listImportRecords()
    .then((imports) => {
      res.json({ imports });
    })
    .catch((error) => {
      res.status(500).json({
        error: error.message,
      });
    });
});

router.post("/", async (req, res) => {
  try {
    const result = await importPackage({
      payload: req.body,
      config,
    });

    res.status(201).json(result);
  } catch (error) {
    res.status(400).json({
      error: error.message,
    });
  }
});

router.post("/private-key", upload.single("privateKey"), async (req, res) => {
  if (!req.file?.path) {
    res.status(400).json({
      error: "Private key upload requires a multipart file field named 'privateKey'.",
    });
    return;
  }

  res.status(201).json({
    success: true,
    fileName: req.file.originalname,
    privateKeyPath: req.file.path,
  });
});

router.post("/upload", upload.single("packageFile"), async (req, res) => {
  try {
    const payload = {
      ...req.body,
      sourceType: "upload",
    };

    const result = await importPackage({
      payload,
      config,
      uploadedFile: req.file,
    });

    res.status(201).json(result);
  } catch (error) {
    res.status(400).json({
      error: error.message,
    });
  }
});

export default router;
