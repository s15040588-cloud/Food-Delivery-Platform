package com.food.delivery.order.adapter.out.persistence;

import com.food.delivery.order.adapter.out.persistence.entity.OrderEntity;
import com.food.delivery.order.domain.model.enums.OrderStatus;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.*;
import org.springframework.data.repository.query.FluentQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
@Transactional
public class SpringDataOrder implements SpringDataOrderRepository {

    private final EntityManager em;

    public SpringDataOrder(EntityManager em) {
        this.em = em;
    }

    /* ------------------ helpers ------------------ */

    private void requireNonNull(Object obj, String message) {
        if (obj == null) throw new IllegalArgumentException(message);
    }

    /* ------------------ flush / save ------------------ */

    @Override
    public void flush() {
        em.flush();
    }

    @Override
    public <S extends OrderEntity> S saveAndFlush(S entity) {
        S merged = save(entity);
        em.flush();
        return merged;
    }

    @Override
    public <S extends OrderEntity> List<S> saveAllAndFlush(Iterable<S> entities) {
        List<S> saved = saveAll(entities);
        em.flush();
        return saved;
    }

    @Override
    public <S extends OrderEntity> S save(S entity) {
        requireNonNull(entity, "entity must not be null");
        try {
            return em.merge(entity);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            if (e instanceof OptimisticLockingFailureException) throw (OptimisticLockingFailureException) e;
            throw e;
        }
    }

    @Override
    public <S extends OrderEntity> List<S> saveAll(Iterable<S> entities) {
        requireNonNull(entities, "entities must not be null");
        List<S> result = new ArrayList<>();
        for (S e : entities) {
            if (e == null) throw new IllegalArgumentException("entity in iterable must not be null");
            result.add(em.merge(e));
        }
        return result;
    }

    /* ------------------ delete batch / single ------------------ */

    @Override
    public void deleteInBatch(Iterable<OrderEntity> entities) {
        SpringDataOrderRepository.super.deleteInBatch(entities);
    }

    @Override
    public void deleteAllInBatch(Iterable<OrderEntity> entities) {
        requireNonNull(entities, "entities must not be null");
        for (OrderEntity e : entities) {
            if (e == null) throw new IllegalArgumentException("entity in iterable must not be null");
            OrderEntity attached = em.contains(e) ? e : em.merge(e);
            em.remove(attached);
        }
        em.flush();
    }

    @Override
    public void deleteAllByIdInBatch(Iterable<UUID> uuids) {
        requireNonNull(uuids, "ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (!ids.isEmpty()) {
            em.createQuery("DELETE FROM OrderEntity o WHERE o.id IN :ids")
                    .setParameter("ids", ids)
                    .executeUpdate();
            em.flush();
        }
    }

    @Override
    public void deleteAllInBatch() {
        em.createQuery("DELETE FROM OrderEntity o").executeUpdate();
        em.flush();
    }

    @Override
    public void deleteById(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        OrderEntity found = em.find(OrderEntity.class, uuid);
        if (found != null) em.remove(found);
    }

    @Override
    public void delete(OrderEntity entity) {
        requireNonNull(entity, "entity must not be null");
        OrderEntity attached = em.contains(entity) ? entity : em.merge(entity);
        em.remove(attached);
    }

    @Override
    public void deleteAllById(Iterable<? extends UUID> uuids) {
        requireNonNull(uuids, "ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (!ids.isEmpty()) {
            em.createQuery("DELETE FROM OrderEntity o WHERE o.id IN :ids")
                    .setParameter("ids", ids)
                    .executeUpdate();
            em.flush();
        }
    }

    @Override
    public void deleteAll(Iterable<? extends OrderEntity> entities) {
        requireNonNull(entities, "entities must not be null");
        for (OrderEntity e : entities) {
            if (e == null) throw new IllegalArgumentException("entity in iterable must not be null");
            OrderEntity attached = em.contains(e) ? e : em.merge(e);
            em.remove(attached);
        }
    }

