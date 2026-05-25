package br.unipar.frameworks.controller;

import br.unipar.frameworks.model.User;
import br.unipar.frameworks.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<User> listUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    @GetMapping("/search-safe")
    public List<User> safeSearch(@RequestParam String term) {
        return userRepository.safeSearchByName(term);
    }

    @GetMapping("/search-unsafe")
    public List<User> unsafeSearch(@RequestParam String term) {
        // Sprint 02 - Fase 02: o endpoint legado agora usa consulta parametrizada.
        return userRepository.safeSearchByName(term);
    }
}
