package com.codeb.ims.model;

import jakarta.persistence.*;

@Entity
@Table(name = "subzones")
public class Subzone {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long subzoneId;

    @Column(nullable = false, length = 120)
    private String subzoneName;

    @Column(length = 120)
    private String region;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id", foreignKey = @ForeignKey(name = "fk_subzone_brand"))
    private Brand brand;
}
