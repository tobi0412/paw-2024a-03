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
    //TODO ver este page_quantity si se puede sacar (viene del controller)
    private final static int PAGE_QUANTITY = 16;

    private String arrayToFormatString(int[] array) {
        StringBuilder string = new StringBuilder("(");
        for (int i = 0; i < array.length; i++) {
            string.append(array[i]);
            if (i < array.length - 1) {
                string.append(", ");
            }
        }
        string.append(")");

        return string.toString();
    }

    private List<Integer> idsQueryBuilder(int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/) {
        return idsQueryBuilder(neighborhoods, categories, user, page, PAGE_QUANTITY, minPrice, maxPrice, order);
    }

    private List<Integer> idsQueryBuilder(int [] neighborhoods, int [] categories, User user, int page, int pageSize, int minPrice, int maxPrice, int order/*, int minRating*/) {
        // order = 0 -> sin orden
        // order = 1 -> asc price
        // order = -1 -> desc price
        // order = 2 -> asc rating
        // order = -2 -> desc rating
        StringBuilder stringQuery = new StringBuilder("SELECT id_dish FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false ");
        if (neighborhoods != null) {
            stringQuery.append(" AND c.fk_neighborhood IN  ").append(arrayToFormatString(neighborhoods));
        }
        if (categories != null) {
            stringQuery.append(" AND fk_category IN ").append(arrayToFormatString(categories));
        }
//        if(minRating > 0 && minRating <= 5){
//            stringQuery.append(" AND d.rating >= ").append(minRating);
//        }
        if (minPrice >= 0 && maxPrice > 0 && maxPrice > minPrice) {
            stringQuery.append(" AND price BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        } else if (minPrice > 0 && maxPrice <= 0) {
            stringQuery.append(" AND price > ").append(minPrice);
        } else if (minPrice <= 0 && maxPrice > 0) {
            stringQuery.append(" AND price < ").append(maxPrice);
        }
        if (user != null) {
            stringQuery.append(" AND fk_user != ").append(user.getId());
        }
        if (order == -1) {
            stringQuery.append(" ORDER BY d.price DESC ");
        }
        if (order == 1) {
            stringQuery.append(" ORDER BY d.price ASC ");
        }
//        if (order == -2) {
//            stringQuery.append(" ORDER BY d.rating DESC ");
//        }
//        if (order == 2) {
//            stringQuery.append(" ORDER BY d.rating ASC ");
//        }

        Query query = em.createNativeQuery(stringQuery.toString());
        query.setFirstResult((page - 1) * pageSize);
        query.setMaxResults(pageSize);

        @SuppressWarnings("unchecked")
        List<Object> idObjects = query.getResultList();

        return idObjects.stream()
                .map(id -> ((Number) id).intValue())
                .collect(Collectors.toList());
    }

    public List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/){
        return getDishesById(idsQueryBuilder(neighborhoods,categories,user,page,minPrice,maxPrice,order/*, minRating*/),order);
    }

    @Override
    public List<Dish> queryBuilder (int [] neighborhoods, int [] categories, User user, int page, int size, int minPrice, int maxPrice, int order/*, int minRating*/){
        return getDishesById(idsQueryBuilder(neighborhoods,categories,user,page,size,minPrice,maxPrice,order/*, minRating*/),order);
    }

    @Override
    public long getTotalCount(int [] neighborhoods, int [] categories, User user, int minPrice, int maxPrice/*, int minRating*/) {
        StringBuilder stringQuery = new StringBuilder("SELECT COUNT(*) FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false ");
        if (neighborhoods != null) {
            stringQuery.append(" AND c.fk_neighborhood IN  ").append(arrayToFormatString(neighborhoods));
        }
        if (categories != null) {
            stringQuery.append(" AND fk_category IN ").append(arrayToFormatString(categories));
        }
//        if(minRating > 0 && minRating <= 5){
//            stringQuery.append(" AND d.rating >= ").append(minRating);
//        }
        if (minPrice >= 0 && maxPrice > 0 && maxPrice > minPrice) {
            stringQuery.append(" AND price BETWEEN ").append(minPrice).append(" AND ").append(maxPrice);
        } else if (minPrice > 0 && maxPrice <= 0) {
            stringQuery.append(" AND price > ").append(minPrice);
        } else if (minPrice <= 0 && maxPrice > 0) {
            stringQuery.append(" AND price < ").append(maxPrice);
        }
        if (user != null) {
            stringQuery.append(" AND fk_user != ").append(user.getId());
        }

        Query query = em.createNativeQuery(stringQuery.toString());
        return ((Number) query.getSingleResult()).longValue();
    }

    private List<Dish> getDishesById(List<Integer> ids, int order){
        TypedQuery<Dish> query;
        if(order == 1) {
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.price ASC", Dish.class);
        }else if(order == -1){
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.price DESC", Dish.class);
//        }else if(order == 2){
//            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.rating ASC", Dish.class);
//        }else if(order == -2){
//            query = em.createQuery("FROM Dish d WHERE d.dishId in :list ORDER BY d.rating DESC", Dish.class);
        }
        else{
            query = em.createQuery("FROM Dish d WHERE d.dishId in :list", Dish.class);
        }
        query.setParameter("list",ids);
        return query.getResultList();
    }

    private List<Dish> getDishesById(List<Integer> ids){
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.dishId in :list", Dish.class);
        query.setParameter("list",ids);
        return query.getResultList();
    }

    @Override
    public Dish create(String name, Category category, String description, int stock, boolean status, Double price, Step step, int image, Chef chef){
        Dish dish=new Dish(name,description,stock,status,price,step,category,image,chef,false/*, 0.0, 0*/);
        em.persist(dish);
        return dish;
    }

    @Override
    public Optional<Dish> getDishById(int dishId) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.id=:id", Dish.class);
        query.setParameter("id",dishId);
        return query.getResultList().stream().findFirst();
    }

    @Override
    public List<Dish> getTopDishes(int cant){
        Query query = em.createNativeQuery("SELECT DISTINCT d.id_dish, COUNT(*) as cant FROM dish d INNER JOIN order_detail od ON d.id_dish = od.id_dish WHERE d.stock > 0 GROUP BY d.id_dish ORDER BY cant DESC");
        query.setMaxResults(cant);

        @SuppressWarnings("unchecked")
        List<Object[]> idObjects = query.getResultList();
        List<Integer> idList = new ArrayList<>();
        for(Object[] result : idObjects) {
            int idChef = ((Number) result[0]).intValue();
            idList.add(idChef);
        }
        return getDishesById(idList);
    }

    @Override
    public List<Dish> getDishByUserAndCategories(User user, Category[] category ) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.category IN :cat AND d.chef =:user AND status = true AND deleted = false", Dish.class);
        query.setParameter("cat", Arrays.asList(category));
        query.setParameter("user",user);
        return query.getResultList();
    }

    @Override
    public List<Dish> getDishByUser(User user) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.chef=:user", Dish.class);
        query.setParameter("user",user);
        return query.getResultList();
    }

    @Override
    public Menu getMenuByChef(Chef chef){

        TypedQuery<Dish> query1 = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query1.setParameter("user",chef);
        query1.setParameter("step",Step.ENTRADA);

        TypedQuery<Dish> query2 = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query2.setParameter("user",chef);
        query2.setParameter("step",Step.PRINCIPAL);

        TypedQuery<Dish> query3 = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query3.setParameter("user",chef);
        query3.setParameter("step",Step.POSTRE);


        return new Menu(query1.getResultList(), query2.getResultList(), query3.getResultList());
    }

    @Override
    public Menu getMenuByChef(Chef chef, Category[] categories){
        if(categories == null) {
            return getMenuByChef(chef);
        }

        List<Category> l = Arrays.asList(categories);

        TypedQuery<Dish> query1 = em.createQuery("FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query1.setParameter("user",chef);
        query1.setParameter("cat", l);
        query1.setParameter("step",Step.ENTRADA);

        TypedQuery<Dish> query2 = em.createQuery("FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query2.setParameter("user",chef);
        query2.setParameter("cat", l);
        query2.setParameter("step",Step.PRINCIPAL);

        TypedQuery<Dish> query3 = em.createQuery("FROM Dish d WHERE d.category IN :cat AND d.status = TRUE AND d.deleted = FALSE AND d.stock > 0 AND d.chef=:user AND step = :step", Dish.class);
        query3.setParameter("user",chef);
        query3.setParameter("cat", l);
        query3.setParameter("step",Step.POSTRE);

        return new Menu(query1.getResultList(), query2.getResultList(), query3.getResultList());
    }

    @Override
    public List<Dish> searchDishesByName(String text) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = false AND LOWER(d.name) LIKE LOWER(:text) ", Dish.class);
        query.setParameter("text", "%" + text + "%");
        return query.getResultList();
    }

    @Override
    public List<Dish> searchDishesByNameAndChef(String text,Chef chef) {

        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.status = TRUE AND d.deleted = false AND LOWER(d.name) LIKE LOWER(:text)  AND d.chef != :chef", Dish.class);
        query.setParameter("text", "%" + SQLEscape.escapeSql(text) + "%");
        query.setParameter("chef",chef);
        return query.getResultList();
    }

    @Override
    public List<Dish> getDishByUserWithoutStatus(User user) {
        TypedQuery<Dish> query = em.createQuery("FROM Dish d WHERE d.deleted = FALSE AND d.chef=:user ORDER BY d.status DESC , d.stock DESC , d.name ASC", Dish.class);
        query.setParameter("user", user);
        return query.getResultList();
    }

    @Override
    public void setAvailability(int dishId, boolean status) {
        Dish dish = getDishById(dishId).orElse(null);
        if(dish!=null){
            dish.setStatus(status);
        }
    }

    @Override
    public int increaseStock(int dishId, int stock) {
        Dish dish = getDishById(dishId).orElse(null);
        if(dish == null) {
            return -1;
        }
        int newStock = dish.getStock()+stock;
        changeStock(dish,newStock);
        return newStock;
    }
    @Override
    public int decreaseStock(int dishId, int stock) {
        Dish dish = getDishById(dishId).orElse(null);
        if(dish == null) {
            return -1;
        }
        int oldStock = dish.getStock();
        if(stock>oldStock) {
            return -1;
        }
        int newStock = oldStock-stock;
        changeStock(dish,newStock);
        return newStock;
    }

    @Override
    public void updateStock(int newStock,int dishId){
        Dish dish = getDishById(dishId).orElse(null);
        if(dish != null) {
            changeStock(dish, newStock);
        }

    }

    private void changeStock(Dish d, int n) {
        d.setStock(n);
    }

    @Override
    public void deleteDish(int dishId){
        Dish dish = getDishById(dishId).orElse(null);
        if(dish!=null){
            dish.setDeleted(true);
        }
    }

    @Override
    public void updateDish (int dishId,String name, Category category, String description, int stock, Double price, Step step, int image){
        Dish dish = getDishById(dishId).orElse(null);
        if(dish!=null){
            if(image != -1) {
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
    public boolean nextPage(int [] neighborhoods, int [] categories, User user, int page, int minPrice, int maxPrice, int order/*, int minRating*/){
       return !idsQueryBuilder(neighborhoods,categories,user,page+1,minPrice,maxPrice,order/*, minRating*/).isEmpty();
    }
}
