
package com.university.deptmgmt.department_management_backend.model;

import jakarta.persistence.*;
        import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "reunion")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReunionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reunion")
    private Long id;

    @Column(name = "sujet")
    private String sujet;

    @Column(name = "date")
    private LocalDate date;

    @Column(name = "heure")
    private LocalTime heure;

    @Column(name = "lieu")
    private String lieu;

    @Column(name = "description")
    private String description;

    private boolean envoyerEmail;

    @ManyToMany
    @JoinTable(
            name = "reunion_enseignants",
            joinColumns = @JoinColumn(name = "reunion_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private List<EnseignentEntity> enseignants;
}