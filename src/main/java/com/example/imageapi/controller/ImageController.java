package com.example.imageapi.controller;

import com.example.imageapi.service.ImageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/images")
@CrossOrigin(origins = {
	    "http://localhost:5173",
	    "http://127.0.0.1:5173",
	    "http://localhost:3000",
	    "http://localhost:5500"
	})
public class ImageController {

    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generate(
            @RequestBody Map<String, String> request) {

        String prompt = request.get("prompt");

        if (prompt == null || prompt.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Prompt is required"));
        }

        if (prompt.length() > 10000) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Prompt is too long"));
        }

        try {
            String image = imageService.generateImage(prompt);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "image", "data:image/jpeg;base64," + image
            ));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of(
                            "success", false,
                            "error", "Image generation failed"
                    ));
        }
    }
}
