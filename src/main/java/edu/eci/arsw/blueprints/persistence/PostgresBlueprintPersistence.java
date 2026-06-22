package edu.eci.arsw.blueprints.persistence;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.persistence.entity.BlueprintEntity;
import edu.eci.arsw.blueprints.persistence.entity.PointEntity;
import edu.eci.arsw.blueprints.persistence.repository.BlueprintRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Repository
@Primary  // Esta implementación será la preferida sobre InMemoryBlueprintPersistence
@Transactional
public class PostgresBlueprintPersistence implements BlueprintPersistence {

    private final BlueprintRepository repository;

    public PostgresBlueprintPersistence(BlueprintRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveBlueprint(Blueprint bp) throws BlueprintPersistenceException {
        if (repository.existsByAuthorAndName(bp.getAuthor(), bp.getName())) {
            throw new BlueprintPersistenceException(
                "Blueprint already exists: " + bp.getAuthor() + ":" + bp.getName()
            );
        }
        
        try {
            BlueprintEntity entity = BlueprintEntity.fromModel(bp);
            repository.save(entity);
        } catch (Exception e) {
            throw new BlueprintPersistenceException(
                "Error saving blueprint: " + e.getMessage()
            );
        }
    }

    @Override
    public Blueprint getBlueprint(String author, String name) throws BlueprintNotFoundException {
        return repository.findByAuthorAndName(author, name)
                .map(BlueprintEntity::toModel)
                .orElseThrow(() -> new BlueprintNotFoundException(
                    "Blueprint not found: " + author + "/" + name
                ));
    }

    @Override
    public Set<Blueprint> getBlueprintsByAuthor(String author) throws BlueprintNotFoundException {
        Set<Blueprint> blueprints = repository.findByAuthor(author).stream()
                .map(BlueprintEntity::toModel)
                .collect(Collectors.toSet());

        if (blueprints.isEmpty()) {
            throw new BlueprintNotFoundException("No blueprints for author: " + author);
        }
        return blueprints;
    }

    @Override
    public Set<Blueprint> getAllBlueprints() {
        return repository.findAll().stream()
                .map(BlueprintEntity::toModel)
                .collect(Collectors.toSet());
    }

    @Override
    public void addPoint(String author, String name, int x, int y) throws BlueprintNotFoundException {
        BlueprintEntity entity = repository.findByAuthorAndName(author, name)
                .orElseThrow(() -> new BlueprintNotFoundException(
                    "Blueprint not found: " + author + "/" + name
                ));
        
        // Agregar el punto a la entidad
        entity.addPoint(new PointEntity(x, y));
        repository.save(entity);
    }

    /**
     * Método adicional para limpiar todos los datos (útil para pruebas)
     */
    public void deleteAll() {
        repository.deleteAll();
    }

    /**
     * Método adicional para verificar si existe un blueprint
     */
    public boolean exists(String author, String name) {
        return repository.existsByAuthorAndName(author, name);
    }
}