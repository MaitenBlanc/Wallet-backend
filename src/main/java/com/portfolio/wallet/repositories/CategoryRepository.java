package com.portfolio.wallet.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.portfolio.wallet.models.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
}
