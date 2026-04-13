import { useState } from "react";
import anbLogo from "./assets/anb-logo.png";

const sourceOptions = [
  {
    label: "NFS",
    value: "nfs",
    description: "Read a package file from a mounted NFS share using a relative path.",
  },
  {
    label: "SFTP",
    value: "sftp",
    description: "Download a package file from a remote SFTP server.",
  },
];

const repoOptions = ["raw-hosted"];

const initialForm = {
  sourceType: "nfs",
  packageName: "",
  version: "",
  nexusRepository: "raw-hosted",
  nexusPath: "",
  notes: "",
  exposeEndpoint: true,
  validateChecksum: false,
  nfsPath: "",
  sftpHost: "",
  sftpPort: "22",
  sftpUsername: "",
  sftpPassword: "",
  sftpPrivateKeyPath: "",
  sftpRemotePath: "",
  sftpFileName: "",
};

function buildPayload(form) {
  const payload = {
    sourceType: form.sourceType,
    packageName: form.packageName.trim(),
    version: form.version.trim(),
    packageType: "raw",
    nexusRepository: form.nexusRepository.trim(),
    exposeEndpoint: form.exposeEndpoint,
    validateChecksum: form.validateChecksum,
    notes: form.notes.trim(),
  };

  if (form.nexusPath.trim()) {
    payload.nexusPath = form.nexusPath.trim();
  }

  if (form.sourceType === "nfs") {
    payload.source = {
      path: form.nfsPath.trim(),
    };
  }

  if (form.sourceType === "sftp") {
    payload.source = {
      host: form.sftpHost.trim(),
      port: Number(form.sftpPort) || 22,
      username: form.sftpUsername.trim(),
      remotePath: form.sftpRemotePath.trim(),
    };

    if (form.sftpPassword.trim()) {
      payload.source.password = form.sftpPassword;
    }

    if (form.sftpPrivateKeyPath.trim()) {
      payload.source.privateKeyPath = form.sftpPrivateKeyPath.trim();
    }

    if (form.sftpFileName.trim()) {
      payload.source.fileName = form.sftpFileName.trim();
    }
  }

  return payload;
}

function SourceCard({ option, active, onClick }) {
  return (
    <button
      type="button"
      onClick={onClick}
      className={`w-full rounded-2xl border px-4 py-4 text-left transition ${
        active
          ? "border-slate-900 bg-slate-900 text-white shadow-lg shadow-slate-200"
          : "border-slate-200 bg-white text-slate-700 hover:border-slate-300"
      }`}
    >
      <div className="text-sm font-semibold">{option.label}</div>
      <div className={`mt-1 text-sm ${active ? "text-slate-200" : "text-slate-500"}`}>
        {option.description}
      </div>
    </button>
  );
}

