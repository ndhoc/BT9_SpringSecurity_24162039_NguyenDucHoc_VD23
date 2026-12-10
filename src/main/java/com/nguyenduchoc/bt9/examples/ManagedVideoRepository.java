package com.nguyenduchoc.bt9.examples;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface ManagedVideoRepository extends JpaRepository<ManagedVideo, Long> {
    Page<ManagedVideo> findByTitleContainingIgnoreCase(String title, Pageable pageable);
}
