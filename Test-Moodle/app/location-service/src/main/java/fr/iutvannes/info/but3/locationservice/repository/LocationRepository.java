package fr.iutvannes.info.but3.locationservice.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.iutvannes.info.but3.locationservice.entity.Location;

public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Location> findByUsername(String username);
}
