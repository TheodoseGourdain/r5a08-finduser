package fr.iutvannes.info.but3.locationservice.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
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

    /** Un utilisateur ne voit que ses positions ; un admin peut filtrer par username. */
    @GetMapping
    public List<Location> getAll(@RequestParam(required = false) String username, Authentication auth) {
        if (!isAdmin(auth)) {
            return locations.findByUsername(auth.getName());
        }
        return username == null ? locations.findAll() : locations.findByUsername(username);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Location> getById(@PathVariable Long id, Authentication auth) {
        var location = locations.findById(id);
        if (location.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!isAdmin(auth) && !location.get().getUsername().equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(location.get());
    }

    /** Le propriétaire vient du jeton, jamais du corps de la requête. */
    @PostMapping
    public ResponseEntity<Location> create(@RequestBody Location location, Authentication auth) {
        location.setId(null);
        location.setUsername(auth.getName());
        location.setRecordedAt(Instant.now());
        return new ResponseEntity<>(locations.save(location), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication auth) {
        var location = locations.findById(id);
        if (location.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (!isAdmin(auth) && !location.get().getUsername().equals(auth.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        locations.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_admin"));
    }
}
