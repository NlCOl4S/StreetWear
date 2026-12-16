package com.streetwear.backend.repository;

import com.streetwear.backend.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

@Repository

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByCedula(String cedula);
    boolean existsByCedula(String cedula);

    Optional<User> findByAuth0Sub(String auth0Sub);
    boolean existsByAuth0Sub(String auth0Sub);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT u FROM User u WHERE u.auth0Sub = :auth0Sub")
    Optional<User> findByAuth0SubWithLock(@Param("auth0Sub") String auth0Sub);

}
