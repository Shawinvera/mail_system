package com.mailflow.api.dto;

import com.mailflow.api.domain.CvProfile;

import java.time.Instant;

public record CvProfileResponse(
        Long id,
        String fileName,
        Instant uploadedAt,
        int textLength
) {
    public static CvProfileResponse from(CvProfile profile) {
        return new CvProfileResponse(
                profile.getId(),
                profile.getFileName(),
                profile.getUploadedAt(),
                profile.getExtractedText().length()
        );
    }
}
