package br.unipar.frameworks.controller;

import br.unipar.frameworks.model.User;
import br.unipar.frameworks.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public Page<User> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userRepository.findById(id).orElseThrow();
    }

    @GetMapping("/search-safe")
    public Page<User> safeSearch(@RequestParam String term, Pageable pageable) {
        return userRepository.safeSearchByName(term, pageable);
    }

    @GetMapping("/search-unsafe")
    public Page<User> unsafeSearch(@RequestParam String term, Pageable pageable) {
        // Sprint 02 - Fase 02: o endpoint legado agora usa consulta parametrizada.
        return userRepository.safeSearchByName(term, pageable);
    }
}
