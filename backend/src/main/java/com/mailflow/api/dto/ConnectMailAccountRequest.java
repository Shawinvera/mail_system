package com.mailflow.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ConnectMailAccountRequest(
        @NotBlank @Email
        String emailAddress,

        @NotBlank
        String imapHost,

        @NotNull @Positive
        Integer imapPort,

        @NotBlank
        String appPassword
) {}
