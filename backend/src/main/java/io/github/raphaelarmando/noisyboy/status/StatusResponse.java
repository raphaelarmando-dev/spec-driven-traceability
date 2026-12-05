package io.github.raphaelarmando.noisyboy.status;

// Corpo da resposta de GET /api/status
public record StatusResponse(String name, String version) {
}
