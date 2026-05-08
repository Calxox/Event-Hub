package au.edu.rmit.sept.webapp.controllers;


import au.edu.rmit.sept.webapp.models.ImageData;
import au.edu.rmit.sept.webapp.services.ImageService;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/events")
public class ImageController {

    private final ImageService service;

    public ImageController(ImageService service) {
        this.service = service;
    }

    // ----------------------------
    // Upload image for a given event
    // ----------------------------
    @PostMapping("/{eventId}/upload-image")
    public String uploadImage(@PathVariable Long eventId,
                              @RequestParam("file") MultipartFile file,
                              Model model) {
        try {
            String contentType = file.getContentType();

            // ✅ Allow only PNG and JPEG
            if (contentType == null ||
                    !(contentType.equals("image/png") || contentType.equals("image/jpeg"))) {
                model.addAttribute("errorMessage", "Only PNG and JPEG files are allowed.");
                return "events/eventImages"; // stay on the same page with error
            }

            service.uploadImageForEvent(eventId, file);
            model.addAttribute("successMessage", "Image uploaded successfully!");
        } catch (IOException e) {
            model.addAttribute("errorMessage", "Failed to upload image: " + e.getMessage());
        }

        // Redirect back to the same event’s image page
        return "redirect:/events/" + eventId + "/images-page";
    }


    // ----------------------------
    // View all images page (Thymeleaf)
    // ----------------------------
    @GetMapping("/{eventId}/images-page")
    public String viewImagesPage(@PathVariable Long eventId, Model model) {
        List<ImageData> images = service.getImagesByEvent(eventId);
        model.addAttribute("images", images);
        model.addAttribute("eventId", eventId);
        return "events/eventImages"; // include the folder name
    }


    // ----------------------------
    // Get all images as JSON (optional API)
    // ----------------------------
    @GetMapping("/{eventId}/images")
    @ResponseBody
    public List<ImageData> getImagesJson(@PathVariable Long eventId) {
        return service.getImagesByEvent(eventId);
    }

    // ----------------------------
    // Get specific image binary
    // ----------------------------
    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Long imageId) {
        Optional<ImageData> optionalImage = service.getImage(imageId);
        if (optionalImage.isPresent()) {
            ImageData image = optionalImage.get();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + image.name() + "\"")
                    .contentType(MediaType.IMAGE_JPEG) // change to IMAGE_PNG if needed
                    .body(image.data());
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @PostMapping("/{eventId}/delete-image/{imageId}")
    public String deleteImage(@PathVariable Long eventId,
                              @PathVariable Long imageId,
                              Model model) {
        try {
            service.deleteImage(imageId);
            model.addAttribute("successMessage", "Image deleted successfully!");
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Failed to delete image: " + e.getMessage());
        }

        return "redirect:/events/" + eventId + "/images-page";
    }
}
