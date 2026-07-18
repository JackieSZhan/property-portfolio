package com.jackie.propertyportfolio.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "units")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Unit {
    @Id // marks the primary key field
    @GeneratedValue(strategy = GenerationType.IDENTITY) // let the database auto increment this
    private Long id;

    @Column(nullable = true, length = 20)
    private String unitNumber;

    @Column(nullable = false, length = 100)
    private String property;

    @Column(nullable = false)
    private Boolean vacant;
}
