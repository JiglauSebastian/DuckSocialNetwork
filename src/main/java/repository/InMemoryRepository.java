package repository;

import domain.Entity;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementare generica in memorie a repository-ului.
 * Gestioneaza si auto-incrementarea ID-urilor de tip Long.
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {
    protected Map<ID, E> entities;
    private long currentId = 0L;

    public InMemoryRepository() {
        this.entities = new HashMap<>();
    }

    @Override
    public E findOne(ID id) {
        if (id == null) return null;
        return entities.get(id);
    }

    @Override
    public Collection<E> findAll() {
        return entities.values();
    }

    @SuppressWarnings("unchecked")
    protected void generateId(E entity) {
        if (entity.getId() == null) {
            try {
                currentId++;
                entity.setId((ID)(Long)currentId);
            } catch (ClassCastException ignored) {
            }
        }
    }

    @Override
    public E save(E entity) {
        if (entity == null) throw new IllegalArgumentException("Entitatea nu poate fi nula.");
        generateId(entity);
        if (entity.getId() == null) {
            throw new IllegalArgumentException("Entitatile compozite (ex: Friendship) trebuie sa aiba ID-ul setat.");
        }
        if (entities.containsKey(entity.getId())) {
            return entity;
        }
        entities.put(entity.getId(), entity);
        return null;
    }

    @Override
    public E delete(ID id) {
        if (id == null) return null;
        return entities.remove(id);
    }
}
