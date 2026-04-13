import cors from "cors";
import express from "express";
import { config } from "./config.js";
import importRoutes from "./routes/importRoutes.js";
import packageRoutes from "./routes/packageRoutes.js";
import { ensureDir } from "./utils/fs.js";

const app = express();

await ensureDir(config.storage.tempDir);
await ensureDir(config.storage.uploadsDir);
await ensureDir(config.storage.allowedFilesystemRoot);
await ensureDir(config.storage.allowedNfsRoot);

app.use(cors());
app.use(express.json());

app.get("/api/health", (_req, res) => {
  res.json({
    status: "ok",
    service: "package-import-backend",
    time: new Date().toISOString(),
  });
});

app.use("/api/imports", importRoutes);
app.use("/api/packages", packageRoutes);

app.listen(config.port, () => {
  console.log(`Package backend listening on http://localhost:${config.port}`);
});
