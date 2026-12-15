package com.forge.builder.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "component_part", uniqueConstraints = @UniqueConstraint(columnNames = {"category", "name"}))
public class ComponentPart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private ComponentCategory category;

    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 400)
    private String detail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal priceInr;

    @Column(nullable = false)
    private int benchmarkScore;

    @Column(nullable = false)
    private int tdpWatts;

    @Column(length = 40)
    private String socket;

    @Column(length = 12)
    private String ramType;

    @Enumerated(EnumType.STRING)
    @Column(length = 24)
    private FormFactor formFactor;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "component_supported_form_factors", joinColumns = @JoinColumn(name = "component_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "form_factor", nullable = false, length = 24)
    private Set<FormFactor> supportedFormFactors = new HashSet<>();

    private Integer lengthMm;
    private Integer maxGpuLengthMm;
    private Integer psuCapacityWatts;
    private Integer memorySlots;
    private Integer m2Slots;
    private Integer sataPorts;
    private Integer hddBays;
    private Integer ssdBays;
    private Integer memoryCapacityGb;
    private Integer memoryModuleCount;
    @Column(length = 32)
    private String storageInterface;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "component_io_ports", joinColumns = @JoinColumn(name = "component_id"))
    @Column(name = "port_detail", nullable = false, length = 120)
    private Set<String> ioPorts = new LinkedHashSet<>();

    protected ComponentPart() {}

    public ComponentPart(
            ComponentCategory category,
            String name,
            String detail,
            BigDecimal priceInr,
            int benchmarkScore,
            int tdpWatts,
            String socket,
            String ramType,
            FormFactor formFactor,
            Set<FormFactor> supportedFormFactors,
            Integer lengthMm,
            Integer maxGpuLengthMm,
            Integer psuCapacityWatts) {
        this(category, name, detail, priceInr, benchmarkScore, tdpWatts, socket, ramType, formFactor,
                supportedFormFactors, lengthMm, maxGpuLengthMm, psuCapacityWatts, HardwareDetails.empty());
    }

    public ComponentPart(
            ComponentCategory category,
            String name,
            String detail,
            BigDecimal priceInr,
            int benchmarkScore,
            int tdpWatts,
            String socket,
            String ramType,
            FormFactor formFactor,
            Set<FormFactor> supportedFormFactors,
            Integer lengthMm,
            Integer maxGpuLengthMm,
            Integer psuCapacityWatts,
            HardwareDetails hardwareDetails) {
        this.category = category;
        this.name = name;
        this.detail = detail;
        this.priceInr = priceInr;
        this.benchmarkScore = benchmarkScore;
        this.tdpWatts = tdpWatts;
        this.socket = socket;
        this.ramType = ramType;
        this.formFactor = formFactor;
        this.supportedFormFactors = supportedFormFactors == null ? new HashSet<>() : new HashSet<>(supportedFormFactors);
        this.lengthMm = lengthMm;
        this.maxGpuLengthMm = maxGpuLengthMm;
        this.psuCapacityWatts = psuCapacityWatts;
        this.memorySlots = hardwareDetails.memorySlots();
        this.m2Slots = hardwareDetails.m2Slots();
        this.sataPorts = hardwareDetails.sataPorts();
        this.hddBays = hardwareDetails.hddBays();
        this.ssdBays = hardwareDetails.ssdBays();
        this.memoryCapacityGb = hardwareDetails.memoryCapacityGb();
        this.memoryModuleCount = hardwareDetails.memoryModuleCount();
        this.storageInterface = hardwareDetails.storageInterface();
        this.ioPorts = new LinkedHashSet<>(hardwareDetails.ioPorts());
    }

    public Long getId() { return id; }
    public ComponentCategory getCategory() { return category; }
    public String getName() { return name; }
    public String getDetail() { return detail; }
    public BigDecimal getPriceInr() { return priceInr; }
    public int getBenchmarkScore() { return benchmarkScore; }
    public int getTdpWatts() { return tdpWatts; }
    public String getSocket() { return socket; }
    public String getRamType() { return ramType; }
    public FormFactor getFormFactor() { return formFactor; }
    public Set<FormFactor> getSupportedFormFactors() { return supportedFormFactors; }
    public Integer getLengthMm() { return lengthMm; }
    public Integer getMaxGpuLengthMm() { return maxGpuLengthMm; }
    public Integer getPsuCapacityWatts() { return psuCapacityWatts; }
    public Integer getMemorySlots() { return memorySlots; }
    public Integer getM2Slots() { return m2Slots; }
    public Integer getSataPorts() { return sataPorts; }
    public Integer getHddBays() { return hddBays; }
    public Integer getSsdBays() { return ssdBays; }
    public Integer getMemoryCapacityGb() { return memoryCapacityGb; }
    public Integer getMemoryModuleCount() { return memoryModuleCount; }
    public String getStorageInterface() { return storageInterface; }
    public Set<String> getIoPorts() { return ioPorts; }

    public void updateFromCatalogSeed(ComponentPart seed) {
        if (category != seed.category || !name.equals(seed.name)) {
            throw new IllegalArgumentException("Catalog updates must keep the same component category and name.");
        }
        detail = seed.detail;
        priceInr = seed.priceInr;
        benchmarkScore = seed.benchmarkScore;
        tdpWatts = seed.tdpWatts;
        socket = seed.socket;
        ramType = seed.ramType;
        formFactor = seed.formFactor;
        supportedFormFactors = new HashSet<>(seed.supportedFormFactors);
        lengthMm = seed.lengthMm;
        maxGpuLengthMm = seed.maxGpuLengthMm;
        psuCapacityWatts = seed.psuCapacityWatts;
        memorySlots = seed.memorySlots;
        m2Slots = seed.m2Slots;
        sataPorts = seed.sataPorts;
        hddBays = seed.hddBays;
        ssdBays = seed.ssdBays;
        memoryCapacityGb = seed.memoryCapacityGb;
        memoryModuleCount = seed.memoryModuleCount;
        storageInterface = seed.storageInterface;
        ioPorts = new LinkedHashSet<>(seed.ioPorts);
    }

    public record HardwareDetails(
            Integer memorySlots,
            Integer m2Slots,
            Integer sataPorts,
            Integer hddBays,
            Integer ssdBays,
            Integer memoryCapacityGb,
            Integer memoryModuleCount,
            String storageInterface,
            List<String> ioPorts) {
        public HardwareDetails {
            ioPorts = ioPorts == null ? List.of() : List.copyOf(ioPorts);
        }

        public static HardwareDetails empty() {
            return new HardwareDetails(null, null, null, null, null, null, null, null, List.of());
        }
    }
}
