package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.OrderDao;
import ar.edu.itba.paw.models.*;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class OrderDaoJPA implements OrderDao {

    @PersistenceContext
    private EntityManager em;

    private final static int ORDER_QUANTITY = 12;

    private final static int CURRENT_ORDER_QUANTITY = 3;

    @Override
    public Order create(User user, Chef chef, LocalDateTime date) {
        final Order order = new Order(user, chef, date, OrderStatus.PENDING_CONFIRMATION, null, PaymentMethod.UNDEFINED,
                false, false, null, false);
        em.persist(order);
        return order;
    }

    @Override
    public Order lastUnfinishedOrder(User user, Chef chef) {
        TypedQuery<Order> query = em.createQuery(
                "FROM Order o WHERE o.user = :user AND o.chef = :chef AND confirmed = false ORDER BY date DESC",
                Order.class);
        query.setParameter("user", user);
        query.setParameter("chef", chef);
        List<Order> list = query.getResultList();
        if (list != null && !list.isEmpty()) {
            return query.getResultList().get(0);
        } else {
            return null;
        }
    }

    @Override
    public int[] getCantSales(Chef chef) {
        String sql = "SELECT fk_code_payment, COUNT(*) AS order_count FROM orders WHERE fk_chef = ?1 GROUP BY fk_code_payment";

        List<Object[]> results = em.createNativeQuery(sql)
                .setParameter(1, chef.getId())
                .getResultList();

        int[] ret = new int[7];

        for (Object[] result : results) {
            int code = ((Number) result[0]).intValue();
            int cant = ((Number) result[1]).intValue();
            if (code > 0 && code <= ret.length) {
                ret[code - 1] = cant;
            }
        }
        return ret;
    }

    @Override
    public List<Order> getOrders(User user, int page, int size) {
        Query query = em.createNativeQuery("SELECT id_order FROM orders WHERE fk_user = ?1 ORDER BY date DESC");
        query.setParameter(1, user.getId());
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Object> idObjects = query.getResultList();

        TypedQuery<Order> finalQuery = em.createQuery("FROM Order o WHERE o.id IN ?1 ORDER BY date DESC", Order.class);
        finalQuery.setParameter(1, idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList()));
        return finalQuery.getResultList();
    }

    @Override
    public List<Order> getCurrentOrders(User user, int page) {
        Query query = em.createNativeQuery(
                "SELECT id_order FROM orders WHERE fk_user = ?1 AND confirmed = true AND fk_code_payment <> 5 AND fk_code_payment <> 2 ORDER BY date DESC");
        query.setParameter(1, user.getId());
        query.setFirstResult((page - 1) * CURRENT_ORDER_QUANTITY);
        query.setMaxResults(CURRENT_ORDER_QUANTITY);

        List<Object> idObjects = query.getResultList();

        TypedQuery<Order> finalQuery = em.createQuery("FROM Order o WHERE o.id IN ?1 ORDER BY date DESC", Order.class);
        finalQuery.setParameter(1, idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList()));
        return finalQuery.getResultList();
    }

    @Override
    public boolean currentOrderNextPage(User user, int page) {
        Query query = em.createNativeQuery(
                "SELECT id_order FROM orders WHERE fk_user = ?1 AND confirmed = true AND fk_code_payment <> 5 ORDER BY date DESC");
        query.setParameter(1, user.getId());
        query.setFirstResult((page) * CURRENT_ORDER_QUANTITY);
        query.setMaxResults(CURRENT_ORDER_QUANTITY);

        List<Object> idObjects = query.getResultList();
        return !idObjects.isEmpty();
    }

    @Override
    public boolean nextPage(User user, int page) {
        page++;
        Query query = em.createNativeQuery("SELECT id_order FROM orders WHERE fk_user = ?1 ORDER BY date DESC");
        query.setParameter(1, user.getId());
        query.setFirstResult((page - 1) * ORDER_QUANTITY);
        query.setMaxResults(ORDER_QUANTITY);

        List<Object> idObjects = query.getResultList();
        List<Integer> l = idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());
        return !l.isEmpty();
    }

    @Override
    public List<Order> getOrdersFromUserByFkOrderPayment(User user, OrderStatus status) {
        TypedQuery<Order> query = em.createQuery(
                "FROM Order o WHERE o.user = :user AND o.status = :code AND confirmed = true  ORDER BY date DESC",
                Order.class);
        query.setParameter("user", user);
        query.setParameter("code", status);
        return query.getResultList();
    }

    @Override
    public List<Order> getOrdersFromUserByStatus(User user, OrderStatus status, int page, int size) {
        // First get IDs with pagination
        Query query = em.createNativeQuery(
                "SELECT id_order FROM orders WHERE fk_user = ?1 AND fk_code_payment = ?2 ORDER BY date DESC");
        query.setParameter(1, user.getId());
        query.setParameter(2, status.getCode());
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Object> idObjects = query.getResultList();
        List<Integer> ids = idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        // Then get full Order objects
        TypedQuery<Order> finalQuery = em.createQuery("FROM Order o WHERE o.id IN ?1 ORDER BY date DESC", Order.class);
        finalQuery.setParameter(1, ids);
        return finalQuery.getResultList();
    }

    @Override
    public long getTotalOrdersCountByStatus(User user, OrderStatus status) {
        String countQ = "SELECT count(o.id) FROM Order o WHERE o.user = :user AND o.status = :status";
        TypedQuery<Long> countQuery = em.createQuery(countQ, Long.class);
        countQuery.setParameter("user", user);
        countQuery.setParameter("status", status);
        return countQuery.getSingleResult();
    }

    private List<Integer> idsQueryBuilder(Chef chef, OrderStatus status, int page, int size) {
        int statusCode = status.getCode();
        Query query = em.createNativeQuery(
                "SELECT id_order FROM orders WHERE fk_chef = ?1 AND fk_code_payment = ?2 ORDER BY date DESC");
        query.setParameter(1, chef.getId());
        query.setParameter(2, statusCode);
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Object> idObjects = query.getResultList();

        return idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());
    }

    @Override
    public List<Order> getOrdersFromChefByStatus(Chef chef, OrderStatus status, int page, int size) {
        List<Integer> ids = idsQueryBuilder(chef, status, page, size);
        if (ids.isEmpty()) {
            return new ArrayList<>();
        }
        TypedQuery<Order> finalQuery = em.createQuery("FROM Order o WHERE o.id IN ?1 ORDER BY date DESC", Order.class);
        finalQuery.setParameter(1, ids);
        return finalQuery.getResultList();
    }

    public List<Order> getAllOrdersFromChef(Chef chef, int page, int size) {
        Query query = em.createNativeQuery("SELECT id_order FROM orders WHERE fk_chef = ?1 ORDER BY date DESC");
        query.setParameter(1, chef.getId());
        query.setFirstResult((page - 1) * size);
        query.setMaxResults(size);

        List<Object> idObjects = query.getResultList();
        List<Integer> ids = idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return new ArrayList<>();
        }

        TypedQuery<Order> finalQuery = em.createQuery("FROM Order o WHERE o.id IN ?1 ORDER BY date DESC", Order.class);
        finalQuery.setParameter(1, ids);
        return finalQuery.getResultList();
    }

    @Override
    public boolean nextPage(Chef chef, OrderStatus status, int page, int size) {
        return !idsQueryBuilder(chef, status, page + 1, size).isEmpty();
    }

    @Override
    public Optional<Order> getOrderById(int id) {
        TypedQuery<Order> query = em.createQuery("from Order where id = :id ", Order.class);
        query.setParameter("id", id);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public void updatePaymentStatus(int idOrder, OrderStatus newStatus) {
        Order o = getOrderById(idOrder).orElse(null);
        if (o != null) {
            o.setStatus(newStatus);
            // Cuando el chef confirma el pago, marcamos la orden como paga sin importar el
            // método
            if (newStatus == OrderStatus.PAYMENT_MADE) {
                o.setPaid(true);
            } else if (newStatus == OrderStatus.PENDING_PAYMENT || newStatus == OrderStatus.REJECTED) {
                // Si el pago vuelve a revisión o se rechaza, quitamos la marca de pago
                o.setPaid(false);
            }
        }
    }

    @Override
    public Order uploadPaymentReceipt(int orderId, int image) {
        Order o = getOrderById(orderId).orElse(null);
        if (o != null) {
            // El comprobante queda pendiente de revisión: mantener estado y pago en espera
            o.setPaid(false);
            o.setFkImagePayment(image);
            o.setStatus(OrderStatus.PENDING_PAYMENT);
        }
        return o;
    }

    @Override
    public void rejectPayment(int orderId) {
        Order o = getOrderById(orderId).orElse(null);
        if (o != null) {
            o.setPaid(false);
            o.setStatus(OrderStatus.PENDING_PAYMENT);
            o.setFkImagePayment(null);
        }
    }

    @Override
    public void finishOrder(int orderId, PaymentMethod paymentMethod, String baseUrl, Locale locale) {
        Order o = getOrderById(orderId).orElse(null);

        if (o != null) {
            o.setPaymentMethod(paymentMethod);
            o.setPaid(paymentMethod.getCode() == PaymentMethod.CASH.getCode());
            o.setConfirmed(true);

        }
    }

    @Override
    public void setRated(Order order) {
        if (order != null) {
            order.setRated(true);
        }
    }

    @Override
    public long getTotalSalesCount(Chef chef) {
        String countQ = "SELECT count(o.id) FROM Order o WHERE o.chef = :chef";
        TypedQuery<Long> countQuery = em.createQuery(countQ, Long.class);
        countQuery.setParameter("chef", chef);
        return countQuery.getSingleResult();
    }

    @Override
    public long getTotalOrdersCount(User user) {
        String countQ = "SELECT count(o.id) FROM Order o WHERE o.user = :user";
        TypedQuery<Long> countQuery = em.createQuery(countQ, Long.class);
        countQuery.setParameter("user", user);
        return countQuery.getSingleResult();
    }
}
