package fr.iutvannes.info.but3.locationservice.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.iutvannes.info.but3.locationservice.entity.Location;
import fr.iutvannes.info.but3.locationservice.repository.LocationRepository;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationRepository locations;

    public LocationController(LocationRepository locations) {
        this.locations = locations;
    }

    /** Toutes les positions, ou celles d'un utilisateur (?username=bob). */
    @GetMapping
    public List<Location> getAll(@RequestParam(required = false) String username) {
        return username == null ? locations.findAll()
                                : locations.findByUsername(username);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Location> getById(@PathVariable Long id) {
        return ResponseEntity.of(locations.findById(id));
    }

    /** Le corps de la requete indique a qui appartient la position. */
    @PostMapping
    public ResponseEntity<Location> create(@RequestBody Location location) {
        location.setId(null);
        location.setRecordedAt(Instant.now());
        return new ResponseEntity<>(locations.save(location), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!locations.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        locations.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
