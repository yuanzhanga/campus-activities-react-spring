package com.example.campus.venue;

import jakarta.persistence.*;

@Entity
@Table(name = "venue")
public class VenueEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String address;

    @Column(nullable = false)
    private Integer capacity;

    @Column(nullable = false)
    private Integer openMinute;

    @Column(nullable = false)
    private Integer closeMinute;

    @Column(nullable = false)
    private boolean offCampus;

    protected VenueEntity() {
    }

    public VenueEntity(String name, String address, int capacity, int openMinute, int closeMinute, boolean offCampus) {
        this.name = name;
        this.address = address;
        this.capacity = capacity;
        this.openMinute = openMinute;
        this.closeMinute = closeMinute;
        this.offCampus = offCampus;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public Integer getCapacity() { return capacity; }
    public Integer getOpenMinute() { return openMinute; }
    public Integer getCloseMinute() { return closeMinute; }
    public boolean isOffCampus() { return offCampus; }
}
