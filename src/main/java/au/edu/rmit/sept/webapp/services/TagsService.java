package au.edu.rmit.sept.webapp.services;

import au.edu.rmit.sept.webapp.models.Tags;
import java.util.List;

public interface TagsService {
    Tags addTag(long eventId, String tagName);
    List<Tags> getTagsForEvent(long eventId);
    void deleteTagsForEvent(long eventId);
    List<String> getAllTags();
}
