# JIAA — Java Image Authenticity Analyzer

JIAA is a Spring Boot image authenticity analysis service that evaluates uploaded images with a set of forensic-style detectors and returns a structured analysis result plus a human-readable explanation.

The project is currently a backend service focused on local analysis workflows, Kafka-powered asynchronous processing, and webhook callback delivery. It is designed for experimentation and extension rather than as a deployed production-facing product.


## What the project analyzes

The service accepts an uploaded image and runs a detector pipeline that inspects:

- image metadata and file provenance indicators
- possible image manipulation by comparing recompressed image differences
- texture and noise characteristics that may hint at synthetic or heavily edited content
- JPEG compression structure and file-size/quality indicators

Each detector contributes to the final result object returned by the service.

## Detector summary

### MetadataDetector
Uses metadata extraction to inspect EXIF, camera information, and software or modification indicators in image files. It is used to detect whether an image carries metadata commonly associated with a real device capture or whether the file appears to have been edited or altered.

### ELADetector
Performs Error Level Analysis by comparing an image with a recompressed version and measuring the level of discrepancy. It is used to surface regions or files that may have been tampered with or recompressed in a suspicious way.

### NoiseDetector
Analyzes the image’s noise and texture pattern using a Laplacian variance estimate. It is used to detect unusually low or inconsistent texture that may suggest smoothing, synthetic generation, or heavy editing.

### JPEGCompressionDetector
Inspects JPEG structure and compression-related signals such as file size, resolution, and JPEG metadata. It is used to identify signs of recompression, excessive compression, missing JPEG structure, or patterns that may suggest synthetic or manipulated generation.

## Reasoning engine

The service also includes a reasoning layer that converts detector findings into a readable explanation. The reasoning engine collects evidence from each detector and produces a short summary describing the likely authenticity signals in the image.

## API flow

The project exposes:

- `POST /api/analyze` for synchronous image analysis
- `POST /api/analyze/async` for asynchronous analysis using Kafka and a callback URL

The asynchronous flow sends an image request into Kafka, processes it in the consumer, and returns the result by posting the analysis to the configured webhook endpoint.

## Project structure

- `src/main/java/com/benjamin/jiaa/jiaa/controller` — REST endpoints
- `src/main/java/com/benjamin/jiaa/jiaa/service` — image analysis, Kafka producer, Kafka consumer, callback dispatch
- `src/main/java/com/benjamin/jiaa/jiaa/analysis/detectors` — metadata, ELA, noise, and JPEG compression detectors
- `src/main/java/com/benjamin/jiaa/jiaa/reasoning` — explanation generation
- `src/main/java/com/benjamin/jiaa/jiaa/exception` — application error handling
- `src/test/java/com/benjamin/jiaa/jiaa` — service and exception tests

## Runtime requirements

- Java 21+
- Maven 3+
- Node.js 18+ and npm (for the React frontend)
- Spring Boot 4.1.0
- OpenCV and metadata extraction libraries included through project dependencies

## Running locally

```bash
git clone https://github.com/your-username/jiaa.git
cd jiaa
mvn clean spring-boot:run
```

The service will start locally at:

http://localhost:8080

### React frontend

In a second terminal, start the React development server:

```bash
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (typically http://localhost:5173). The frontend proxies
`/api` requests to the Spring Boot service at `http://localhost:8080`. It supports
image preview and drag-and-drop upload, then displays the combined score, detector
signals, and full response data. The API accepts uploads up to 20 MB.

To create a production frontend bundle, run `npm run build` in `frontend`; the
generated static files are written to `frontend/dist`.

## Example usage

Synchronous request:

```bash
curl -X POST -F "file=@your-image.jpg" http://localhost:8080/api/analyze
```

The response contains the detector outputs and an authenticity reasoning summary.

## Testing

```bash
./mvnw verify
```

The test suite covers detector behavior, reasoning generation, service behavior, and error handling.
The verify build generates a JaCoCo coverage report at `target/site/jacoco/index.html`.

## Development approach

JIAA is a personal Java project developed to explore image analysis, REST API design, and asynchronous processing with Kafka. GitHub Copilot was used to assist with routine development tasks and Git operations. Architecture, implementation decisions, testing, and validation were performed by me.

## Notes

This project is intended for photographic images. Cartoon-style, illustration-style, or fully synthetic images may not be interpreted reliably by the current detector set.
