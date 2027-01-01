package com.ycyw.chat.dto;

/**
 * Disponibilité des conseillers
 * @param available vrai si au moins un conseiller est disponible
 */
public record AvailabilityResponse(boolean available) {
}
