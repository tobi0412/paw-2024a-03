package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.DishDao;
import ar.edu.itba.paw.models.*;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class DishDaoJPA implements DishDao {

    @PersistenceContext
    private EntityManager em;

    // Helper method to convert int array to List for safe parameter binding
    private List<Integer> arrayToList(int[] array) {
        if (array == null) {
            return null;
        }
        List<Integer> list = new ArrayList<>();
        for (int value : array) {
            list.add(value);
        }
        return list;
    }

    private List<Integer> idsQueryBuilder(int[] neighborhoods, int[] categories, User user, int page, int pageSize,
            int minPrice, int maxPrice, int order, String searchText/* , int minRating */) {
        // order = 0 -> sin orden
        // order = 1 -> asc price
        // order = -1 -> desc price
        // order = 2 -> asc rating
        // order = -2 -> desc rating
        StringBuilder stringQuery = new StringBuilder(
                "SELECT id_dish FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false AND stock > 0 ");

        int paramIndex = 1;
        List<Object> parameters = new ArrayList<>();

        if (neighborhoods != null && neighborhoods.length > 0) {
            stringQuery.append(" AND c.fk_neighborhood IN (?").append(paramIndex++).append(")");
            parameters.add(arrayToList(neighborhoods));
        }
        if (categories != null && categories.length > 0) {
            stringQuery.append(" AND fk_category IN (?").append(paramIndex++).append(")");
            parameters.add(arrayToList(categories));
        }
        if (minPrice >= 0 && maxPrice > 0 && maxPrice > minPrice) {
            stringQuery.append(" AND price BETWEEN ?").append(paramIndex++).append(" AND ?").append(paramIndex++);
            parameters.add(minPrice);
            parameters.add(maxPrice);
        } else if (minPrice > 0 && maxPrice <= 0) {
            stringQuery.append(" AND price > ?").append(paramIndex++);
            parameters.add(minPrice);
        } else if (minPrice <= 0 && maxPrice > 0) {
            stringQuery.append(" AND price < ?").append(paramIndex++);
            parameters.add(maxPrice);
        }
        if (user != null) {
            stringQuery.append(" AND fk_user = ?").append(paramIndex++);
            parameters.add(user.getId());
        }
        if (searchText != null && !searchText.trim().isEmpty()) {
            stringQuery.append(" AND LOWER(d.name) LIKE LOWER(?").append(paramIndex++).append(") ESCAPE '\\' ");
            parameters.add("%" + SQLEscape.escapeLikePattern(searchText.trim()) + "%");
        }
        if (order == -1) {
            stringQuery.append(" ORDER BY d.price DESC ");
        }
        if (order == 1) {
            stringQuery.append(" ORDER BY d.price ASC ");
        }

        Query query = em.createNativeQuery(stringQuery.toString());

        // Set all parameters
        for (int i = 0; i < parameters.size(); i++) {
            Object param = parameters.get(i);
            if (param instanceof List) {
                // For IN clauses, we need to set each value individually
                @SuppressWarnings("unchecked")
                List<Integer> list = (List<Integer>) param;
                query.setParameter(i + 1, list);
            } else {
                query.setParameter(i + 1, param);
            }
        }

        query.setFirstResult((page - 1) * pageSize);
        query.setMaxResults(pageSize);

        @SuppressWarnings("unchecked")
        List<Object> idObjects = query.getResultList();

        return idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());
    }

    @Override
    public List<Dish> queryBuilder(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText/* , int minRating */) {
        return getDishesById(idsQueryBuilder(neighborhoods, categories, user, page, size, minPrice, maxPrice, order,
                searchText/* , minRating */), order);
    }

    @Override
    public long getTotalCount(int[] neighborhoods, int[] categories, User user, int minPrice, int maxPrice,
            String searchText/* , int minRating */) {
        StringBuilder stringQuery = new StringBuilder(
                "SELECT COUNT(*) FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false AND stock > 0 ");

        int paramIndex = 1;
        List<Object> parameters = new ArrayList<>();

        if (neighborhoods != null && neighborhoods.length > 0) {
            stringQuery.append(" AND c.fk_neighborhood IN (?").append(paramIndex++).append(")");
            parameters.add(arrayToList(neighborhoods));
        }
        if (categories != null && categories.length > 0) {
            stringQuery.append(" AND fk_category IN (?").append(paramIndex++).append(")");
            parameters.add(arrayToList(categories));
        }
        if (minPrice >= 0 && maxPrice > 0 && maxPrice > minPrice) {
            stringQuery.append(" AND price BETWEEN ?").append(paramIndex++).append(" AND ?").append(paramIndex++);
            parameters.add(minPrice);
            parameters.add(maxPrice);
        } else if (minPrice > 0 && maxPrice <= 0) {
            stringQuery.append(" AND price > ?").append(paramIndex++);
            parameters.add(minPrice);
        } else if (minPrice <= 0 && maxPrice > 0) {
            stringQuery.append(" AND price < ?").append(paramIndex++);
            parameters.add(maxPrice);
        }
        if (user != null) {
            stringQuery.append(" AND fk_user = ?").append(paramIndex++);
            parameters.add(user.getId());
        }
        if (searchText != null && !searchText.trim().isEmpty()) {
            stringQuery.append(" AND LOWER(d.name) LIKE LOWER(?").append(paramIndex++).append(") ESCAPE '\\' ");
            parameters.add("%" + SQLEscape.escapeLikePattern(searchText.trim()) + "%");
        }

        Query query = em.createNativeQuery(stringQuery.toString());

        // Set all parameters
        for (int i = 0; i < parameters.size(); i++) {
            Object param = parameters.get(i);
            if (param instanceof List) {
                @SuppressWarnings("unchecked")
                List<Integer> list = (List<Integer>) param;
                query.setParameter(i + 1, list);
            } else {
                query.setParameter(i + 1, param);
            }
        }

        return ((Number) query.getSingleResult()).longValue();
    }

    private List<Dish> getDishesById(List<Integer> ids, int order) {
        TypedQuery<Dish> query;
        if (order == 1) {
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.price ASC", Dish.class);
        } else if (order == -1) {
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.price DESC", Dish.class);
        } else {
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list", Dish.class);
        }
        query.setParameter("list", ids);
        return query.getResultList();
    }

    private List<Dish> getDishesById(List<Integer> ids) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.dishId in :list", Dish.class);
        query.setParameter("list", ids);
        return query.getResultList();
    }

    @Override
    public Dish create(String name, Category category, String description, int stock, boolean status, Double price,
            Step step, int image, Chef chef) {
        Dish dish = new Dish(name, description, stock, status, price, step, category, image, chef, false/* , 0.0, 0 */);
        em.persist(dish);
        return dish;
    }

    @Override
    public Optional<Dish> getDishById(int dishId) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.id=:id", Dish.class);
        query.setParameter("id", dishId);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public List<Dish> getTopDishes(int cant) {
        Query query = em.createNativeQuery(
                "SELECT DISTINCT d.id_dish, COUNT(*) as cant FROM dish d INNER JOIN order_detail od ON d.id_dish = od.id_dish WHERE d.stock > 0 GROUP BY d.id_dish ORDER BY cant DESC");
        query.setMaxResults(cant);

        @SuppressWarnings("unchecked")
        List<Object[]> idObjects = query.getResultList();
        List<Integer> idList = new ArrayList<>();
        for (Object[] result : idObjects) {
            int idChef = ((Number) result[0]).intValue();
            idList.add(idChef);
        }
        return getDishesById(idList);
    }

    @Override
    public List<Dish> getDishByUserAndCategories(User user, Category[] category) {
        TypedQuery<Dish> query = em.createQuery(
                "FROM Dish d WHERE d.category IN :cat AND d.chef =:user AND status = true AND deleted = false",
                Dish.class);
        query.setParameter("cat", Arrays.asList(category));
        query.setParameter("user", user);
        return query.getResultList();
    }

    @Override
    public List<Dish> getDishByUser(User user) {
        TypedQuery<Dish> query = em
                .createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.chef=:user", Dish.class);
        query.setParameter("user", user);
        return query.getResultList();
    }

    @Override
    public Map<Integer, Integer> countDishesByChefs(List<Integer> chefIds) {
        if (chefIds == null || chefIds.isEmpty()) {
            return new HashMap<>();
        }
        
        Query query = em.createNativeQuery(
                "SELECT d.fk_user, COUNT(*) FROM dish d " +
                "WHERE d.fk_user IN :chefIds AND d.status = TRUE AND d.deleted = FALSE " +
                "GROUP BY d.fk_user"
        );
        query.setParameter("chefIds", chefIds);
        
        @SuppressWarnings("unchecked")
        List<Object[]> results = query.getResultList();
        
        Map<Integer, Integer> dishCounts = new HashMap<>();
        for (Object[] result : results) {
            Integer chefId = ((Number) result[0]).intValue();
            Long count = ((Number) result[1]).longValue();
            dishCounts.put(chefId, count.intValue());
        }
        
        // Ensure all chef IDs are in the map (with count 0 if no dishes)
        for (Integer chefId : chefIds) {
            dishCounts.putIfAbsent(chefId, 0);
        }
        
        return dishCounts;
    }

    @Override
    public Menu getMenuByChef(Chef chef) {

        TypedQuery<Dish> query1 = em.createQuery(
                "FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query1.setParameter("user", chef);
        query1.setParameter("step", Step.ENTRADA);

        TypedQuery<Dish> query2 = em.createQuery(
                "FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query2.setParameter("user", chef);
        query2.setParameter("step", Step.PRINCIPAL);

        TypedQuery<Dish> query3 = em.createQuery(
                "FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query3.setParameter("user", chef);
        query3.setParameter("step", Step.POSTRE);

        return new Menu(query1.getResultList(), query2.getResultList(), query3.getResultList());
    }

    @Override
    public Menu getMenuByChef(Chef chef, Category[] categories) {
        if (categories == null) {
            return getMenuByChef(chef);
        }

        List<Category> l = Arrays.asList(categories);

        TypedQuery<Dish> query1 = em.createQuery(
                "FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query1.setParameter("user", chef);
        query1.setParameter("cat", l);
        query1.setParameter("step", Step.ENTRADA);

        TypedQuery<Dish> query2 = em.createQuery(
                "FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query2.setParameter("user", chef);
        query2.setParameter("cat", l);
        query2.setParameter("step", Step.PRINCIPAL);

        TypedQuery<Dish> query3 = em.createQuery(
                "FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step",
                Dish.class);
        query3.setParameter("user", chef);
        query3.setParameter("cat", l);
        query3.setParameter("step", Step.POSTRE);

        return new Menu(query1.getResultList(), query2.getResultList(), query3.getResultList());
    }

    @Override
    public List<Dish> searchDishesByName(String text) {
        TypedQuery<Dish> query = em.createQuery(
                "FROM Dish d WHERE d.status = TRUE AND d.deleted = false AND LOWER(d.name) LIKE LOWER(:text) ESCAPE '\\' ",
                Dish.class);
        query.setParameter("text", "%" + SQLEscape.escapeLikePattern(text) + "%");
        return query.getResultList();
    }

    @Override
    public List<Dish> searchDishesByNameAndChef(String text, Chef chef) {

        TypedQuery<Dish> query = em.createQuery(
                "FROM Dish d WHERE d.status = TRUE AND d.deleted = false AND LOWER(d.name) LIKE LOWER(:text) ESCAPE '\\' AND d.chef != :chef",
                Dish.class);
        query.setParameter("text", "%" + SQLEscape.escapeLikePattern(text) + "%");
        query.setParameter("chef", chef);
        return query.getResultList();
    }

    @Override
    public List<Dish> getDishByUserWithoutStatus(User user) {
        TypedQuery<Dish> query = em.createQuery(
                "FROM Dish d WHERE d.deleted = FALSE AND d.chef=:user ORDER BY d.status DESC , d.stock DESC , d.name ASC",
                Dish.class);
        query.setParameter("user", user);
        return query.getResultList();
    }

    @Override
    public void setAvailability(int dishId, boolean status) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish != null) {
            dish.setStatus(status);
        }
    }

    @Override
    public int increaseStock(int dishId, int stock) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish == null) {
            return -1;
        }
        int newStock = dish.getStock() + stock;
        changeStock(dish, newStock);
        return newStock;
    }

    @Override
    public int decreaseStock(int dishId, int stock) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish == null) {
            return -1;
        }
        int oldStock = dish.getStock();
        if (stock > oldStock) {
            return -1;
        }
        int newStock = oldStock - stock;
        changeStock(dish, newStock);
        return newStock;
    }

    @Override
    public void updateStock(int newStock, int dishId) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish != null) {
            changeStock(dish, newStock);
        }

    }

    private void changeStock(Dish d, int n) {
        d.setStock(n);
    }

    @Override
    public void deleteDish(int dishId) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish != null) {
            dish.setDeleted(true);
        }
    }

    @Override
    public void updateDish(int dishId, String name, Category category, String description, int stock, Double price,
            Step step, int image) {
        Dish dish = getDishById(dishId).orElse(null);
        if (dish != null) {
            if (image != -1) {
                dish.setFkImage(image);
            }
            dish.setName(SQLEscape.escapeSql(name));
            dish.setCategory(category);
            dish.setDescription(SQLEscape.escapeSql(description));
            dish.setStock(stock);
            dish.setPrice(price);
            dish.setStep(step);
        }
    }

    @Override
    public boolean nextPage(int[] neighborhoods, int[] categories, User user, int page, int size, int minPrice,
            int maxPrice, int order, String searchText/* , int minRating */) {
        return !idsQueryBuilder(neighborhoods, categories, user, page + 1, size, minPrice, maxPrice, order,
                searchText/* , minRating */).isEmpty();
    }
}
