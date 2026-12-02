package at.htl.api;

import at.htl.error.ConflictException;
import at.htl.error.DuplicateException;
import at.htl.error.InvalidRequestException;
import at.htl.error.NotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

import java.util.Comparator;

public class ErrorHandlers {

    @ServerExceptionMapper
    public Response notFound(NotFoundException e) {
        return error(404, e.field(), e.getMessage());
    }

    @ServerExceptionMapper
    public Response conflict(ConflictException e) {
        return error(409, e.field(), e.getMessage());
    }

    @ServerExceptionMapper
    public Response duplicate(DuplicateException e) {
        return error(409, e.field(), e.getMessage());
    }

    @ServerExceptionMapper
    public Response badRequest(InvalidRequestException e) {
        return error(400, e.field(), e.getMessage());
    }

    @ServerExceptionMapper
    public Response validation(ConstraintViolationException e) {
        return e.getConstraintViolations().stream()
                .min(Comparator.comparing(v -> v.getPropertyPath().toString()))
                .map(v -> error(400, fieldName(v), v.getMessage()))
                .orElse(error(400, "request", "Request validation failed"));
    }

    private Response error(int status, String field, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(field, message))
                .build();
    }

    private String fieldName(ConstraintViolation<?> violation) {
        String field = "request";
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getName() != null) {
                field = node.getName();
            }
        }
        return field;
    }
}
