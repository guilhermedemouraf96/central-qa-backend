package central.qa.backend.repository.users;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import central.qa.backend.entity.users.Users;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository 
public interface UsersRepository extends JpaRepository<Users, Long>, JpaSpecificationExecutor<Users> {

    boolean existsByEmailIgnoreCase(String email);
    Optional<Users> findByEmailIgnoreCase(String email);

}