    @Override
    public void deleteAll() {
        em.createQuery("DELETE FROM OrderEntity o").executeUpdate();
        em.flush();
    }

    /* ------------------ get / reference ------------------ */

    @Override
    @Transactional(readOnly = true)
    public OrderEntity getOne(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        return em.getReference(OrderEntity.class, uuid);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderEntity getById(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        return em.getReference(OrderEntity.class, uuid);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderEntity getReferenceById(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        return em.getReference(OrderEntity.class, uuid);
    }

    /* ------------------ find / exists / count ------------------ */

    @Override
    @Transactional(readOnly = true)
    public Optional<OrderEntity> findById(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        return Optional.ofNullable(em.find(OrderEntity.class, uuid));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsById(UUID uuid) {
        requireNonNull(uuid, "id must not be null");
        Long cnt = em.createQuery("SELECT COUNT(o) FROM OrderEntity o WHERE o.id = :id", Long.class)
                .setParameter("id", uuid)
                .getSingleResult();
        return cnt != null && cnt > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEntity> findAll() {
        return em.createQuery("SELECT o FROM OrderEntity o", OrderEntity.class).getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEntity> findAllById(Iterable<UUID> uuids) {
        requireNonNull(uuids, "ids must not be null");
        List<UUID> ids = new ArrayList<>();
        for (UUID id : uuids) {
            if (id == null) throw new IllegalArgumentException("id in iterable must not be null");
            ids.add(id);
        }
        if (ids.isEmpty()) return Collections.emptyList();
        return em.createQuery("SELECT o FROM OrderEntity o WHERE o.id IN :ids", OrderEntity.class)
                .setParameter("ids", ids)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public long count() {
        Long count = em.createQuery("SELECT COUNT(o) FROM OrderEntity o", Long.class).getSingleResult();
        return count == null ? 0L : count;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderEntity> findAll(Sort sort) {
        if (sort == null || sort.isUnsorted()) return findAll();

        String orderClause = sort.stream()
                .map(order -> "o." + order.getProperty() + (order.isAscending() ? " ASC" : " DESC"))
                .collect(Collectors.joining(", "));

        TypedQuery<OrderEntity> query = em.createQuery("SELECT o FROM OrderEntity o ORDER BY " + orderClause, OrderEntity.class);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderEntity> findAll(Pageable pageable) {
        if (pageable == null || pageable.isUnpaged()) {
            List<OrderEntity> list = findAll();
            return new PageImpl<>(list);
        }

        StringBuilder qBuilder = new StringBuilder("SELECT o FROM OrderEntity o");
        Sort sort = pageable.getSort();
        if (sort != null && !sort.isUnsorted()) {
            String orderClause = sort.stream()
                    .map(order -> "o." + order.getProperty() + (order.isAscending() ? " ASC" : " DESC"))
                    .collect(Collectors.joining(", "));
            qBuilder.append(" ORDER BY ").append(orderClause);
        }

        TypedQuery<OrderEntity> query = em.createQuery(qBuilder.toString(), OrderEntity.class);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<OrderEntity> content = query.getResultList();

        Long total = em.createQuery("SELECT COUNT(o) FROM OrderEntity o", Long.class).getSingleResult();
        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    /* ------------------ findByUserId ------------------ */

    @Override
    @Transactional(readOnly = true)
    public Page<OrderEntity> findByUserId(UUID userId, Pageable pageable) {
        requireNonNull(userId, "userId must not be null");
        if (pageable == null || pageable.isUnpaged()) {
            List<OrderEntity> content = em.createQuery("SELECT o FROM OrderEntity o WHERE o.userId = :userId", OrderEntity.class)
                    .setParameter("userId", userId)
                    .getResultList();
            return new PageImpl<>(content);
        }

        StringBuilder qBuilder = new StringBuilder("SELECT o FROM OrderEntity o WHERE o.userId = :userId");

        Sort sort = pageable.getSort();
        if (sort != null && !sort.isUnsorted()) {
            String orderClause = sort.stream()
                    .map(order -> "o." + order.getProperty() + (order.isAscending() ? " ASC" : " DESC"))
                    .collect(Collectors.joining(", "));
            qBuilder.append(" ORDER BY ").append(orderClause);
        }

        TypedQuery<OrderEntity> query = em.createQuery(qBuilder.toString(), OrderEntity.class)
                .setParameter("userId", userId);
        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<OrderEntity> content = query.getResultList();

        Long total = em.createQuery("SELECT COUNT(o) FROM OrderEntity o WHERE o.userId = :userId", Long.class)
                .setParameter("userId", userId)
                .getSingleResult();

        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderEntity> findByStatusAndCreatedAtBefore(OrderStatus status, OffsetDateTime before, Pageable pageable) {
        requireNonNull(status, "status must not be null");
        requireNonNull(before, "before must not be null");

        if (pageable == null || pageable.isUnpaged()) {
            List<OrderEntity> content = em.createQuery(
                            "SELECT o FROM OrderEntity o WHERE o.status = :status AND o.createdAt < :before",
                            OrderEntity.class)
                    .setParameter("status", status)
                    .setParameter("before", before)
                    .getResultList();
            return new PageImpl<>(content);
        }

        // Строим базовый запрос
        StringBuilder queryBuilder = new StringBuilder(
                "SELECT o FROM OrderEntity o WHERE o.status = :status AND o.createdAt < :before");

        // Добавляем сортировку если есть
        Sort sort = pageable.getSort();
        if (sort != null && !sort.isUnsorted()) {
            String orderClause = sort.stream()
                    .map(order -> "o." + order.getProperty() + (order.isAscending() ? " ASC" : " DESC"))
                    .collect(Collectors.joining(", "));
            queryBuilder.append(" ORDER BY ").append(orderClause);
        }

        // Выполняем запрос для данных
        TypedQuery<OrderEntity> query = em.createQuery(queryBuilder.toString(), OrderEntity.class)
                .setParameter("status", status)
                .setParameter("before", before);

        query.setFirstResult((int) pageable.getOffset());
        query.setMaxResults(pageable.getPageSize());
        List<OrderEntity> content = query.getResultList();

        // Получаем общее количество
        Long total = em.createQuery(
                        "SELECT COUNT(o) FROM OrderEntity o WHERE o.status = :status AND o.createdAt < :before",
                        Long.class)
                .setParameter("status", status)
                .setParameter("before", before)
                .getSingleResult();

        return new PageImpl<>(content, pageable, total == null ? 0L : total);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatusAndUpdatedAtBefore(OrderStatus status, OffsetDateTime before) {
        requireNonNull(status, "status must not be null");
        requireNonNull(before, "before must not be null");

        Long count = em.createQuery(
                        "SELECT COUNT(o) FROM OrderEntity o WHERE o.status = :status AND o.updatedAt < :before",
                        Long.class)
                .setParameter("status", status)
                .setParameter("before", before)
                .getSingleResult();

        return count == null ? 0L : count;
    }


    /* ------------------ Example / FluentQuery (not implemented) ------------------ */

    @Override
    public <S extends OrderEntity> Optional<S> findOne(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented. Implement via Criteria API or delegate to JpaRepository.");
    }

    @Override
    public <S extends OrderEntity> List<S> findAll(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented.");
    }

    @Override
    public <S extends OrderEntity> List<S> findAll(Example<S> example, Sort sort) {
        throw new UnsupportedOperationException("Example queries are not implemented.");
    }

    @Override
    public <S extends OrderEntity> Page<S> findAll(Example<S> example, Pageable pageable) {
        throw new UnsupportedOperationException("Example queries are not implemented.");
    }

    @Override
    public <S extends OrderEntity> long count(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented.");
    }

    @Override
    public <S extends OrderEntity> boolean exists(Example<S> example) {
        throw new UnsupportedOperationException("Example queries are not implemented.");
    }

    @Override
    public <S extends OrderEntity, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) {
        throw new UnsupportedOperationException("Fluent Example queries are not implemented.");
    }
}
