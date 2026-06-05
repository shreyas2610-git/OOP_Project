package com.clubmanagement.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Base implementation of SupabaseRepository using Spring RestTemplate.
 */
public abstract class BaseSupabaseRepository<T, ID> implements SupabaseRepository<T, ID> {

    @Autowired
    protected RestTemplate supabaseRestTemplate;

    @Autowired
    protected String supabaseUrl;

    private final Class<T> entityClass;
    private final Class<T[]> arrayClass;
    private final String tableName;

    protected BaseSupabaseRepository(Class<T> entityClass, Class<T[]> arrayClass, String tableName) {
        this.entityClass = entityClass;
        this.arrayClass = arrayClass;
        this.tableName = tableName;
    }

    protected String getBaseUrl() {
        return supabaseUrl + "/rest/v1/" + tableName;
    }

    @Override
    public Optional<T> findById(ID id) {
        String url = getBaseUrl() + "?id=eq." + id;
        try {
            T[] results = supabaseRestTemplate.getForObject(url, arrayClass);
            if (results != null && results.length > 0) {
                return Optional.of(results[0]);
            }
        } catch (Exception e) {
            // Log/handling
        }
        return Optional.empty();
    }

    @Override
    public List<T> findAll() {
        String url = getBaseUrl();
        try {
            T[] results = supabaseRestTemplate.getForObject(url, arrayClass);
            if (results != null) {
                return Arrays.asList(results);
            }
        } catch (Exception e) {
            // Log/handling
        }
        return List.of();
    }

    @Override
    public T save(T entity) {
        ID id = getEntityId(entity);
        if (id == null) {
            // Insert
            String url = getBaseUrl();
            HttpHeaders headers = new HttpHeaders();
            headers.add("Prefer", "return=representation");
            HttpEntity<T> request = new HttpEntity<>(entity, headers);
            ResponseEntity<T[]> response = supabaseRestTemplate.postForEntity(url, request, arrayClass);
            if (response.getBody() != null && response.getBody().length > 0) {
                return response.getBody()[0];
            }
        } else {
            // Update
            String url = getBaseUrl() + "?id=eq." + id;
            HttpHeaders headers = new HttpHeaders();
            headers.add("Prefer", "return=representation");
            HttpEntity<T> request = new HttpEntity<>(entity, headers);
            ResponseEntity<T[]> response = supabaseRestTemplate.exchange(url, HttpMethod.PATCH, request, arrayClass);
            if (response.getBody() != null && response.getBody().length > 0) {
                return response.getBody()[0];
            }
        }
        return entity;
    }

    @Override
    public void deleteById(ID id) {
        String url = getBaseUrl() + "?id=eq." + id;
        supabaseRestTemplate.delete(url);
    }

    @Override
    public long count() {
        return findAll().size();
    }

    @Override
    public void deleteAll() {
        String url = getBaseUrl() + "?id=gt.0";
        supabaseRestTemplate.delete(url);
    }

    @SuppressWarnings("unchecked")
    private ID getEntityId(T entity) {
        try {
            return (ID) entity.getClass().getMethod("getId").invoke(entity);
        } catch (Exception e) {
            return null;
        }
    }
}
