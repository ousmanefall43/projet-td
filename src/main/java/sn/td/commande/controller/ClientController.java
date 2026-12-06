package sn.td.commande.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.td.commande.dto.ClientRequest;
import sn.td.commande.dto.ClientResponse;
import sn.td.commande.dto.OrderResponse;
import sn.td.commande.service.ClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClientResponse> list() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ClientResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@Valid @RequestBody ClientRequest req) {
        return service.create(req);
    }

    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @Valid @RequestBody ClientRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    /** Les commandes d'un client (relation Client 1 — * Order). */
    @GetMapping("/{id}/orders")
    public List<OrderResponse> orders(@PathVariable Long id) {
        return service.findOrders(id);
    }
}
