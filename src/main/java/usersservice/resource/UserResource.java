package usersservice.resource;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.annotation.security.DeclareRoles;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import usersservice.dto.UserRequest;
import usersservice.dto.UserResponse;
import usersservice.entity.User;
import usersservice.repository.UserRepository;

import java.net.URI;
import java.util.List;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@DeclareRoles({"ADMIN", "USER"})
public class UserResource {

    @Inject
    UserRepository userRepository;

    @GET
    @RolesAllowed("ADMIN")
    public List<UserResponse> listAll() {
        return userRepository.listAll().stream()
                .map(u -> new UserResponse(
                        u.id, u.username,
                        u.email,
                        u.role,
                        u.enabled))
                .toList();
    }

    @POST
    @Transactional
    @RolesAllowed("ADMIN")
    public Response create(UserRequest request) {
        if (userRepository.find("username", request.username()).count() > 0) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("Usuario ya existe")
                    .build();
        }

        User user = new User();
        user.username = request.username();
        user.email = request.email();
        user.role = request.role();

        user.password = BcryptUtil.bcryptHash(request.password());

        userRepository.persist(user);

        return Response.created(URI.create("/users/" + user.id))
                .entity(new UserResponse(
                        user.id,
                        user.username,
                        user.email,
                        user.role,
                        user.enabled))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response update(@PathParam("Long") Long id, UserRequest request) {
        User user = userRepository.findById(id);
        if (user == null) return Response.status(Response.Status.NOT_FOUND).build();

        user.email = request.email();
        user.role = request.role();

        if (request.password() != null && !request.password().isEmpty()) {
            user.password = BcryptUtil.bcryptHash(request.password());
        }

        return Response.ok(new UserResponse(
                user.id,
                user.username,
                user.email,
                user.role,
                user.enabled))
                .build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("ADMIN")
    public Response delete(@PathParam("Long") Long id) {
        boolean deleted = userRepository.deleteById(id);
        return deleted ? Response.noContent()
                .build() : Response.status(
                Response.Status.NOT_FOUND)
                .build();
    }

}
