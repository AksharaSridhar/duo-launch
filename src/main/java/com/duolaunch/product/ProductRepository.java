package com.duolaunch.product;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findByOwnerIdOrderByName(Long ownerId);

	Optional<Product> findByIdAndOwnerId(Long id, Long ownerId);

	Optional<Product> findByOwnerIdAndNameIgnoreCase(Long ownerId, String name);

}
