package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.ImageData;
import au.edu.rmit.sept.webapp.repositories.ImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class ImageServiceImpl implements ImageService {

    private final ImageRepository repository;

    public ImageServiceImpl(ImageRepository repository) {
        this.repository = repository;
    }

    @Override
    public void uploadImageForEvent(Long eventId, MultipartFile file) throws IOException {
        repository.save(file.getOriginalFilename(), file.getBytes(), eventId);
    }

    @Override
    public Optional<ImageData> getImage(Long id) {
        return repository.findById(id);
    }

    @Override
    public List<ImageData> getImagesByEvent(Long eventId) {
        return repository.findByEventId(eventId);
    }
    @Override
    public void deleteImage(Long id) {
        repository.deleteById(id);
    }
    @Override
    public void deleteImagesByEvent(Long eventId) {
        repository.deleteByEventId(eventId);
    }

}
