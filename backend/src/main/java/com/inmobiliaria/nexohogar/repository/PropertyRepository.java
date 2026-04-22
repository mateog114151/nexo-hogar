package com.inmobiliaria.nexohogar.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.inmobiliaria.nexohogar.entity.Property;
import com.inmobiliaria.nexohogar.entity.Property.PropertyType;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    int countByTitleIgnoreCaseAndLocationIgnoreCase(String title, String location);

    List<Property> findByTitleIgnoreCase(String title);

    List<Property> findByType(PropertyType type);

    List<Property> findByLocationIgnoreCase(String location);

    List<Property> findByStockGreaterThan(int stock);
}
