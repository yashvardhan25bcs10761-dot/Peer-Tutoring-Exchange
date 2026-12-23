package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.exception.ResourceNotFoundException;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class TutoringOfferService {

    private final TutoringOfferRepository offerRepository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository offerRepository, TutorProfileRepository profileRepository) {
        this.offerRepository = offerRepository;
        this.profileRepository = profileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        TutoringOffer offer = new TutoringOffer();
        apply(offer, request.title(), request.description(), request.tags(), request.ownerId());
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() {
        return offerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) {
        return toResponse(getOffer(id));
    }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = getOffer(id);
        apply(offer, request.title(), request.description(), request.tags(), request.ownerId());
        return toResponse(offerRepository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = getOffer(id);
        if (request.title() != null) {
            if (request.title().isBlank()) throw new IllegalArgumentException("title must not be blank");
            offer.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            if (request.description().isBlank()) throw new IllegalArgumentException("description must not be blank");
            offer.setDescription(request.description().trim());
        }
        if (request.tags() != null) offer.setTags(cleanTags(request.tags()));
        if (request.ownerId() != null) offer.setOwner(getOwner(request.ownerId()));
        return toResponse(offerRepository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw new IllegalArgumentException("tag must not be blank");
        return offerRepository.findDistinctByTag(tag.trim()).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        if (!profileRepository.existsById(ownerId)) {
            throw new ResourceNotFoundException("Tutor profile not found: " + ownerId);
        }
        return offerRepository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private void apply(TutoringOffer offer, String title, String description, Set<String> tags, Long ownerId) {
        offer.setTitle(title.trim());
        offer.setDescription(description.trim());
        offer.setTags(cleanTags(tags));
        offer.setOwner(getOwner(ownerId));
    }

    private TutorProfile getOwner(Long ownerId) {
        return profileRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor profile not found: " + ownerId));
    }

    private TutoringOffer getOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutoring offer not found: " + id));
    }

    private Set<String> cleanTags(Set<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        if (tags != null) tags.stream().map(String::trim).filter(s -> !s.isEmpty()).forEach(result::add);
        return result;
    }

    private TutoringOfferResponse toResponse(TutoringOffer o) {
        return new TutoringOfferResponse(o.getId(), o.getTitle(), o.getDescription(),
                Set.copyOf(o.getTags()), o.getOwner().getId(), o.getOwner().getName());
    }
}
