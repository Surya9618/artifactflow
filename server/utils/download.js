import fs from "node:fs";
import { Readable } from "node:stream";

export async function saveResponseBodyToFile(response, destinationPath) {
  if (!response.body) {
    throw new Error("Response body is empty.");
  }

  const bodyStream =
    typeof response.body.pipe === "function"
      ? response.body
      : Readable.fromWeb(response.body);

  await new Promise((resolve, reject) => {
    const fileStream = fs.createWriteStream(destinationPath);
    bodyStream.pipe(fileStream);
    bodyStream.on("error", reject);
    fileStream.on("finish", resolve);
    fileStream.on("error", reject);
  });
}
