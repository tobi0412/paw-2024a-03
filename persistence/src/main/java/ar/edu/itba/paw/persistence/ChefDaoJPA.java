package ar.edu.itba.paw.persistence;//package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.interfaces.ChefDao;
import ar.edu.itba.paw.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.Query;
import javax.persistence.TypedQuery;
import javax.sql.DataSource;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ChefDaoJPA implements ChefDao {

    @PersistenceContext
    private EntityManager em;
    private final static int PAGE_QUANTITY = 16;
    @Override
    public Chef registerChef(User user, Neighborhood neighborhood, String address, int fkImage, String description,boolean cash, boolean transfer, String cbu) {
//        System.out.println("Voy a registrar como chef al user de id: "+user.getId());
//        Chef chef = new Chef(user,neighborhood,address,fkImage,description);
//        em.persist(chef);
//        return chef;
        Double rating = 0.0;
        int ratingQty = 0;

        String sql = "INSERT INTO Chef (id_chef, fk_neighborhood, address, fk_image, description,cash,transfer,cbu,rating,ratingQty) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Query query = em.createNativeQuery(sql);

        query.setParameter(1, user.getId());
        query.setParameter(2, neighborhood.getId());
        query.setParameter(3, address);
        query.setParameter(4, fkImage);
        query.setParameter(5, description);
        query.setParameter(6,cash);
        query.setParameter(7,transfer);
        query.setParameter(8,cbu);
        query.setParameter(9, rating);
        query.setParameter(10, ratingQty);
        query.executeUpdate();
        return new Chef(user, neighborhood, address, fkImage, description,cash,  transfer, cbu, rating, ratingQty);
    }

//    @Override
//    public List<Chef> getChefs(User user, int page, int orderBy) {
//        Query query;
//        if(user == null){
//            query = em.createNativeQuery("SELECT id_chef FROM chef WHERE id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//        }else {
//            query = em.createNativeQuery("SELECT id_chef FROM chef where id_chef != :id and id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0) ");
//            query.setParameter("id", user.getId());
//        }
//        query.setFirstResult((page-1)*PAGE_QUANTITY);
//        query.setMaxResults(PAGE_QUANTITY);
//
//        @SuppressWarnings("unchecked")
//        List<Object> idObjects = query.getResultList();
//        List<Integer> idList = idObjects.stream()
//                .map(id -> ((Number) id).intValue())
//                .collect(Collectors.toList());
//
//        if (idList.isEmpty()) {
//            return new ArrayList<>();
//        }
//        return getChefsById(idList, orderBy);
//    }

    private List<Chef> getChefsById(List<Integer> ids, int orderBy) {
        TypedQuery<Chef> query;
        if (orderBy == 2) {
            query = em.createQuery("FROM Chef c WHERE c.id in :list ORDER BY c.rating ASC", Chef.class);
        } else if (orderBy == -2) {
            query = em.createQuery("FROM Chef c WHERE c.id in :list ORDER BY c.rating DESC", Chef.class);
        }else if(orderBy == 3){
            List<Chef> chefs = em.createQuery("FROM Chef c WHERE c.id IN :list", Chef.class)
                    .setParameter("list", ids)
                    .getResultList();
            Map<Integer, Integer> idOrderMap = new HashMap<>();
            for (int i = 0; i < ids.size(); i++) {
                idOrderMap.put(ids.get(i), i);
            }
            chefs.sort(Comparator.comparingInt(chef -> idOrderMap.get(chef.getId())));
            return chefs;
        }else {
            query = em.createQuery("FROM Chef c WHERE c.id in :list", Chef.class);
        }
        query.setParameter("list", ids);
        return query.getResultList();

    }

    public List <Chef> queryBuilder(int [] neighborhoods, int [] categories, User user, int page, int orderBy, int minRating){
        return getChefsById(idsQueryBuilder(neighborhoods,categories,user,page,orderBy, minRating), orderBy);
    }

    private List<Integer> idsQueryBuilder(int [] neighborhoods, int [] categories, User user, int page, int orderBy, int minRating) {
        //order = 0 -> sin orden
        // order = 2 -> asc rating
        // order = -2 -> desc rating
        // order = 3 -> asc ventas
        //StringBuilder stringQuery = new StringBuilder("SELECT DISTINCT id_chef FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0) ");
        StringBuilder stringQuery;
        if(orderBy == 3){
            stringQuery = new StringBuilder("SELECT id_chef, MAX(c.rating) AS max_rating, sum(od.quantity) as cant FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef INNER JOIN orders o ON c.id_chef = o.fk_chef INNER JOIN order_detail od ON od.id_order = o.id_order WHERE id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0) ");
        }else {
            stringQuery = new StringBuilder("SELECT id_chef, MAX(c.rating) AS max_rating FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0) ");
        }
        if (neighborhoods != null) {
            stringQuery.append(" AND c.fk_neighborhood IN  ").append(arrayToFormatString(neighborhoods));
        }
        if (categories != null) {
            stringQuery.append(" AND d.fk_category IN ").append(arrayToFormatString(categories));
        }
        if(minRating >= 0 && minRating <= 5){
            stringQuery.append(" AND c.rating >= ").append(minRating);
        }
        if (user != null) {
            stringQuery.append(" AND d.fk_user != ").append(user.getId());
        }
        stringQuery.append(" AND d.stock > 0 GROUP BY id_chef "); // Group by id_chef para que funcione DISTINCT
        if (orderBy == -2) {
            stringQuery.append(" ORDER BY c.rating DESC ");
        } else if (orderBy == 2) {
            stringQuery.append(" ORDER BY c.rating ASC ");
        }else if(orderBy == 3){
            stringQuery.append(" ORDER BY cant DESC ");
        }
        System.out.println("QUERYYYYYY:" + stringQuery);
        Query query = em.createNativeQuery(stringQuery.toString());
        query.setFirstResult((page - 1) * PAGE_QUANTITY);
        query.setMaxResults(PAGE_QUANTITY);

        List<Object[]> results = query.getResultList();

        List<Integer> idObjects = new ArrayList<>();
        for(Object[] result : results) {
            idObjects.add((Integer) result[0]);
        }
        return idObjects;
    }


    private List<Chef> getChefsById(List<Integer> ids){
        TypedQuery<Chef> query = em.createQuery("FROM Chef c WHERE c.id in :list", Chef.class);
        query.setParameter("list",ids);
        return query.getResultList();
    }

    @Override
    public List<Chef> getTopChefs(int cant){
        Query query = em.createNativeQuery("SELECT DISTINCT id_chef, COUNT(*) as cant FROM chef c INNER JOIN orders o ON c.id_chef = o.fk_chef INNER JOIN order_detail d ON d.id_order = o.id_order GROUP BY id_chef ORDER BY cant DESC");
        query.setMaxResults(cant);

        @SuppressWarnings("unchecked")
        List<Object[]> idObjects = query.getResultList();
        List<Integer> idList = new ArrayList<>();
        for(Object[] result : idObjects) {
            int idChef = ((Number) result[0]).intValue();
            idList.add(idChef);
        }
        if (idList.isEmpty()) {
            return new ArrayList<>();
        }
        return getChefsById(idList);
    }
    @Override
    public Optional<Chef> findChefById(int id) {
        return Optional.ofNullable(em.find(Chef.class, id));
    }

    @Override
    public List<Chef> searchChefsByName(String text) {
        TypedQuery<Chef> query = em.createQuery("SELECT c FROM Chef c WHERE LOWER( c.firstName) LIKE LOWER(:text) OR LOWER(c.lastName)  LIKE LOWER(:text)", Chef.class);
        query.setParameter("text", "%" + text + "%");
        return query.getResultList();
    }

    @Override
    public Chef editChef(int id, String firstName, String lastName, String phone, String address, String description, Neighborhood neighborhood, int image,boolean cash, boolean transfer, String cbu) {
        Chef chef = findChefById(id).orElse(null);
        if(chef!=null){
            if(image!=-1){
                chef.setFkImage(image);
            }
            chef.setFirstName(firstName);
            chef.setLastName(lastName);
            chef.setAddress(address);
            chef.setNeighborhood(neighborhood);
            chef.setDescription(description);
            chef.setPhoneNumber(phone);
            chef.setCash(cash);
            chef.setTransfer(transfer);
            chef.setCbu(cbu);
        }
        return chef;
    }

    @Override
    public boolean nextPage(int [] neighborhoods, int [] categories, User user, int page, int orderBy, int minRating){
        return !idsQueryBuilder(neighborhoods,categories,user,page+1, orderBy, minRating).isEmpty();
    }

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

    public void rateChef(Chef chef, int rating) {
        if(chef!=null){
            chef.rate(rating);
        }
        em.merge(chef);
    }
    //
//    @Override
//    public List<Chef> getChefsByCategory(int[] cat, User user, int page) {
//        Query query;
//        if(user == null){
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_category IN "+ arrayToFormatString(cat)+" AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//        }else {
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_user != :id AND d.fk_category IN "+ arrayToFormatString(cat)+" AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//            query.setParameter("id", user.getId());
//        }
//        query.setFirstResult((page-1)*PAGE_QUANTITY);
//        query.setMaxResults(PAGE_QUANTITY);
//        @SuppressWarnings("unchecked")
//        List<Object> idObjects = query.getResultList();
//        List<Integer> idList = idObjects.stream()
//                .map(id -> ((Number) id).intValue())
//                .collect(Collectors.toList());
//
//        if (idList.isEmpty()) {
//            return new ArrayList<>();
//        }
//        return getChefsById(idList);
//    }
//    @Override
//    public List<Chef> getChefsByNeighborhood(int[] neigh, User user, int page) {
//        Query query;
//        if(user == null){
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c WHERE c.fk_neighborhood IN"+arrayToFormatString(neigh)+" AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//        }else {
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c WHERE c.fk_neighborhood IN"+arrayToFormatString(neigh)+" AND c.id_chef != :id AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//            query.setParameter("id", user.getId());
//        }
//        query.setFirstResult((page-1)*PAGE_QUANTITY);
//        query.setMaxResults(PAGE_QUANTITY);
//        @SuppressWarnings("unchecked")
//        List<Object> idObjects = query.getResultList();
//        List<Integer> idList = idObjects.stream()
//                .map(id -> ((Number) id).intValue())
//                .collect(Collectors.toList());
//
//        if (idList.isEmpty()) {
//            return new ArrayList<>();
//        }
//        return getChefsById(idList);
//    }
//
//    @Override
//    public List<Chef> getChefsByCategoryAndNeighborhood(int[] cat, int[] neigh, User user, int page) {
//        Query query;
//        if(user == null){
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_category IN "+ arrayToFormatString(cat)+" AND c.fk_neighborhood IN"+arrayToFormatString(neigh)+" AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//        }else {
//            query = em.createNativeQuery("SELECT DISTINCT id_chef FROM chef c INNER JOIN dish d ON d.fk_user = c.id_chef WHERE d.fk_user != :id AND d.fk_category IN "+ arrayToFormatString(cat)+" AND c.fk_neighborhood IN"+arrayToFormatString(neigh)+" AND c.id_chef IN (SELECT DISTINCT fk_user FROM dish WHERE deleted = false AND status = true AND stock > 0)");
//            query.setParameter("id", user.getId());
//        }
//        query.setFirstResult((page-1)*PAGE_QUANTITY);
//        query.setMaxResults(PAGE_QUANTITY);
//        @SuppressWarnings("unchecked")
//        List<Object> idObjects = query.getResultList();
//        List<Integer> idList = idObjects.stream()
//                .map(id -> ((Number) id).intValue())
//                .collect(Collectors.toList());
//
//        if (idList.isEmpty()) {
//            return new ArrayList<>();
//        }
//        return getChefsById(idList);
//    }


}
