package usersservice.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import usersservice.entity.User;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {
}
