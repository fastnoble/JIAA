📸 JIAA — Java Image Authenticity Analyzer
A lightweight Spring Boot service for analyzing the authenticity of images using metadata inspection, 
Error Level Analysis (ELA), noise analysis, JPEG compression analysis and a reasoning engine that produces human‑readable explanations.

This project is currently a backend‑only REST service with no UI and no deployment target.
It is intended for local experimentation, learning, and future expansion.

Note: This tool is designed for photographic images. Cartoon-style illustrations (AI-generated or human-made) are not supported 
and may be incorrectly classified as authentic.

🚀 Features
🔍 Image Analysis Pipeline
The service evaluates an uploaded image using three detectors:

MetadataDetector — extracts EXIF metadata and computes a metadata score

ELADetector — performs Error Level Analysis to detect potential tampering

NoiseDetector — analyzes noise patterns for inconsistencies

JPEGCompressionDetector - analyzes the internal compression structure of a JPEG image
                          to identify signs of manipulation, recompression, or synthetic generation.
                          JPEG files store their compression settings in quantization tables, which define how much detail is preserved 
                          or discarded during encoding. These tables act like a fingerprint of the device or software that produced the image.

Each detector contributes to an overall authenticity score, weighted as:

Detector	        Weight
Metadata	        0.2
ELA	                0.0 --Disabled for now due to inconsistencies in test results
Noise	            0.6
JPEG Compression    0.2


🧠 Reasoning Engine
After scoring, the service generates a detailed, English‑language explanation describing:

metadata completeness

compression anomalies

noise characteristics

overall authenticity interpretation

⚠️ Robust Error Handling
A GlobalExceptionHandler maps common errors to clean HTTP responses:

IllegalArgumentException → 400 Bad Request

ImageReadException → 400 Bad Request

FileConversionException → 500 Internal Server Error

Any other exception → 500 Internal Server Error

🧪 Comprehensive Test Coverage
Includes tests for:

detector integration

authenticity score calculation

reasoning engine output

exception handling via MockMvc

boundary conditions and fallback logic

📦 Project Structure
Code
jiaa/
 └── src/
     ├── main/java/com/benjamin/jiaa/jiaa/
     │   ├── analysis/detectors/   # ELA, metadata, noise detectors
     │   ├── exception/            # Custom exceptions + global handler
     │   ├── model/                # AnalysisResult DTO
     │   ├── reasoning/            # ReasoningEngine
     │   └── service/              # ImageAnalysisService
     └── test/java/com/benjamin/jiaa/jiaa/
         ├── service/              # Service tests
         └── exception/            # GlobalExceptionHandler tests
🛠️ Requirements
Java 17+

Maven 3+

Spring Boot 3.x

Any IDE (IntelliJ recommended)

▶️ Running the Service
Clone the repository:

bash
git clone https://github.com/your-username/jiaa.git
cd jiaa
Build and run:

bash
mvn clean spring-boot:run
The service will start on:

Code
http://localhost:8080
📤 Example Usage (cURL)
Analyze an image:

bash
curl -X POST -F "file=@your-image.jpg" http://localhost:8080/analyze
Response includes:

metadata score

ELA score

noise score

authenticity score

reasoning text

🧪 Running Tests
bash
mvn test
Tests include:

detector mocks

reasoning engine branches

exception handler behavior

image loading validation

📘 Future Plans
Add a simple UI (React or plain HTML)

Add more detectors (JPEG quantization, clone detection, AI‑generated image heuristics)

Add security once the service is hosted

Deploy to a cloud provider (Azure, AWS, or Render)