package com.smartcampus.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/*Maps SensorUnavailableException → HTTP 403 Forbidden.*/

@Provider
public class SensorUnavailableExceptionMapper implements ExceptionMapper<SensorUnavailableException> {

    @Override
    public Response toResponse(SensorUnavailableException e) {
        ErrorResponse error = new ErrorResponse(
            403,
            "Forbidden",
            e.getMessage()
        );
        return Response
            .status(Response.Status.FORBIDDEN)
            .entity(error)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }
}
