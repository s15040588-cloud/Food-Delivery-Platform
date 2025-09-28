package com.food.delivery.order.adapter.out.persistence;

import com.food.delivery.order.adapter.out.persistence.entity.PaymentEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Transactional
public class SpringDataPayment implements SpringDataPaymentRepository {

    private final EntityManager em;

    public SpringDataPayment(EntityManager em) {
        this.em = em;
    }

    /* ------------------ simple helpers ------------------ */

    private boolean isCollectionEmpty(Iterable<?> it) {
        return it == null || !it.iterator().hasNext();
    }

    /* ------------------ flush / save ------------------ */

    @Override
    public void flush() {
        em.flush();
    }

    @Override
    public <S extends PaymentEntity> S saveAndFlush(S entity) {
        S merged = em.merge(entity);
        em.flush();
        return merged;
    }

    @Override
    public <S extends PaymentEntity> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> result = saveAll(entities);
        em.flush();
        return result;
    }

    @Override
    public <S extends PaymentEntity> S save(S entity) {
        // use merge: works for transient and detached instances
        try {
            S merged = em.merge(entity);
            return merged;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            // optimistic locking, etc.
            if (e instanceof OptimisticLockingFailureException) throw (OptimisticLockingFailureException) e;
            throw e;
        }
    }

    @Override
    public <S extends PaymentEntity> List<S> saveAll(Iterable<S> entities) {
        if (entities == null) throw new IllegalArgumentException("Entities must not be null");
        List<S> result = new ArrayList<>();
        for (S e : entities) {
            if (e == null) throw new IllegalArgumentException("Entity in iterable must not be null");
            result.add(em.merge(e));
        }
        return result;
    }

    /* ------------------ delete (batch / single) ------------------ */

    @Override
    public void deleteInBatch(Iterable<PaymentEntity> entities) {
        SpringDataPaymentRepository.super.deleteInBatch(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<PaymentEntity> entities) {
        if (entities == null) throw new IllegalArgumentException("entities must not be null");
        for (PaymentEntity entity : entities) {
            if (entity == null) throw new IllegalArgumentException("entity in iterable must not be null");
            PaymentEntity attached = em.contains(entity) ? entity : em.merge(entity);
            em.remove(attached);
        }
        em.flush();
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {
        if (uuids == null) throw new IllegalArgumentException("ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (ids.isEmpty()) return;
        em.createQuery("DELETE FROM PaymentEntity p WHERE p.id IN :ids")
                .setParameter("ids", ids)
                .executeUpdate();
        em.flush();
    }

    @Override
    public void deleteAllInBatch() {
        em.createQuery("DELETE FROM PaymentEntity p").executeUpdate();
        em.flush();
    }

    @Override
    public void deleteById(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        PaymentEntity found = em.find(PaymentEntity.class, uuid);
        if (found != null) em.remove(found);
    }

    @Override
    public void delete(PaymentEntity entity) {
        if (entity == null) throw new IllegalArgumentException("entity must not be null");
        PaymentEntity attached = em.contains(entity) ? entity : em.merge(entity);
        em.remove(attached);
    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {
        if (uuids == null) throw new IllegalArgumentException("ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (ids.isEmpty()) return;
        em.createQuery("DELETE FROM PaymentEntity p WHERE p.id IN :ids")
                .setParameter("ids", ids)
                .executeUpdate();
        em.flush();
    }

    @Override
    public void deleteAll(Iterable<? extends PaymentEntity> entities) {
        if (entities == null) throw new IllegalArgumentException("entities must not be null");
        for (PaymentEntity e : entities) {
            if (e == null) throw new IllegalArgumentException("entity in iterable must not be null");
            PaymentEntity attached = em.contains(e) ? e : em.merge(e);
            em.remove(attached);
        }
    }

    @Override
    public void deleteAll() {
        em.createQuery("DELETE FROM PaymentEntity p").executeUpdate();
        em.flush();
    }

    /* ------------------ get / reference ------------------ */

    @Override
    @Transactional(readOnly = true)
    public PaymentEntity getOne(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        return em.getReference(PaymentEntity.class, uuid);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentEntity getById(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        return em.getReference(PaymentEntity.class, uuid);
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentEntity getReferenceById(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        return em.getReference(PaymentEntity.class, uuid);
    }

    /* ------------------ find / exists / count ------------------ */

    @Override
    @Transactional(readOnly = true)
    public Optional<PaymentEntity> findById(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        return Optional.ofNullable(em.find(PaymentEntity.class, uuid));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID uuid) {
        if (uuid == null) throw new IllegalArgumentException("id must not be null");
        Long cnt = em.createQuery("SELECT COUNT(p) FROM PaymentEntity p WHERE p.id = :id", Long.class)
                .setParameter("id", uuid)
                .getSingleResult();
        return cnt != null && cnt > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentEntity> findAll() {
        return em.createQuery("SELECT p FROM PaymentEntity p", PaymentEntity.class).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentEntity> findAllById(Iterable<UUID> uuids) {
        if (uuids == null) throw new IllegalArgumentException("ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (ids.isEmpty()) return Collections.emptyList();
        return em.createQuery("SELECT p FROM PaymentEntity p WHERE p.id IN :ids", PaymentEntity.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        Long count = em.createQuery("SELECT COUNT(p) FROM PaymentEntity p", Long.class).getSingleResult();
        return count == null ? 0L : count;
    }

    @Override
    public List<PaymentEntity> findAll(Sort sort) {
        if (sort == null || sort.isUnsorted()) return findAll();

        String orderClause = sort.stream()
                .map(order -> {
                    String property = order.getProperty();
                    String dir = order.isAscending() ? "ASC" : "DESC";
                    // naive property quoting — assumes property names match entity attributes
                    return "p." + property + " " + dir;
                })
                .collect(Collectors.joining(", "));

        String q = "SELECT p FROM PaymentEntity p ORDER BY " + orderClause;
        TypedQuery<PaymentEntity> query = em.createQuery(q, PaymentEntity.class);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentEntity> findAll(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            List<PaymentEntity> list = findAll();
            return new PageImpl<>(list);
        }

        StringBuilder qBuilder = new StringBuilder("SELECT p FROM PaymentEntity p");
        Sort sort = pageable.getSort();
        if (sort != null && !sort.isUnsorted()) {
            String orderClause = sort.stream()
                    .map(order -> "p." + order.getProperty() + (order.isAscending() ? " ASC" : " DESC"))
                    .collect(Collectors.joining(", "));
            qBuilder.append(" ORDER BY ").append(orderClause);
        }

        TypedQuery<PaymentEntity> query = em.createQuery(qBuilder.toString(), PaymentEntity.class);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<PaymentEntity> content = query.getResultList();

        Long total = em.createQuery("SELECT COUNT(p) FROM PaymentEntity p", Long.class).getSingleResult();
        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    /* ------------------ Example / FluentQuery related (not implemented) ------------------ */

    @Override
    public <S extends PaymentEntity> Optional<S> findOne(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository. " +
                "Consider delegating to a Spring Data JpaRepository or implement via Criteria API.");
    }

    @Override
    public <S extends PaymentEntity> List<S> findAll(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository.");
    }

    @Override
    public <S extends PaymentEntity> List<S> findAll(Example<S> example, Sort sort) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository.");
    }

    @Override
    public <S extends PaymentEntity> Page<S> findAll(Example<S> example, Pageable pageable) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository.");
    }

    @Override
    public <S extends PaymentEntity> long count(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository.");
    }

    @Override
    public <S extends PaymentEntity> boolean exists(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented in this manual repository.");
    }

    @Override
    public <S extends PaymentEntity, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        throw new UnsupportedOperationException("Fluent Example queries are not implemented in this manual repository.");
    }

    /* ------------------ remaining simple operations ------------------ */

    public <S extends PaymentEntity> List<S> findAll(Example<S> example, Pageable pageable, Sort sort) {
        // This signature probably doesn't exist; keep for safety if your interface had different overloads.
        throw new UnsupportedOperationException("Not implemented.");
    }
}
