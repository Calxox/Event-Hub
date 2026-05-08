package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.ImageData;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface ImageService {
    void uploadImageForEvent(Long eventId, MultipartFile file) throws IOException;
    Optional<ImageData> getImage(Long id);
    List<ImageData> getImagesByEvent(Long eventId);
    void deleteImage(Long id);
    void deleteImagesByEvent(Long eventId);

}