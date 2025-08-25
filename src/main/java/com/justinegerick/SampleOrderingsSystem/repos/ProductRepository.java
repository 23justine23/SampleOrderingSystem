package com.justinegerick.SampleOrderingsSystem.repos;

import com.justinegerick.SampleOrderingsSystem.models.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository  extends JpaRepository<Product, Integer> {
}
