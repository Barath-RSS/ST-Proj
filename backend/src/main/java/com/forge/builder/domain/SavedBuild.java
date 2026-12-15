package com.forge.builder.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "saved_build")
public class SavedBuild {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalPriceInr;

    @Column(nullable = false)
    private int overallScore;

    @Version
    private long version;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "saved_build_components", joinColumns = @JoinColumn(name = "build_id"), inverseJoinColumns = @JoinColumn(name = "component_id"))
    private List<ComponentPart> components = new ArrayList<>();

    protected SavedBuild() {}

    public SavedBuild(User user, String name, List<ComponentPart> components, BigDecimal totalPriceInr, int overallScore) {
        this.user = user;
        this.name = name;
        this.components = new ArrayList<>(components);
        this.totalPriceInr = totalPriceInr;
        this.overallScore = overallScore;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public void rename(String name) {
        this.name = name;
        this.updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public BigDecimal getTotalPriceInr() { return totalPriceInr; }
    public int getOverallScore() { return overallScore; }
    public List<ComponentPart> getComponents() { return components; }
    public User getUser() { return user; }

    @JsonProperty("componentIds")
    public List<Long> getComponentIds() {
        return components.stream().map(ComponentPart::getId).toList();
    }
}
