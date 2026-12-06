package sn.td.commande.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.td.commande.dto.ClientRequest;
import sn.td.commande.dto.ClientResponse;
import sn.td.commande.dto.OrderResponse;
import sn.td.commande.entity.Client;
import sn.td.commande.exception.BusinessException;
import sn.td.commande.exception.ResourceNotFoundException;
import sn.td.commande.repository.ClientRepository;
import sn.td.commande.repository.OrderRepository;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final OrderRepository orderRepository;

    public ClientService(ClientRepository clientRepository, OrderRepository orderRepository) {
        this.clientRepository = clientRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> findAll() {
        return clientRepository.findAll().stream().map(ClientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return ClientResponse.from(getClient(id));
    }

    public ClientResponse create(ClientRequest req) {
        if (clientRepository.existsByEmailIgnoreCase(req.email())) {
            throw new BusinessException("Un client utilise déjà l'e-mail " + req.email());
        }
        Client client = new Client(req.firstname().trim(), req.lastname().trim(), req.email().trim().toLowerCase());
        return ClientResponse.from(clientRepository.save(client));
    }

    public ClientResponse update(Long id, ClientRequest req) {
        Client client = getClient(id);
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(req.email(), id)) {
            throw new BusinessException("Un autre client utilise déjà l'e-mail " + req.email());
        }
        client.setFirstname(req.firstname().trim());
        client.setLastname(req.lastname().trim());
        client.setEmail(req.email().trim().toLowerCase());
        return ClientResponse.from(client);
    }

    public void delete(Long id) {
        Client client = getClient(id);
        if (orderRepository.existsByClientId(id)) {
            throw new BusinessException("Impossible de supprimer ce client : il a des commandes");
        }
        clientRepository.delete(client);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> findOrders(Long clientId) {
        getClient(clientId);
        return orderRepository.findByClientIdOrderByDateDesc(clientId).stream().map(OrderResponse::from).toList();
    }

    Client getClient(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
