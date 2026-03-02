package com.example.pack_ai_gen_photos.user;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.pack_ai_gen_photos.exception.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final com.example.pack_ai_gen_photos.project.ProjectRepository projectRepository;
    private final com.example.pack_ai_gen_photos.processedphoto.ProcessedPhotoRepository processedPhotoRepository;

    public User create(String displayName) {
        return userRepository.create(displayName);
    }

    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "User with id " + id + " not found"
                ));
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public void delete(Long id) {
        getById(id);
        // Cascade: soft-delete projects, hard-delete processed_photos
        processedPhotoRepository.deleteByUserId(id);
        projectRepository.softDeleteByUserId(id);
        userRepository.delete(id);
    }
}
