package edu.eci.arsw.blueprints.config;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistence;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!test") // No ejecutar en pruebas
public class DataLoader implements CommandLineRunner {

    private final BlueprintPersistence persistence;

    public DataLoader(BlueprintPersistence persistence) {
        this.persistence = persistence;
    }

    @Override
    public void run(String... args) {
        try {
            // Datos de ejemplo - mismos que en InMemoryBlueprintPersistence
            Blueprint bp1 = new Blueprint("john", "house",
                    List.of(new Point(0,0), new Point(10,0), new Point(10,10), new Point(0,10)));
            
            Blueprint bp2 = new Blueprint("john", "garage",
                    List.of(new Point(5,5), new Point(15,5), new Point(15,15)));
            
            Blueprint bp3 = new Blueprint("jane", "garden",
                    List.of(new Point(2,2), new Point(3,4), new Point(6,7)));

            // Guardar en la base de datos
            persistence.saveBlueprint(bp1);
            persistence.saveBlueprint(bp2);
            persistence.saveBlueprint(bp3);

            System.out.println("✅ Datos de ejemplo cargados en PostgreSQL");
            System.out.println("   - john/house (4 points)");
            System.out.println("   - john/garage (3 points)");
            System.out.println("   - jane/garden (3 points)");

        } catch (BlueprintPersistenceException e) {
            System.err.println("⚠️ Error cargando datos de ejemplo: " + e.getMessage());
        }
    }
}