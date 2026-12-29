package com.college.blooddonor.repository;

import com.college.blooddonor.model.Donor;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// JpaRepository already gives us save(), findAll(), findById(), delete().
// We just add ONE extra method below, and Spring auto-generates the SQL for it
// just by reading the method name.
public interface DonorRepository extends JpaRepository<Donor, Long> {

    // Translates to: SELECT * FROM donors WHERE blood_group = ? AND LOWER(city) = LOWER(?) AND available = true
    List<Donor> findByBloodGroupAndCityIgnoreCaseAndAvailableTrue(String bloodGroup, String city);
}
