package com.todolist.Todolist_BE.services.Tag;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.todolist.Todolist_BE.exceptions.ConflictException;
import com.todolist.Todolist_BE.exceptions.ResourceNotFoundException;
import com.todolist.Todolist_BE.models.Tag;
import com.todolist.Todolist_BE.repositories.ITagRepository;
import com.todolist.Todolist_BE.repositories.IUserRepository;
import com.todolist.Todolist_BE.requests.TagRequest;
import com.todolist.Todolist_BE.responses.TagResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TagService implements ITagService{
        
    private final ITagRepository iTagRepository;
    private final IUserRepository iUserRepository;
    
    @Override
    @Transactional(readOnly = true)
    public List<TagResponse> listTag(UUID userId) {
        return iTagRepository.findAllByUser(userId).stream()
                    .map(TagResponse::from)
                    .toList();
    }

    @Override
    @Transactional
    public TagResponse createTag(UUID userId, TagRequest request) {
        if (iTagRepository.existsByName(userId, request.getName().trim())) {
            throw new ConflictException("Thẻ '" + request.getName().trim() + "' đã tồn tại");
        }

        Tag tag = Tag.builder()
                .user(iUserRepository.getReferenceById(userId))
                .name(request.getName().trim())
                .build();
        return TagResponse.from(iTagRepository.save(tag));
    }

    @Override
    @Transactional
    public TagResponse updateTag(UUID userId, UUID id, TagRequest request) {
        Tag tag = iTagRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thẻ"));

        if (iTagRepository.existsByNameExcludingId(userId, request.getName().trim(), id)) {
            throw new ConflictException("Thẻ '" + request.getName().trim() + "' đã tồn tại");
        }

        tag.setName(request.getName().trim());
        return TagResponse.from(tag);
    }

    @Override
    @Transactional
    public boolean deleteTag(UUID userId, UUID id) {
        Tag tag = iTagRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thẻ"));
        iTagRepository.detachFromTasks(id);
        iTagRepository.delete(tag);

        return true;
    }
    
}
