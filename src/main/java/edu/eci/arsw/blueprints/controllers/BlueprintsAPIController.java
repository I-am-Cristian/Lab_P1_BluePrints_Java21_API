package edu.eci.arsw.blueprints.controllers;

import edu.eci.arsw.blueprints.dto.ApiResponse;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.persistence.BlueprintNotFoundException;
import edu.eci.arsw.blueprints.persistence.BlueprintPersistenceException;
import edu.eci.arsw.blueprints.services.BlueprintsServices;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/blueprints")
public class BlueprintsAPIController {

    private final BlueprintsServices services;

    public BlueprintsAPIController(BlueprintsServices services) {
        this.services = services;
    }

    /**
     * GET /api/v1/blueprints
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Set<Blueprint>>> getAll() {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Blueprints retrieved successfully",
                        services.getAllBlueprints()
                )
        );
    }

    /**
     * GET /api/v1/blueprints/{author}
     */
    @GetMapping("/{author}")
    public ResponseEntity<ApiResponse<?>> byAuthor(
            @PathVariable String author) {
        try {
            Set<Blueprint> blueprints = services.getBlueprintsByAuthor(author);
            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Blueprints found for author: " + author,
                            blueprints
                    )
            );
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * GET /api/v1/blueprints/{author}/{bpname}
     */
    @GetMapping("/{author}/{bpname}")
    public ResponseEntity<ApiResponse<?>> byAuthorAndName(
            @PathVariable String author,
            @PathVariable String bpname) {
        try {
            Blueprint blueprint = services.getBlueprint(author, bpname);
            return ResponseEntity.ok(
                    ApiResponse.success(
                            "Blueprint found: " + author + "/" + bpname,
                            blueprint
                    )
            );
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * POST /api/v1/blueprints
     */
    @PostMapping
    public ResponseEntity<ApiResponse<?>> add(
            @Valid @RequestBody NewBlueprintRequest req) {
        try {
            Blueprint bp = new Blueprint(
                    req.author(),
                    req.name(),
                    req.points()
            );
            services.addNewBlueprint(bp);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.created(
                            "Blueprint created successfully: " + req.author() + "/" + req.name(),
                            bp
                    ));
        } catch (BlueprintPersistenceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.conflict(e.getMessage()));
        }
    }

    /**
     * PUT /api/v1/blueprints/{author}/{bpname}/points
     */
    @PutMapping("/{author}/{bpname}/points")
    public ResponseEntity<ApiResponse<?>> addPoint(
            @PathVariable String author,
            @PathVariable String bpname,
            @RequestBody Point point) {
        try {
            services.addPoint(author, bpname, point.x(), point.y());
            return ResponseEntity.status(HttpStatus.ACCEPTED)
                    .body(ApiResponse.accepted(
                            "Point (" + point.x() + "," + point.y() + ") added to " + author + "/" + bpname
                    ));
        } catch (BlueprintNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.notFound(e.getMessage()));
        }
    }

    /**
     * DTO para crear blueprints
     */
    public record NewBlueprintRequest(
            @NotBlank(message = "Author is required") String author,
            @NotBlank(message = "Name is required") String name,
            @Valid List<Point> points
    ) {}
}