import { useEffect, useState } from "react";

const MAX_FILE_SIZE = 20 * 1024 * 1024;

const detectorCards = [
  {
    key: "metadataScore",
    title: "Metadata",
    description: "Camera and editing traces",
    getDetail: (result) => {
      const metadata = result.metadata ?? {};
      const camera = metadata.hasCameraInfo ? "Camera info found" : "No camera info";
      const exif = metadata.hasExif ? "EXIF data found" : "No EXIF data";
      return `${camera} · ${exif}`;
    },
  },
  {
    key: "elaPenalty",
    title: "Error level",
    description: "Recompression differences",
    getDetail: (result) =>
      Number.isFinite(result.ela?.elaMeanDiff)
        ? `Mean difference ${formatNumber(result.ela.elaMeanDiff)}`
        : result.ela?.elaError || "Compression comparison",
    isPenalty: true,
  },
  {
    key: "noiseScore",
    title: "Noise texture",
    description: "Image texture characteristics",
    getDetail: (result) =>
      Number.isFinite(result.noise?.laplacianVariance)
        ? `Variance ${formatNumber(result.noise.laplacianVariance)}`
        : result.noise?.noiseError || "Texture analysis",
  },
  {
    key: "jpegScore",
    title: "JPEG structure",
    description: "Compression and file structure",
    getDetail: (result) =>
      result.jpegResults?.jpegFlags?.trim() ||
      result.jpegResults?.jpegError ||
      (result.jpegResults?.jpegIsJpeg ? "JPEG structure found" : "Compression analysis"),
  },
];

function formatNumber(value) {
  return Number(value).toFixed(2);
}

function scoreTone(score) {
  if (score >= 0.65) return "positive";
  if (score >= 0.4) return "caution";
  return "negative";
}

function UploadIcon() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true">
      <path d="M12 16V4m0 0L7.5 8.5M12 4l4.5 4.5M5 14v4.5A1.5 1.5 0 0 0 6.5 20h11a1.5 1.5 0 0 0 1.5-1.5V14" />
    </svg>
  );
}

