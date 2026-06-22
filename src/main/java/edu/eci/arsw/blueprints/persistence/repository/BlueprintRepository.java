package edu.eci.arsw.blueprints.persistence.repository;

import edu.eci.arsw.blueprints.persistence.entity.BlueprintEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlueprintRepository extends JpaRepository<BlueprintEntity, Long> {

    /**
     * Busca un blueprint por autor y nombre
     */
    Optional<BlueprintEntity> findByAuthorAndName(String author, String name);

    /**
     * Busca todos los blueprints de un autor
     */
    List<BlueprintEntity> findByAuthor(String author);

    /**
     * Verifica si existe un blueprint con ese autor y nombre
     */
    boolean existsByAuthorAndName(String author, String name);

    /**
     * Elimina un blueprint por autor y nombre
     */
    void deleteByAuthorAndName(String author, String name);
}