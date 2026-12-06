package sn.td.commande.dto;

import sn.td.commande.entity.Client;

public record ClientResponse(Long id, String firstname, String lastname, String email) {
    public static ClientResponse from(Client c) {
        return new ClientResponse(c.getId(), c.getFirstname(), c.getLastname(), c.getEmail());
    }
}
