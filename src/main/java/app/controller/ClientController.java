package app.controller;

import app.dto.ClientResponseDto;
import app.model.Client;
import app.service.FitnessService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clients")
public class ClientController {
    private final FitnessService fitnessService;

    public ClientController(FitnessService fitnessService) {
        this.fitnessService = fitnessService;
    }

    @GetMapping
    public List<ClientResponseDto> getClients() {
        return fitnessService.getClientsDto();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getClient(@PathVariable String id) {
        ClientResponseDto client = fitnessService.getClientDto(id);
        if (client == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Клиент не найден"));
        }
        return ResponseEntity.ok(client);
    }

    @PostMapping
    public ResponseEntity<ClientResponseDto> createClient(@Valid @RequestBody Client client) {
        ClientResponseDto created = fitnessService.createClientDto(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateClient(@PathVariable String id, @Valid @RequestBody Client updated) {
        ClientResponseDto result = fitnessService.updateClientDto(id, updated);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Клиент не найден"));
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteClient(@PathVariable String id) {
        boolean deleted = fitnessService.deleteClient(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Клиент не найден"));
        }
        return ResponseEntity.noContent().build();
    }
}
