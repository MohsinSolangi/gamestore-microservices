package com.GameStore.ProductService.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Product implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String company;
    private BigDecimal price;
    private String category;
    private String description;
    @Column(nullable = false , columnDefinition = "Integer default 0")
    private Integer stock;
    private Boolean productAvailable;
    private String imageName;
    private String imageType;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    private byte[] imageData;

}



