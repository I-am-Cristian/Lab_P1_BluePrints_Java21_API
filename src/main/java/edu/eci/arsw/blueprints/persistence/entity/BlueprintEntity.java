package edu.eci.arsw.blueprints.persistence.entity;

import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "blueprints", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"author", "name"}))
public class BlueprintEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String author;

    @Column(nullable = false, length = 100)
    private String name;

    @ElementCollection
    @CollectionTable(
        name = "blueprint_points",
        joinColumns = @JoinColumn(name = "blueprint_id")
    )
    @OrderColumn(name = "point_order")
    private List<PointEntity> points = new ArrayList<>();

    public BlueprintEntity() {}

    public BlueprintEntity(String author, String name, List<Point> points) {
        this.author = author;
        this.name = name;
        this.points = points.stream()
                .map(PointEntity::fromModel)
                .toList();
    }

    public Blueprint toModel() {
        List<Point> modelPoints = points.stream()
                .map(PointEntity::toModel)
                .toList();
        return new Blueprint(author, name, modelPoints);
    }

    public static BlueprintEntity fromModel(Blueprint blueprint) {
        return new BlueprintEntity(
            blueprint.getAuthor(),
            blueprint.getName(),
            blueprint.getPoints()
        );
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<PointEntity> getPoints() { return points; }
    public void setPoints(List<PointEntity> points) { this.points = points; }

    public void addPoint(PointEntity point) {
        this.points.add(point);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlueprintEntity that)) return false;
        return author.equals(that.author) && name.equals(that.name);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(author, name);
    }

    @Override
    public String toString() {
        return "BlueprintEntity{id=" + id + 
               ", author='" + author + '\'' + 
               ", name='" + name + '\'' + 
               ", points=" + points.size() + "}";
    }
}