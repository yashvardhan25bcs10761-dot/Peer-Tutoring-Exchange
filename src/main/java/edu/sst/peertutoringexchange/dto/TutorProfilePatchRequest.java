package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.util.Set;

public record TutorProfilePatchRequest(
        @Size(max = 120) String name,
        @Email @Size(max = 180) String email,
        @Size(max = 2000) String bio,
        Set<@jakarta.validation.constraints.NotBlank @Size(max = 60) String> tags
) {}
