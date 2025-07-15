package com.personal_finance.personal_finance.entities;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ColorTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 7, unique = true, nullable = false)
    private String hexCode;

    @Column(unique = true, nullable = false)
    private String label;

}
