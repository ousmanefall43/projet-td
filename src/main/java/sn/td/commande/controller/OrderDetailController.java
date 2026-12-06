package sn.td.commande.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import sn.td.commande.dto.OrderDetailRequest;
import sn.td.commande.dto.OrderDetailResponse;
import sn.td.commande.service.OrderService;

import java.util.List;

/** Les lignes n'existent qu'à l'intérieur d'une commande : URL imbriquée. */
@RestController
@RequestMapping("/api/orders/{orderId}/details")
public class OrderDetailController {

    private final OrderService service;

    public OrderDetailController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public List<OrderDetailResponse> list(@PathVariable Long orderId) {
        return service.findDetails(orderId);
    }

    @GetMapping("/{detailId}")
    public OrderDetailResponse get(@PathVariable Long orderId, @PathVariable Long detailId) {
        return service.findDetail(orderId, detailId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderDetailResponse add(@PathVariable Long orderId, @Valid @RequestBody OrderDetailRequest req) {
        return service.addDetail(orderId, req);
    }

    @PutMapping("/{detailId}")
    public OrderDetailResponse update(@PathVariable Long orderId, @PathVariable Long detailId,
                                      @Valid @RequestBody OrderDetailRequest req) {
        return service.updateDetail(orderId, detailId, req);
    }

    @DeleteMapping("/{detailId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long orderId, @PathVariable Long detailId) {
        service.deleteDetail(orderId, detailId);
    }
}
