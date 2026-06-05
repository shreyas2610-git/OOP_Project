package com.clubmanagement.util;

/**
 * Generic interface for CRUD-manageable entities.
 * Demonstrates the Interface concept in OOP.
 *
 * @param <T>  the entity type
 * @param <ID> the ID type
 */
public interface Manageable<T, ID> {

    /**
     * Create a new entity.
     *
     * @param entity the entity to create
     * @return the created entity
     */
    T create(T entity);

    /**
     * Update an existing entity.
     *
     * @param id     the ID of the entity to update
     * @param entity the updated entity data
     * @return the updated entity
     */
    T update(ID id, T entity);

    /**
     * Delete an entity by its ID.
     *
     * @param id the ID of the entity to delete
     */
    void delete(ID id);
}
