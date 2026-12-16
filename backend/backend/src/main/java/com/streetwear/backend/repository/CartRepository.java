package com.streetwear.backend.repository;

import com.streetwear.backend.entity.Cart;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository

public interface CartRepository extends JpaRepository<Cart, Long> {
    Optional<Cart> findByUserAuth0Sub(String auth0Sub);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Cart c WHERE c.user.auth0Sub = :auth0Sub")
    Optional<Cart> findByUserAuth0SubWithLock(
            @Param("auth0Sub") String auth0Sub
    );

}