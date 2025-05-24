package ar.uba.fi.ingsoft1.todo_template.actors;

import ar.uba.fi.ingsoft1.todo_template.common.exception.ItemNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/actors")
@Tag(name = "Actors")
public class ActorRestController {

    private final ActorService actorService;

    @Autowired
    public ActorRestController(ActorService actorService) {
        this.actorService = actorService;
    }

    @GetMapping(produces = "application/json")
    @Operation(summary = "Get a list of actors")
    @ResponseStatus(HttpStatus.OK)
    public Page<ActorDTO> getActors(@Valid @ParameterObject Pageable pageable) {
        return actorService.getActors(pageable);
    }

    @GetMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Get an actor by its id")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Actor not found", content = @Content)
    public ActorDTO getActor(@Valid @PathVariable @Positive long id) throws ItemNotFoundException {
        return actorService.getActor(id);
    }

    @PostMapping(produces = "application/json")
    @Operation(summary = "Create a new actor")
    @ResponseStatus(HttpStatus.CREATED)
    public ActorDTO createActor(@Valid @RequestBody ActorCreateDTO actorCreate) throws ItemNotFoundException {
        return actorService.createActor(actorCreate);
    }

    @PutMapping(value = "/{id}", produces = "application/json")
    @Operation(summary = "Update an actor")
    @ResponseStatus(HttpStatus.OK)
    @ApiResponse(responseCode = "404", description = "Actor not found", content = @Content)
    public ResponseEntity<ActorDTO> updateActor(
            @Valid @PathVariable @Positive long id,
            @Valid @RequestBody ActorCreateDTO actorCreate
    ) throws ItemNotFoundException {
        return ResponseEntity.of(actorService.updateActor(id, actorCreate));
    }

    @DeleteMapping(value = "/{id}")
    @Operation(summary = "Delete an actor")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActor(@Valid @PathVariable @Positive long id) {
        actorService.deleteActor(id);
    }
}

