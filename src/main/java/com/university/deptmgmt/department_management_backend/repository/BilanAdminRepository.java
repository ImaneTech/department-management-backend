package com.university.deptmgmt.department_management_backend.repository;

import com.university.deptmgmt.department_management_backend.dto.BilanAdminDto;
import com.university.deptmgmt.department_management_backend.model.BilanAdmin;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BilanAdminRepository extends Repository<BilanAdmin, Long> {

    @Query(value = """
            	SELECT
                     e.nom AS nomEnseignant,
                     ch.semester AS semestre,
                     CONCAT(ch.programme, '-', f.nom) AS programmeFiliere,
                     SUM(COALESCE(ch.total_heures, 0)) AS totalHeures
            
                 FROM charge_horaire ch
                 LEFT JOIN filiere f ON ch.filiere_id = f.filiere_id
                 LEFT JOIN enseignant e ON ch.enseignant_id = e.id_enseignent
            
                 GROUP BY e.nom, ch.semester, ch.programme, f.nom
                 ORDER BY e.nom, ch.programme, ch.semester;
            
            
        """, nativeQuery = true)

    List<BilanAdminDto> getBilanAdmin();

    @Query(value = """
    SELECT
        ch.semester AS semestre,
        SUM(COALESCE(ch.total_heures, 0)) AS totalHeures,
        COUNT(DISTINCT ch.enseignant_id) AS nombreEnseignants
    FROM charge_horaire ch
    GROUP BY ch.semester
    ORDER BY ch.semester
""", nativeQuery = true)
    List<Object[]> getSemesterSummary();

}
