package com.smartcampus.exceptions;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/* Maps LinkedResourceNotFoundException → HTTP 422 Unprocessable Entity.*/

@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException e) {
        ErrorResponse error = new ErrorResponse(
            422,
            "Unprocessable Entity",
            e.getMessage() + " The referenced " + e.getResourceType() + " must exist before linking to it."
        );
        return Response
            .status(422)
            .entity(error)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }
}