function App() {
  const [file, setFile] = useState(null);
  const [previewUrl, setPreviewUrl] = useState("");
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const [isAnalyzing, setIsAnalyzing] = useState(false);
  const [isDragging, setIsDragging] = useState(false);
  const [exitNotice, setExitNotice] = useState(false);

  useEffect(() => {
    if (!file) {
      setPreviewUrl("");
      return undefined;
    }

    const url = URL.createObjectURL(file);
    setPreviewUrl(url);
    return () => URL.revokeObjectURL(url);
  }, [file]);

  function chooseFile(nextFile) {
    setError("");
    setResult(null);

    if (!nextFile) return;
    if (!nextFile.type.startsWith("image/")) {
      setFile(null);
      setError("Choose an image file to continue.");
      return;
    }
    if (nextFile.size > MAX_FILE_SIZE) {
      setFile(null);
      setError("This image is larger than the 20 MB upload limit.");
      return;
    }

    setFile(nextFile);
  }

  async function analyzeImage(event) {
    event.preventDefault();
    if (!file || isAnalyzing) return;

    setIsAnalyzing(true);
    setError("");
    setResult(null);

    const formData = new FormData();
    formData.append("file", file);

    try {
      const response = await fetch("/api/analyze", {
        method: "POST",
        body: formData,
      });
      const body = await response.text();

      if (!response.ok) {
        throw new Error(body || `Analysis failed (${response.status}).`);
      }

      setResult(JSON.parse(body));
    } catch (requestError) {
      setError(
        requestError instanceof SyntaxError
          ? "The API returned an unreadable response. Please try again."
          : requestError.message || "Could not reach the analysis API.",
      );
    } finally {
      setIsAnalyzing(false);
    }
  }

  function exitApp() {
    window.close();
    setExitNotice(true);
  }

  const score = result?.authenticityScore;
  const scoreClass = Number.isFinite(score) ? scoreTone(score) : "";

  return (
    <main className="app-shell">
      <header className="topbar">
        <a className="brand" href="/" aria-label="JIAA home">
          <span className="brand-mark">J</span>
          <span>JIAA</span>
        </a>
        <span className="topbar-label">IMAGE AUTHENTICITY ANALYSIS</span>
        <div className="topbar-actions">
          <span className="api-status">API TARGET · localhost:8080</span>
          <button className="exit-button" type="button" onClick={exitApp}>
            <svg viewBox="0 0 24 24" aria-hidden="true">
              <path d="M14 4h6v6m0-6-9 9m6 0v7H4V7h7" />
            </svg>
            Exit
          </button>
        </div>
      </header>
      {exitNotice && (
        <p className="exit-notice" role="status">
          Your browser blocked closing this tab. Close it using the tab's close button.
        </p>
      )}

      <section className="intro">
        <div className="eyebrow"><span /> IMAGE FORENSICS, MADE CLEAR</div>
        <h1>Look closer.<br /><span>Know the signals.</span></h1>
        <p>
          Explore the details behind an image with a set of forensic-style checks.
          Upload a file to see its analysis.
        </p>
      </section>

      <section className="workspace" aria-label="Image analysis workspace">
        <form className="upload-panel panel" onSubmit={analyzeImage}>
          <div className="panel-heading">
            <div>
              <span className="section-index">01</span>
              <h2>Choose an image</h2>
            </div>
            <span className="file-limit">UP TO 20 MB</span>
          </div>

          <label
            className={`dropzone${isDragging ? " is-dragging" : ""}${file ? " has-file" : ""}`}
            onDragOver={(event) => {
              event.preventDefault();
              setIsDragging(true);
            }}
            onDragLeave={(event) => {
              if (!event.currentTarget.contains(event.relatedTarget)) setIsDragging(false);
            }}
            onDrop={(event) => {
              event.preventDefault();
              setIsDragging(false);
              chooseFile(event.dataTransfer.files[0]);
            }}
          >
            <input
              type="file"
              accept="image/*"
              onChange={(event) => {
                chooseFile(event.target.files[0]);
                event.target.value = "";
              }}
            />
            {previewUrl ? (
              <img className="image-preview" src={previewUrl} alt="Selected image preview" />
            ) : (
              <span className="upload-icon"><UploadIcon /></span>
            )}
            <span className="dropzone-title">
              {file ? file.name : "Drop an image here"}
            </span>
            <span className="dropzone-caption">
              {file ? `${(file.size / (1024 * 1024)).toFixed(2)} MB · ` : "or "}
              <span>browse files</span>
            </span>
            <span className="supported-formats">JPG · PNG · WEBP · and more</span>
          </label>

          {error && <p className="error-message" role="alert">{error}</p>}

          <button className="analyze-button" type="submit" disabled={!file || isAnalyzing}>
            {isAnalyzing ? (
              <>
                <span className="spinner" />
                Analyzing image…
              </>
            ) : (
              <>
                Analyze image
                <span aria-hidden="true">→</span>
              </>
            )}
          </button>
          <p className="privacy-note">Your image is sent to the local analysis API for processing.</p>
        </form>

        <section className={`results-panel panel${result ? " has-result" : ""}`} aria-live="polite">
          {!result ? (
            <div className="empty-state">
              <div className="empty-art" aria-hidden="true">
                <span className="art-frame" />
                <span className="art-sun" />
                <span className="art-mountain art-mountain-back" />
                <span className="art-mountain art-mountain-front" />
                <span className="art-sparkle">✳</span>
              </div>
              <span className="section-index">02</span>
              <h2>{isAnalyzing ? "Reading image signals" : "Your results will appear here"}</h2>
              <p>
                {isAnalyzing
                  ? "Running metadata, compression, and texture checks."
                  : "Upload an image and run an analysis to explore its detector results."}
              </p>
              <div className="detector-list">
                <span>Metadata</span><span>Error level</span><span>Noise texture</span><span>JPEG structure</span>
              </div>
            </div>
          ) : (
            <div className="analysis-results">
              <div className="results-heading">
                <div>
                  <span className="section-index">02</span>
                  <h2>Analysis overview</h2>
                </div>
                <span className="result-badge"><span /> COMPLETE</span>
              </div>

              <div className={`score-card ${scoreClass}`}>
                <div className="score-copy">
                  <span className="score-label">AUTHENTICITY SCORE</span>
                  <strong>{Number.isFinite(score) ? `${Math.round(score * 100)}%` : "—"}</strong>
                  <span className="score-footnote">Combined detector estimate</span>
                </div>
                <div className="score-ring" style={{ "--score": `${Math.max(0, Math.min(1, score || 0)) * 100}%` }}>
                  <span>{Number.isFinite(score) ? Math.round(score * 100) : "—"}</span>
                </div>
              </div>

              {result.reasoning && (
                <div className="reasoning">
                  <span className="reasoning-icon" aria-hidden="true">✳</span>
                  <div>
                    <span className="reasoning-label">WHAT THE SIGNALS SAY</span>
                    <p>{result.reasoning}</p>
                  </div>
                </div>
              )}

              <div className="detector-grid">
                {detectorCards.map((detector) => {
                  const value = result[detector.key];
                  const normalized = Number.isFinite(value)
                    ? Math.max(0, Math.min(1, value))
                    : 0;
                  return (
                    <article
                      className={`detector-card${detector.isPenalty ? " is-penalty" : ""}`}
                      key={detector.key}
                    >
                      <div className="detector-topline">
                        <span className="detector-indicator" />
                        <span className="detector-value">
                          {Number.isFinite(value) ? formatNumber(value) : "—"}
                        </span>
                      </div>
                      <h3>{detector.title}</h3>
                      <p>{detector.description}</p>
                      <div className="meter" aria-hidden="true">
                        <span style={{ width: `${normalized * 100}%` }} />
                      </div>
                      <span className="detector-detail">{detector.getDetail(result)}</span>
                    </article>
                  );
                })}
              </div>

              <details className="raw-details">
                <summary>View full detector data</summary>
                <pre>{JSON.stringify(result, null, 2)}</pre>
              </details>
              <p className="disclaimer">
                These are heuristic signals, not proof of authenticity. Review the image and context too.
              </p>
            </div>
          )}
        </section>
      </section>

      <footer className="page-footer">
        <span>JIAA <span className="footer-divider">/</span> JAVA IMAGE AUTHENTICITY ANALYZER</span>
        <span>Forensic-style indicators, not a definitive verdict.</span>
      </footer>
    </main>
  );
}

export default App;
