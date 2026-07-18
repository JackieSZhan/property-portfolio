package com.jackie.propertyportfolio.entity;

import com.jackie.propertyportfolio.enums.PropertyType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "properties")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Property {
    @Id // marks the primary key field
    @GeneratedValue(strategy = GenerationType.IDENTITY) // let the database auto increment this
    private Long id;

    @Column(length = 100)
    private String name;

    @Column(nullable = false, length = 200)
    private String address1;

    @Column(length = 100)
    private String address2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 2)
    private String state;

    @Column(nullable = false, length = 20)
    private String zipCode;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private PropertyType type;

    @Column
    private Boolean active;



}
