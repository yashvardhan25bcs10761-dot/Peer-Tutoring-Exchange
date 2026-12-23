package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Size;
import java.util.Set;

public record TutoringOfferPatchRequest(
        @Size(max = 160) String title,
        @Size(max = 2000) String description,
        Set<@jakarta.validation.constraints.NotBlank @Size(max = 60) String> tags,
        Long ownerId
) {}
