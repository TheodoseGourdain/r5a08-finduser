package fr.iutvannes.info.but3.userservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.iutvannes.info.but3.userservice.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
}
