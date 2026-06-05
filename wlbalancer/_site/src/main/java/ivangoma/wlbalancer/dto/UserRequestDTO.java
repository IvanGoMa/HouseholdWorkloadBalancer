package ivangoma.wlbalancer.dto;

import jakarta.validation.constraints.NotBlank;

public record UserRequestDTO(
    @NotBlank String username,
    @NotBlank String password
){} 

