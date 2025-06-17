
package com.university.deptmgmt.department_management_backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    @Column(name = "type")
    private String type;
    private boolean envoyerEmail;
    @Column(name = "email")
    private String email;

    //@Column(name = "status")
   // private etat etat; // "a-venir", "terminee"
    @Column(name = "etat")
    @Enumerated(EnumType.STRING)
    private etat etat;


    @Column(name = "categorie")
    @Enumerated(EnumType.STRING)
    private CategorieReunion categorie;

    @ManyToMany
    @JoinTable(
            name = "reunion_enseignants",
            joinColumns = @JoinColumn(name = "reunion_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )

    @JsonIgnore
    private List<EnseignantEntity> enseignants;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "reunion_present",
            joinColumns = @JoinColumn(name = "reunion_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )
    private List<EnseignantEntity> presents;
    @JsonIgnore

    @ManyToMany
    @JoinTable(
            name = "reunion_absent",
            joinColumns = @JoinColumn(name = "reunion_id"),
            inverseJoinColumns = @JoinColumn(name = "enseignant_id")
    )

    private List<EnseignantEntity> absents;

    @ManyToOne
    @JoinColumn(name = "departement_id")
    private Departement departement;

    @Column(name = "pv_file_path")
    private String pvFilePath;

    @Lob
    @Column(name = "pv_file_data")
    private byte[] pvFileData;

    @Column(name = "pv_file_name")
    private String pvFileName;

    @Column(name = "pv_file_type")
    private String pvFileType;

    // getter et setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;

    public Long getIdReunion() {
        return id;
    }
}