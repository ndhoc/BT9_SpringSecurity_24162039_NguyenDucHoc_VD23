package com.nguyenduchoc.bt9.examples;

import java.time.Instant;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Nationalized;


import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @CreationTimestamp
    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false, length = 120)
    @Nationalized
    private String name;
    @Column(length = 500)
    @Nationalized
    private String description;
    @Column(nullable = false, precision = 14, scale = 2)
    private java.math.BigDecimal price;
    @Column(length = 512)
    private String imageUrl;
    @Column(length = 160)
    private String imageId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    public Long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public java.math.BigDecimal getPrice() { return price; }
    public void setPrice(java.math.BigDecimal price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public String getImageId() { return imageId; }
    public void setImage(String url, String id) { imageUrl = url; imageId = id; }
    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }
}
