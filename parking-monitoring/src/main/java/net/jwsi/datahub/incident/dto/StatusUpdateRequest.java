package net.jwsi.datahub.incident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StatusUpdateRequest(@NotNull Long fnlevtNo, @NotBlank String prcsSttsCd,
        @Size(max = 2000) String prcsMemo) {
}
