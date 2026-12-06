package sn.td.commande.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClientRequest(
        @NotBlank(message = "Le prénom est obligatoire") @Size(max = 100) String firstname,
        @NotBlank(message = "Le nom est obligatoire") @Size(max = 100) String lastname,
        @NotBlank(message = "L'e-mail est obligatoire") @Email(message = "E-mail invalide") String email) {
}
