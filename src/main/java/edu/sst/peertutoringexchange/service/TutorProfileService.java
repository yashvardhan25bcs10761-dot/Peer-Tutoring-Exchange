package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.exception.ConflictException;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional
public class TutorProfileService {

    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) {
        this.repository = repository;
    }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        ensureEmailAvailable(request.email(), null);
        TutorProfile profile = new TutorProfile();
        profile.setName(request.name().trim());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setBio(request.bio());
        profile.setTags(cleanTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) {
        return toResponse(getProfile(id));
    }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = getProfile(id);
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name().trim());
        profile.setEmail(normalizeEmail(request.email()));
        profile.setBio(request.bio());
        profile.setTags(cleanTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = getProfile(id);
        if (request.name() != null) {
            if (request.name().isBlank()) throw new IllegalArgumentException("name must not be blank");
            profile.setName(request.name().trim());
        }
        if (request.email() != null) {
            ensureEmailAvailable(request.email(), id);
            profile.setEmail(normalizeEmail(request.email()));
        }
        if (request.bio() != null) profile.setBio(request.bio());
        if (request.tags() != null) profile.setTags(cleanTags(request.tags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new IllegalArgumentException("tag must not be blank");
        return repository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    private TutorProfile getProfile(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + id));
    }

    private void ensureEmailAvailable(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new ConflictException("Contact email is already in use");
            }
        });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Set<String> cleanTags(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) tags.stream().map(String::trim).filter(s -> !s.isEmpty()).forEach(result::add);
        return result;
    }

    private TutorProfileResponse toResponse(TutorProfile p) {
        return new TutorProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(), Set.copyOf(p.getTags()));
    }
}
