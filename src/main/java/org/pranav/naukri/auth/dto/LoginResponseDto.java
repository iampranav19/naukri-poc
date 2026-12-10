package org.pranav.naukri.auth.dto;

public record LoginResponseDto(String message, UserDto user, String jwtToken) {
}
