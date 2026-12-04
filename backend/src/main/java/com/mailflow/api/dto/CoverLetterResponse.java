package com.mailflow.api.dto;

import com.mailflow.api.domain.CoverLetter;

import java.time.Instant;

public record CoverLetterResponse(
        Long id,
        String company,
        String position,
        String content,
        Instant generatedAt
) {
    public static CoverLetterResponse from(CoverLetter letter) {
        return new CoverLetterResponse(
                letter.getId(),
                letter.getCompany(),
                letter.getPosition(),
                letter.getContent(),
                letter.getGeneratedAt()
        );
    }
}
