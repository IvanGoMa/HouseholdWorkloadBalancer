package ivangoma.wlbalancer.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
    @NotBlank @Size(min = 3) String username,
    @NotBlank @Size(min = 6) String password
) {}
