package app.repository;

import app.model.Client;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class ClientRepository {
    private final Map<String, Client> clients = new HashMap<>();

    public Client save(Client client) {
        clients.put(client.getId(), client);
        return client;
    }

    public Client findById(String id) {
        return clients.get(id);
    }

    public List<Client> findAll() {
        return new ArrayList<>(clients.values());
    }

    public boolean existsById(String id) {
        return clients.containsKey(id);
    }

    public boolean deleteById(String id) {
        return clients.remove(id) != null;
    }
}
