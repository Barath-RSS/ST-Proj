package com.forge.builder.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "prebuilt_template")
public class PrebuiltTemplate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 40)
    private String tagline;

    @Column(nullable = false, length = 40)
    private String target;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal priceInr;

    @Column(nullable = false)
    private int overallScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Accent accent;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "prebuilt_template_components", joinColumns = @JoinColumn(name = "template_id"), inverseJoinColumns = @JoinColumn(name = "component_id"))
    private List<ComponentPart> components = new ArrayList<>();

    protected PrebuiltTemplate() {}

    public PrebuiltTemplate(String name, String tagline, String target, String description, BigDecimal priceInr, int overallScore, Accent accent, List<ComponentPart> components) {
        this.name = name;
        this.tagline = tagline;
        this.target = target;
        this.description = description;
        this.priceInr = priceInr;
        this.overallScore = overallScore;
        this.accent = accent;
        this.components = new ArrayList<>(components);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getTagline() { return tagline; }
    public String getTarget() { return target; }
    public String getDescription() { return description; }
    public BigDecimal getPriceInr() { return priceInr; }
    public int getOverallScore() { return overallScore; }
    public Accent getAccent() { return accent; }
    public List<ComponentPart> getComponents() { return components; }

    @JsonProperty("componentIds")
    public List<Long> getComponentIds() {
        return components.stream().map(ComponentPart::getId).toList();
    }

    public enum Accent {
        mint,
        violet,
        orange,
        blue
    }
}
