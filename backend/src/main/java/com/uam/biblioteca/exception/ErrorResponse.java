package com.uam.biblioteca.exception;

import java.time.Instant;
import java.util.Map;

public record ErrorResponse(Instant timestamp, int status, String error, String mensaje,
                            String ruta, Map<String, String> campos) { }
