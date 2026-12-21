package com.benjamin.jiaa.jiaa.service;

import com.benjamin.jiaa.jiaa.analysis.detectors.ELADetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.JPEGCompressionDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.MetadataDetector;
import com.benjamin.jiaa.jiaa.analysis.detectors.NoiseDetector;
import com.benjamin.jiaa.jiaa.exception.ImageReadException;
import com.benjamin.jiaa.jiaa.model.AnalysisResult;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ImageAnalysisServiceTest {

    private ImageAnalysisService service;

    private MetadataDetector metadataDetector;
    private ELADetector elaDetector;
    private NoiseDetector noiseDetector;
    private JPEGCompressionDetector jpegDetector;

    private MultipartFile multipartFile;

    private byte[] pngBytes;

    @BeforeEach
    void setup() throws Exception {
        metadataDetector = mock(MetadataDetector.class);
        elaDetector = mock(ELADetector.class);
        noiseDetector = mock(NoiseDetector.class);
        jpegDetector = mock(JPEGCompressionDetector.class);

        service = new ImageAnalysisService();

        // Inject mocks via reflection
        java.lang.reflect.Field mdField = ImageAnalysisService.class.getDeclaredField("metadataDetector");
        mdField.setAccessible(true);
        mdField.set(service, metadataDetector);

        java.lang.reflect.Field elaField = ImageAnalysisService.class.getDeclaredField("elaDetector");
        elaField.setAccessible(true);
        elaField.set(service, elaDetector);

        java.lang.reflect.Field noiseField = ImageAnalysisService.class.getDeclaredField("noiseDetector");
        noiseField.setAccessible(true);
        noiseField.set(service, noiseDetector);

        java.lang.reflect.Field jpegField = ImageAnalysisService.class.getDeclaredField("jpegCompressionDetector");
        jpegField.setAccessible(true);
        jpegField.set(service, jpegDetector);

        // Create a valid PNG in memory
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        pngBytes = baos.toByteArray();

        // Mock MultipartFile
        multipartFile = mock(MultipartFile.class);

        // CRITICAL: your service now calls getBytes()
        when(multipartFile.getBytes()).thenReturn(pngBytes);

        // Still needed for older logic
        when(multipartFile.getInputStream()).thenReturn(new ByteArrayInputStream(pngBytes));

        // Mock transferTo() to write PNG bytes to the temp file
        doAnswer(invocation -> {
            File f = invocation.getArgument(0);
            try (java.io.FileOutputStream out = new java.io.FileOutputStream(f)) {
                out.write(pngBytes);
            }
            return null;
        }).when(multipartFile).transferTo(any(File.class));
    }

    @Test
    void testAnalyzeImage_success() {
        Map<String, Object> metadataMap = new java.util.HashMap<String, Object>();
        metadataMap.put("metadataScore", 0.5);
        when(metadataDetector.analyze(any(File.class))).thenReturn(metadataMap);

        Map<String, Object> elaMap = new java.util.HashMap<String, Object>();
        elaMap.put("elaPenalty", 0.0);
        when(elaDetector.analyze(any(File.class))).thenReturn(elaMap);

        Map<String, Object> noiseMap = new java.util.HashMap<String, Object>();
        noiseMap.put("noiseScore", 0.6);
        when(noiseDetector.analyze(any(File.class))).thenReturn(noiseMap);

        Map<String, Object> jpegMap = new java.util.HashMap<String, Object>();
        jpegMap.put("jpegScore", 0.4);
        when(jpegDetector.analyze(any(File.class))).thenReturn(jpegMap);

        AnalysisResult result = service.analyzeImage(multipartFile);

        assertNotNull(result);

        assertEquals(0.5, result.getMetadataScore());
        assertEquals(0.0, result.getElaPenalty());
        assertEquals(0.6, result.getNoiseScore());
        assertEquals(0.4, result.getJpegScore());

        double expected =
                (0.5 * 0.2) +
                (0.0 * -1.0) +
                (0.6 * 0.6) +
                (0.4 * 0.2);

        assertEquals(expected, result.getAuthenticityScore(), 0.0001);

        assertNotNull(result.getReasoning());
        assertFalse(result.getReasoning().trim().isEmpty());
    }

    @Test
    void testAnalyzeImage_missingMetadataScore_usesFallback() {
        when(metadataDetector.analyze(any(File.class))).thenReturn(new java.util.HashMap<String, Object>());

        Map<String, Object> elaMap = new java.util.HashMap<String, Object>();
        elaMap.put("elaPenalty", 0.3);
        when(elaDetector.analyze(any(File.class))).thenReturn(elaMap);

        Map<String, Object> noiseMap = new java.util.HashMap<String, Object>();
        noiseMap.put("noiseScore", 0.4);
        when(noiseDetector.analyze(any(File.class))).thenReturn(noiseMap);

        Map<String, Object> jpegMap = new java.util.HashMap<String, Object>();
        jpegMap.put("jpegScore", 0.5);
        when(jpegDetector.analyze(any(File.class))).thenReturn(jpegMap);

        AnalysisResult result = service.analyzeImage(multipartFile);

        assertEquals(1.0, result.getMetadataScore());
    }

    @Test
    void testAnalyzeImage_invalidImage_throwsException() throws Exception {
        MultipartFile badFile = mock(MultipartFile.class);
        when(badFile.getBytes()).thenReturn(new byte[]{1,2,3});
        when(badFile.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[]{1,2,3}));

        assertThrows(ImageReadException.class, () -> service.analyzeImage(badFile));
    }

    @Test
    void testAnalyzeImage_multipartReadFailure_throwsImageReadException() throws Exception {
        MultipartFile unreadable = mock(MultipartFile.class);
        when(unreadable.getBytes()).thenThrow(new IOException("read failed"));

        ImageReadException exception = assertThrows(
                ImageReadException.class,
                () -> service.analyzeImage(unreadable)
        );

        assertTrue(exception.getMessage().contains("Failed to read image bytes"));
    }

    @Test
    void testComputeAuthenticityScore_correctMath() {
        AnalysisResult r = new AnalysisResult();
        r.setMetadataScore(0.2);
        r.setElaPenalty(0.0);
        r.setNoiseScore(0.8);
        r.setJpegScore(0.4);

        double expected =
                (0.2 * 0.2) +
                (0.0 * -1.0) +
                (0.8 * 0.6) +
                (0.4 * 0.2);

        double actual = invokeComputeScore(service, r);
        assertEquals(expected, actual, 0.0001);
    }

    private double invokeComputeScore(ImageAnalysisService svc, AnalysisResult r) {
        try {
            java.lang.reflect.Method m = ImageAnalysisService.class.getDeclaredMethod(
                    "computeAuthenticityScore",
                    AnalysisResult.class
            );
            m.setAccessible(true);
            return (double) m.invoke(svc, r);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}