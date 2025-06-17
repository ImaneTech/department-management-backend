package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Entity
@Table(name = "PV")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PV {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPV;

    private String sujet;
    private LocalDate date;
    private LocalTime heure;
    private String lieu;
    private String ordreDuJour;
    private String decisions;
    private String remarques;

    private LocalDate dateProchaine;

    // Relations avec les enseignants
    @ManyToMany
    @JoinTable(
            name = "pv_present",
            joinColumns = @JoinColumn(name = "pv_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private List<EnseignantEntity> personnesPresentes;

    @ManyToMany
    @JoinTable(
            name = "pv_absent",
            joinColumns = @JoinColumn(name = "pv_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private List<EnseignantEntity> personnesAbsentes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

}
