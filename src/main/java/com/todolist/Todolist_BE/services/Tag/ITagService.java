package com.todolist.Todolist_BE.services.Tag;

import java.util.List;
import java.util.UUID;

import com.todolist.Todolist_BE.requests.TagRequest;
import com.todolist.Todolist_BE.responses.TagResponse;

public interface ITagService {
    List<TagResponse> listTag(UUID userId);
    TagResponse createTag(UUID userId, TagRequest request);
    TagResponse updateTag(UUID userId, UUID id, TagRequest request);
    boolean deleteTag(UUID userId, UUID id);
}
