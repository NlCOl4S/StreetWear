package com.streetwear.backend.repository;

import com.streetwear.backend.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserAuth0SubOrderByCreatedAtDesc(String auth0Sub);

}