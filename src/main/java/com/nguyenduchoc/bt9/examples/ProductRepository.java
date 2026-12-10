package com.nguyenduchoc.bt9.examples;


import java.util.Optional;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @org.springframework.data.jpa.repository.EntityGraph(attributePaths = "owner")
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByOwnerIdAndNameContainingIgnoreCase(Long ownerId, String name, Pageable pageable);
    Optional<Product> findByIdAndOwnerId(Long id, Long ownerId);
    java.util.List<Product> findByOwnerId(Long id);
    long countByOwnerId(Long id);

    @Query("""
            select p.owner.id as ownerId, count(p) as total
            from Product p
            where p.owner.id in :ownerIds
            group by p.owner.id
            """)
    java.util.List<OwnerCount> countForOwners(java.util.List<Long> ownerIds);

    interface OwnerCount {
        Long getOwnerId();
        long getTotal();
    }
}
