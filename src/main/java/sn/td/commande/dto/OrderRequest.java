package sn.td.commande.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/** date est facultative : si elle est absente, on prend la date du jour. */
public record OrderRequest(
        @NotNull(message = "Le client est obligatoire") Long clientId,
        LocalDateTime date,
        @NotEmpty(message = "La commande doit contenir au moins une ligne")
        @Valid List<OrderDetailRequest> details) {
}
