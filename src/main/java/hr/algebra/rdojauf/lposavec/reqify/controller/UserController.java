package hr.algebra.rdojauf.lposavec.reqify.controller;

import hr.algebra.rdojauf.lposavec.reqify.dto.UserDto;
import hr.algebra.rdojauf.lposavec.reqify.dto.UserCreateRequestDto;
import hr.algebra.rdojauf.lposavec.reqify.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@PreAuthorize("hasRole('ADMINISTRATOR')")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable Integer id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@RequestBody UserCreateRequestDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public UserDto update(@PathVariable Integer id, @RequestBody UserDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.deleteById(id);
    }

    @PatchMapping("/{userId}")
    public UserDto patch(@PathVariable Integer userId, @RequestBody UserDto body) {
        return service.update(userId, body);
    }

    @PutMapping("/{userId}/role")
    public UserDto role(@PathVariable Integer userId, @RequestBody UserDto body) {
        return service.update(userId, body);
    }

    @PostMapping("/{userId}/activate")
    public UserDto activate(@PathVariable Integer userId) {
        UserDto user = service.getById(userId);
        return service.update(userId, new UserDto(userId, user.email(), user.displayName(),
                user.role(), "ACTIVE"));
    }

    @PostMapping("/{userId}/suspend")
    public UserDto suspend(@PathVariable Integer userId) {
        UserDto user = service.getById(userId);
        return service.update(userId, new UserDto(userId, user.email(), user.displayName(),
                user.role(), "SUSPENDED"));
    }

    @PostMapping("/{userId}/disable")
    public UserDto disable(@PathVariable Integer userId) {
        UserDto user = service.getById(userId);
        return service.update(userId, new UserDto(userId, user.email(), user.displayName(),
                user.role(), "DISABLE"));
    }

    @PostMapping("/{userId}/reset-mfa")
    public UserDto resetMfa(@PathVariable Integer userId) {
        return service.getById(userId);
    }
}
