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
        ConstraintViolation<?> violation = e.getConstraintViolations().iterator().next();

        // the path looks like "registerTeam.request.players[0].email", the last part is the field
        String field = "request";
        for (Path.Node node : violation.getPropertyPath()) {
            if (node.getName() != null) {
                field = node.getName();
            }
        }
        return error(400, field, violation.getMessage());
    }

    private Response error(int status, String field, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDto(field, message))
                .build();
    }
}
