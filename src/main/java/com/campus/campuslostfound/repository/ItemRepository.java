package com.campus.campuslostfound.repository;

import com.campus.campuslostfound.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByCategory(String category);
    List<Item> findByType(String type);
    List<Item> findByReportedById(Long userId);
}