export default function PackageIntakePortal() {
  const [form, setForm] = useState(initialForm);
  const [submitting, setSubmitting] = useState(false);
  const [uploadingPrivateKey, setUploadingPrivateKey] = useState(false);
  const [uploadedPrivateKeyName, setUploadedPrivateKeyName] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [copied, setCopied] = useState(false);

  function updateField(name, value) {
    setForm((current) => ({
      ...current,
      [name]: value,
    }));
  }

  function updateSourceType(sourceType) {
    setForm((current) => ({
      ...current,
      sourceType,
    }));
    setResult(null);
    setError("");
  }

  function validateForm() {
    if (!form.packageName.trim()) {
      return "Package Name is required.";
    }

    if (!form.version.trim()) {
      return "Version is required.";
    }

    if (form.sourceType === "nfs" && !form.nfsPath.trim()) {
      return "NFS location is required.";
    }

    if (form.sourceType === "sftp") {
      if (!form.sftpHost.trim()) {
        return "SFTP host is required.";
      }

      if (!form.sftpUsername.trim()) {
        return "SFTP username is required.";
      }

      if (!form.sftpRemotePath.trim()) {
        return "SFTP remote path is required.";
      }

      if (!form.sftpPassword.trim() && !form.sftpPrivateKeyPath.trim()) {
        return "Provide either an SFTP password or a private key path.";
      }
    }

    return "";
  }

  async function handleSubmit(event) {
    if (event) {
      event.preventDefault();
    }

    const validationError = validateForm();
    if (validationError) {
      setError(validationError);
      setResult(null);
      return;
    }

    setSubmitting(true);
    setError("");
    setResult(null);

    try {
      const payload = buildPayload(form);
      const response = await fetch("/api/imports", {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(payload),
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "Import failed.");
      }

      setResult(data);
    } catch (submitError) {
      setError(submitError.message || "Import failed.");
    } finally {
      setSubmitting(false);
    }
  }

  function handleReset() {
    setForm(initialForm);
    setResult(null);
    setError("");
    setCopied(false);
    setUploadingPrivateKey(false);
    setUploadedPrivateKeyName("");
  }

  async function handlePrivateKeyUpload(event) {
    const file = event.target.files?.[0];

    if (!file) {
      updateField("sftpPrivateKeyPath", "");
      setUploadedPrivateKeyName("");
      return;
    }

    setUploadingPrivateKey(true);
    setError("");

    try {
      const formData = new FormData();
      formData.append("privateKey", file);

      const response = await fetch("/api/imports/private-key", {
        method: "POST",
        body: formData,
      });

      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.error || "Private key upload failed.");
      }

      updateField("sftpPrivateKeyPath", data.privateKeyPath || "");
      setUploadedPrivateKeyName(data.fileName || file.name);
    } catch (uploadError) {
      updateField("sftpPrivateKeyPath", "");
      setUploadedPrivateKeyName("");
      setError(uploadError.message || "Private key upload failed.");
    } finally {
      setUploadingPrivateKey(false);
    }
  }

  async function handleCopyLink() {
    const nexusUrl = result?.nexus?.url;
    if (!nexusUrl) {
      return;
    }

    try {
      await navigator.clipboard.writeText(nexusUrl);
      setCopied(true);
      window.setTimeout(() => setCopied(false), 1800);
    } catch {
      setError("Could not copy the Nexus link.");
    }
  }

  const activeSource = sourceOptions.find((option) => option.value === form.sourceType);

  return (
    <div className="min-h-screen bg-[radial-gradient(circle_at_top,_#f8fafc,_#e2e8f0_55%,_#cbd5e1)] p-6 md:p-10">
      <div className="mx-auto max-w-6xl">
        <div className="mb-2 flex flex-col gap-2 lg:flex-row lg:items-center lg:justify-between">
          <div>
            <h1 className="text-3xl font-bold tracking-tight text-slate-950 md:text-4xl">
              ArtifactFlow
            </h1>
            <p className="mt-2 max-w-2xl text-sm leading-6 text-slate-600">
              Import a package from NFS/SFTP/Drive/One drive, publish it into Nexus, and return a
              download-ready link.
            </p>
          </div>
          <img
            src={anbLogo}
            alt="ANB logo"
            className="self-start w-full max-w-[120px] object-contain md:max-w-[150px] lg:self-auto"
          />
        </div>

        <div className="grid gap-6 xl:grid-cols-[1.7fr_0.9fr]">
          <div className="rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-slate-300/40 backdrop-blur md:p-8">
            <div className="mb-8">
              <h2 className="text-xl font-semibold text-slate-950">Import Form</h2>
              <p className="mt-2 text-sm text-slate-500">
                Only the backend-supported sources are shown here so the UI stays in sync with the
                Spring service.
              </p>
            </div>

            <div className="space-y-6">
              <div className="grid gap-4 md:grid-cols-2">
                {sourceOptions.map((option) => (
                  <SourceCard
                    key={option.value}
                    option={option}
                    active={form.sourceType === option.value}
                    onClick={() => updateSourceType(option.value)}
                  />
                ))}
              </div>

              <div className="grid gap-4 md:grid-cols-2">
                <div>
                  <label className="mb-2 block text-sm font-medium text-slate-700">
                    Package Name
                  </label>
                  <input
                    type="text"
                    value={form.packageName}
                    onChange={(event) => updateField("packageName", event.target.value)}
                    placeholder="my-application"
                    className="w-full rounded-2xl border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-slate-900"
                  />
                </div>

                <div>
                  <label className="mb-2 block text-sm font-medium text-slate-700">Version</label>
                  <input
                    type="text"
                    value={form.version}
                    onChange={(event) => updateField("version", event.target.value)}
                    placeholder="1.0.0"
                    className="w-full rounded-2xl border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-slate-900"
                  />
                </div>
              </div>

              <div className="grid gap-4 md:grid-cols-2">
                <div>
                  <label className="mb-2 block text-sm font-medium text-slate-700">
                    Target Repository
                  </label>
                  <select
                    value={form.nexusRepository}
                    onChange={(event) => updateField("nexusRepository", event.target.value)}
                    className="w-full rounded-2xl border border-slate-300 bg-white px-4 py-3 text-sm outline-none transition focus:border-slate-900"
                  >
                    {repoOptions.map((item) => (
                      <option key={item} value={item}>
                        {item}
                      </option>
                    ))}
                  </select>
                </div>

                <div>
                  <label className="mb-2 block text-sm font-medium text-slate-700">
                    Nexus Target Path
                  </label>
                  <input
                    type="text"
                    value={form.nexusPath}
                    onChange={(event) => updateField("nexusPath", event.target.value)}
                    placeholder="Optional: releases/app/1.0.0/app.zip"
                    className="w-full rounded-2xl border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-slate-900"
                  />
                </div>
              </div>

              {form.sourceType === "nfs" ? (
                <div className="rounded-3xl border border-emerald-200 bg-emerald-50/80 p-5">
                  <h3 className="text-sm font-semibold uppercase tracking-[0.2em] text-emerald-700">
                    NFS Details
                  </h3>
                  <div className="mt-4">
                    <label className="mb-2 block text-sm font-medium text-slate-700">
                      Relative Path Inside Mounted NFS Root
                    </label>
                    <input
                      type="text"
                      value={form.nfsPath}
                      onChange={(event) => updateField("nfsPath", event.target.value)}
                      placeholder="shared/sample.txt"
                      className="w-full rounded-2xl border border-emerald-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-emerald-500"
                    />
                    <p className="mt-2 text-sm leading-6 text-emerald-800/80">
                      Example: <span className="font-medium">shared/sample.txt</span>
                    </p>
                    <p className="mt-1 text-sm leading-6 text-emerald-800/80">
                      The NFS export should be mounted once into the server or OpenShift pod, and
                      this field should point to a file inside that mounted root.
                    </p>
                  </div>
                </div>
              ) : (
                <div className="rounded-3xl border border-sky-200 bg-sky-50/80 p-5">
                  <h3 className="text-sm font-semibold uppercase tracking-[0.2em] text-sky-700">
                    SFTP Details
                  </h3>
                  <div className="mt-4 grid gap-4 md:grid-cols-2">
                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">Host</label>
                      <input
                        type="text"
                        value={form.sftpHost}
                        onChange={(event) => updateField("sftpHost", event.target.value)}
                        placeholder="sftp.example.com"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>

                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">Port</label>
                      <input
                        type="number"
                        value={form.sftpPort}
                        onChange={(event) => updateField("sftpPort", event.target.value)}
                        placeholder="22"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>

                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">
                        Username
                      </label>
                      <input
                        type="text"
                        value={form.sftpUsername}
                        onChange={(event) => updateField("sftpUsername", event.target.value)}
                        placeholder="svc_user"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>

                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">
                        Password
                      </label>
                      <input
                        type="password"
                        value={form.sftpPassword}
                        onChange={(event) => updateField("sftpPassword", event.target.value)}
                        placeholder="Optional if using private key"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>

                    <div className="md:col-span-2">
                      <label className="mb-2 block text-sm font-medium text-slate-700">
                        Remote Path
                      </label>
                      <input
                        type="text"
                        value={form.sftpRemotePath}
                        onChange={(event) => updateField("sftpRemotePath", event.target.value)}
                        placeholder="/incoming/app.zip"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>

                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">
                        Upload private key
                        <span className="ml-1 italic">(sensitive, use only if necessary)</span>
                      </label>
                      <label className="flex cursor-pointer items-center justify-center rounded-2xl border border-dashed border-sky-300 bg-white px-4 py-3 text-sm font-medium text-sky-700 transition hover:border-sky-500 hover:bg-sky-50">
                        <input
                          type="file"
                          accept=".pem,.ppk,.key,.rsa,.txt"
                          onChange={handlePrivateKeyUpload}
                          className="sr-only"
                        />
                        {uploadingPrivateKey ? "Uploading..." : "Choose private key file"}
                      </label>
                      <p className="mt-2 min-h-6 text-sm text-slate-500">
                        {uploadedPrivateKeyName
                          ? `Uploaded: ${uploadedPrivateKeyName}`
                          : "No private key file uploaded"}
                      </p>
                    </div>

                    <div>
                      <label className="mb-2 block text-sm font-medium text-slate-700">
                        Override File Name
                      </label>
                      <input
                        type="text"
                        value={form.sftpFileName}
                        onChange={(event) => updateField("sftpFileName", event.target.value)}
                        placeholder="Optional"
                        className="w-full rounded-2xl border border-sky-200 bg-white px-4 py-3 text-sm outline-none transition focus:border-sky-500"
                      />
                    </div>
                  </div>
                </div>
              )}

              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Notes</label>
                <textarea
                  rows={4}
                  value={form.notes}
                  onChange={(event) => updateField("notes", event.target.value)}
                  placeholder="Optional import notes"
                  className="w-full rounded-2xl border border-slate-300 px-4 py-3 text-sm outline-none transition focus:border-slate-900"
                />
              </div>

              <div className="grid gap-3 md:grid-cols-2">
                <label className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-700">
                  <input
                    type="checkbox"
                    checked={form.exposeEndpoint}
                    onChange={(event) => updateField("exposeEndpoint", event.target.checked)}
                    className="h-4 w-4 rounded"
                  />
                  Expose endpoint after upload
                </label>

                <label className="flex items-center gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-700">
                  <input
                    type="checkbox"
                    checked={form.validateChecksum}
                    onChange={(event) => updateField("validateChecksum", event.target.checked)}
                    className="h-4 w-4 rounded"
                  />
                  Store checksum
                </label>
              </div>

              {error ? (
                <div className="rounded-2xl border border-rose-200 bg-rose-50 px-4 py-3 text-sm text-rose-700">
                  {error}
                </div>
              ) : null}

              <div className="flex flex-wrap gap-3 pt-2">
                <button
                  type="button"
                  onClick={handleSubmit}
                  disabled={submitting}
                  className="rounded-2xl bg-slate-950 px-5 py-3 text-sm font-medium text-white shadow-sm transition hover:opacity-90 disabled:cursor-not-allowed disabled:opacity-60"
                >
                  {submitting ? "Submitting..." : "Submit Package"}
                </button>
                <button
                  type="button"
                  onClick={handleReset}
                  className="rounded-2xl border border-slate-300 bg-white px-5 py-3 text-sm font-medium text-slate-700 transition hover:bg-slate-50"
                >
                  Reset
                </button>
              </div>
            </div>
          </div>

          <div className="space-y-6">
            <div className="rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-slate-300/40 backdrop-blur">
              <h3 className="text-lg font-semibold text-slate-950">Active Source</h3>
              <div className="mt-4 rounded-2xl border border-slate-200 bg-slate-50 p-4">
                <p className="text-sm font-semibold text-slate-900">{activeSource?.label}</p>
                <p className="mt-2 text-sm leading-6 text-slate-600">{activeSource?.description}</p>
              </div>
              <div className="mt-4 text-sm leading-6 text-slate-600">
                Use this section to confirm which source type is currently selected before you submit.
              </div>
            </div>

            <div className="rounded-[28px] border border-white/70 bg-white/90 p-6 shadow-xl shadow-slate-300/40 backdrop-blur">
              <h3 className="text-lg font-semibold text-slate-950">Import Result</h3>

              {result ? (
                <div className="mt-4 space-y-4">
                  <div className="rounded-2xl bg-slate-950 p-4 text-sm text-slate-100">
                    <div className="flex items-center justify-between gap-3">
                      <p className="font-medium">Nexus Link</p>
                      <button
                        type="button"
                        onClick={handleCopyLink}
                        className="rounded-xl border border-slate-700 bg-slate-800 px-3 py-1.5 text-xs font-medium text-slate-100 transition hover:bg-slate-700"
                      >
                        {copied ? "Copied" : "Copy"}
                      </button>
                    </div>
                    <p className="mt-2 break-all text-slate-300">
                      {result.nexus?.url || "Nexus link unavailable"}
                    </p>
                    {result.nexus?.url ? (
                      <a
                        href={result.nexus.url}
                        target="_blank"
                        rel="noreferrer"
                        className="mt-3 inline-flex text-sm font-medium text-sky-300 underline underline-offset-4"
                      >
                        Click here
                      </a>
                    ) : null}
                  </div>

                  <div className="rounded-2xl border border-slate-200 bg-slate-50 p-4 text-sm text-slate-700">
                    <p>
                      <span className="font-medium text-slate-900">Package:</span> {result.packageName}{" "}
                      {result.version}
                    </p>
                    <p className="mt-2 break-all">
                      <span className="font-medium text-slate-900">Nexus URL:</span>{" "}
                      {result.nexus?.url}
                    </p>
                    <p className="mt-2 break-all">
                      <span className="font-medium text-slate-900">Checksum:</span>{" "}
                      {result.checksumSha256}
                    </p>
                    <p className="mt-2">
                      <span className="font-medium text-slate-900">Repository:</span>{" "}
                      {result.nexus?.repository}
                    </p>
                    <p className="mt-2">
                      <span className="font-medium text-slate-900">Path:</span> {result.nexus?.path}
                    </p>
                  </div>
                </div>
              ) : (
                <div className="mt-4 rounded-2xl border border-dashed border-slate-300 bg-slate-50 px-4 py-5 text-sm leading-6 text-slate-500">
                  Submit an import to see the returned package endpoint, Nexus path, and checksum here.
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
