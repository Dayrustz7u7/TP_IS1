package ar.uba.fi.ingsoft1.todo_template.actors;

import ar.uba.fi.ingsoft1.todo_template.movies.Movie;
import jakarta.persistence.*;

import java.util.List;

@Entity
public class Actor {
    @Id
    @GeneratedValue
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String description;

    @ManyToMany(mappedBy = "actors")
    private List<Movie> movies;

    protected Actor() {}  // Constructor protegido para JPA

    public Actor(Long id, String name, String description,List<Movie>movies) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.movies = movies;
    }

    // getters

    public Long getId() { return id; }

    public String getName() { return name; }

    public String getDescription() { return description; }

    public List<Movie> getMovies() { return movies; }
}

