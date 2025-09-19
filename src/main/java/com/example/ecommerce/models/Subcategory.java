package com.example.ecommerce.models;

import jakarta.persistence.*;

@Entity
@Table(name = "subcategory", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category_id"}))
public class Subcategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    public Subcategory() {
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }

    public void setCategory(Category category) { this.category = category; }
}