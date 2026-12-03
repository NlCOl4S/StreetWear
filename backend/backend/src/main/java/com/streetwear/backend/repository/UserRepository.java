package com.streetwear.backend.repository;

import com.streetwear.backend.entity.User;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

@Repository

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByCedula(String cedula);
    boolean existsByCedula(String cedula);

    Optional<User> findByAuth0Sub(String auth0Sub);
    boolean existsByAuth0Sub(String auth0Sub);

}
