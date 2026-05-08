package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Tags;
import au.edu.rmit.sept.webapp.repositories.TagsRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TagsServiceImpl implements TagsService {

    private final TagsRepository tagsRepository;

    public TagsServiceImpl(TagsRepository tagsRepository) {
        this.tagsRepository = tagsRepository;
    }

    @Override
    public Tags addTag(long eventId, String tagName) {
        if (tagName == null) return null;
        String normalized = tagName.trim().toLowerCase();
        if (normalized.isEmpty()) return null;

        // repository.save will upsert master and link event -> master (and avoid duplicate link)
        return tagsRepository.save(new Tags(0, eventId, normalized));
    }

    @Override
    public List<Tags> getTagsForEvent(long eventId) {
        return tagsRepository.findByEventId(eventId);
    }

    @Override
    public void deleteTagsForEvent(long eventId) {
        tagsRepository.deleteByEventId(eventId);
    }

    @Override
    public List<String> getAllTags() {
        return tagsRepository.findAllTagNames();
    }
}