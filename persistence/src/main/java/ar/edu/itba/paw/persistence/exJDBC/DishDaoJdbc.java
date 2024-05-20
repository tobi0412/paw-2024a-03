//package ar.edu.itba.paw.persistence;
//
//import ar.edu.itba.paw.interfaces.DishDao;
//import ar.edu.itba.paw.models.Dish;
//import ar.edu.itba.paw.models.Menu;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.jdbc.core.RowMapper;
//import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
//import org.springframework.stereotype.Repository;
//
//import javax.sql.DataSource;
//import java.util.*;
//
//@Repository
//public class DishDaoJdbc implements DishDao {
//
//    private static final RowMapper<Dish> ROW_MAPPER = (rs, rowNum) -> new Dish(
//            rs.getInt("id_dish"),
//            rs.getString("name"),
//            rs.getString("description"),
//            rs.getInt("stock"),
//            rs.getBoolean("status"),
//            rs.getDouble("price"),
//            rs.getInt("fk_step"),
//            rs.getInt("fk_category"),
//            rs.getInt("fk_image"),
//            rs.getInt("fk_user")
//    );
//    private final JdbcTemplate jdbcTemplate;
//    private final static int PAGE_QUANTITY = 12;
//
//    private final SimpleJdbcInsert simpleJdbcInsert;
//    @Autowired
//    public DishDaoJdbc(final DataSource ds) {
//        jdbcTemplate = new JdbcTemplate(ds);
//        simpleJdbcInsert = new SimpleJdbcInsert(ds)
//                .usingGeneratedKeyColumns("id_dish")
//                .withTableName("dish");
//    }
//
//    @Override
//    public Dish create(String name, int category, String description, int stock, boolean status, Double price, int step, int image, int fkUser){    // TODO: CARGAR IMAGEN Y SUBIR EL ID
//
//        Map<String, Object> dishData = new HashMap<>();
//        dishData.put("name", name);
//        dishData.put("description", description);
//        dishData.put("stock", stock);
//        dishData.put("status", status);
//        dishData.put("price", price);
//        dishData.put("fk_user",fkUser);
//        dishData.put("fk_step", step);
//        dishData.put("fk_category", category);
//        dishData.put("fk_image", image);
//        dishData.put("deleted",false);
//
//        final Number generatedId = simpleJdbcInsert.executeAndReturnKey(dishData);
//        return new Dish((Integer) generatedId, name, description, stock, status, price,step, category, image, fkUser);
//    }
//
//    @Override
//    public List<Dish> getDishes(int page) {
//        String sql = "SELECT * FROM dish WHERE status = TRUE AND deleted = false LIMIT "+ PAGE_QUANTITY + " OFFSET " + (page-1)*PAGE_QUANTITY;
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//
//    @Override
//    public List<Dish> getDishes(int page, int user) {
//        String sql = "SELECT * FROM dish WHERE status = TRUE AND deleted = false AND fk_user !="+user+" LIMIT "+ PAGE_QUANTITY + " OFFSET " + (page-1)*PAGE_QUANTITY;
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//
//    @Override
//    public Optional<Dish> getDishById(int dishId) {
//        final List<Dish> list = jdbcTemplate.query("SELECT * FROM dish WHERE deleted = false AND id_dish = ? ", new Object[] { dishId }, ROW_MAPPER);
//        return list.stream().findFirst();
//    }
//
//    //TODO ver bien el parametro de barrio
//    @Override
//    public List<Dish> getDishByNeighborhood(int[] fkNeighborhood, int page) {
//
//        String sql = "SELECT * FROM dish d inner join chef c on c.id_chef = d.fk_user  WHERE status = TRUE AND deleted = false AND c.fk_neighborhood IN " + arrayToFormatString(fkNeighborhood) + " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//    }
//
//    @Override
//    public List<Dish> getDishByCategory(int[] category, int page) {
//
//        String sql = "SELECT * FROM dish WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category) + " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//
//    @Override
//    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page){
//        String sql = "SELECT * FROM dish inner join chef on dish.fk_user = chef.id_chef  WHERE status = TRUE AND deleted = false AND chef.fk_neighborhood IN " + arrayToFormatString(neighborhood) + "AND fk_category IN " + arrayToFormatString(category) + " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//    @Override
//    public List<Dish> getDishByNeighborhood(int[] fkNeighborhood, int page, int user) {
//
//        String sql = "SELECT * FROM dish d inner join chef c on c.id_chef = d.fk_user  WHERE status = TRUE AND deleted = false AND c.fk_neighborhood IN " + arrayToFormatString(fkNeighborhood) + "AND fk_user !="+user+ " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//  }
//
//    @Override
//    public List<Dish> getDishByCategory(int[] category, int page, int user) {
//
//        String sql = "SELECT * FROM dish WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category) + "AND fk_user !="+user+  " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//
//    @Override
//    public List<Dish> getDishByCategoryandNeighborhood(int[] category, int[] neighborhood, int page, int user){
//        String sql = "SELECT * FROM dish inner join chef on dish.fk_user = chef.id_chef  WHERE status = TRUE AND deleted = false AND chef.fk_neighborhood IN " + arrayToFormatString(neighborhood) + "AND fk_category IN " + arrayToFormatString(category)+ "AND fk_user !="+user+ " LIMIT "+PAGE_QUANTITY + "  OFFSET " + (page-1)*PAGE_QUANTITY;
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//
//    }
//
//    @Override
//    public List<Dish> getDishByUserAndCategories(int userId,int []category) {
//        String sql = "SELECT * FROM dish WHERE status = TRUE AND fk_user ="+userId+" AND deleted = false AND fk_category IN " + arrayToFormatString(category);
//
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//    }
//
//
//
//    public int getCantDishByNeighborhood(int fkNeighborhood) {
//        String sql = "SELECT COUNT(*) FROM dish inner join users on dish.fk_user = users.id_user WHERE fk_neighborhood = ?";
//        return jdbcTemplate.queryForObject(sql, new Object[]{fkNeighborhood}, Integer.class);
//    }
//
//    public int getCantDishByCategory(int fkCat) {
//        String sql = "SELECT COUNT(*) FROM dish WHERE fk_category = ?";
//        return jdbcTemplate.queryForObject(sql, new Object[]{fkCat}, Integer.class);
//    }
//
//    @Override
//    public List<Dish> getDishByUser(int fkUser) {
//        String sql = "SELECT * FROM dish WHERE fk_user = "+ fkUser+" AND status = true AND deleted = false ORDER BY fk_step ASC";
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//    }
//
//    @Override
//    public Menu getMenuByChef(int chefId){
//        String sql = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 1  ORDER BY fk_step ASC";
//        String sql2 = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 2 ORDER BY fk_step ASC";
//        String sql3 = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 3 ORDER BY fk_step ASC";
//
//        return new Menu(jdbcTemplate.query(sql, ROW_MAPPER), jdbcTemplate.query(sql2, ROW_MAPPER), jdbcTemplate.query(sql3, ROW_MAPPER));
//    }
//
//    @Override
//    public Menu getMenuByChef(int chefId, int[] category){
//        if(category==null){
//            return getMenuByChef(chefId);
//        }
//        String sql = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 1 AND fk_category IN " + arrayToFormatString(category) + " ORDER BY fk_step ASC";
//        String sql2 = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 2 AND fk_category IN " + arrayToFormatString(category) + " ORDER BY fk_step ASC";
//        String sql3 = "SELECT * FROM dish WHERE fk_user = "+ chefId+" AND status = true AND deleted = false AND fk_step = 3 AND fk_category IN " + arrayToFormatString(category) + "ORDER BY fk_step ASC";
//
//        return new Menu(jdbcTemplate.query(sql, ROW_MAPPER), jdbcTemplate.query(sql2, ROW_MAPPER), jdbcTemplate.query(sql3, ROW_MAPPER));
//    }
//
//    @Override
//    public void updateDish (int dishId,String name, int category, String description, int stock, Double price, int step, int image){
//        if(image != -1) {
//            String sql = "UPDATE dish SET name = ?, fk_category = ?, description = ?, stock = ?, price = ?, fk_step = ?, fk_image = ? WHERE id_dish = ?";
//            jdbcTemplate.update(sql, name, category, description, stock, price, step, image, dishId);
//        }else{
//            String sql = "UPDATE dish SET name = ?, fk_category = ?, description = ?, stock = ?, price = ?, fk_step = ? WHERE id_dish = ?";
//            jdbcTemplate.update(sql, name, category, description, stock, price, step,  dishId);
//        }
//    }
//
//    @Override
//    public List<Dish> searchDishesByName(String text) {
//        String sql = "SELECT * FROM dish WHERE name like '%"+text+"%' AND status = true AND deleted = false";
//        return jdbcTemplate.query(sql,  ROW_MAPPER);
//    }
//
//    @Override
//    public List<Dish> searchDishesByNameAndChef(String text,int idChef) {
//        String sql = "SELECT * FROM dish WHERE name like '%"+text+"%' AND status = true AND deleted = false AND fk_user = "+idChef;
//        return jdbcTemplate.query(sql,  ROW_MAPPER);
//    }
//
//    @Override
//    public List<Dish> getDishByUserWithoutStatus(int fkUser) {
//        String sql = "SELECT * FROM dish WHERE fk_user = "+ fkUser+" AND deleted = false ORDER BY status DESC, name ASC";
//        return jdbcTemplate.query(sql, ROW_MAPPER);
//    }
//
//    @Override
//    public void setAvailability(int dishId, boolean status) {
//        String sql = "UPDATE dish SET status = ? WHERE id_dish = ?";
//        jdbcTemplate.update(sql, status, dishId);
//    }
//
//    @Override
//    public int increaseStock(int dishId, int stock) {
//        String updateSql = "UPDATE dish SET stock = stock + ? WHERE id_dish = ?";
//        int updatedRows = jdbcTemplate.update(updateSql, stock, dishId);
//
//        if (updatedRows == 0) {
//            return -1;
//        } else {
//            String selectSql = "SELECT stock FROM dish WHERE id_dish = ?";
//            int newStock = jdbcTemplate.queryForObject(selectSql, new Object[]{dishId}, Integer.class);
//            if (newStock > 0)
//                setAvailability(dishId, true);
//            return newStock;
//        }
//    }
//    @Override
//    public int decreaseStock(int dishId, int stock) {
//        String updateSql = "UPDATE dish SET stock = CASE WHEN stock - ? >= 0 THEN stock - ? ELSE stock END WHERE id_dish = ?";
//        int updatedRows = jdbcTemplate.update(updateSql, stock, stock, dishId);
//
//        if (updatedRows == 0) {
//            return -1;
//        } else {
//            String selectSql = "SELECT stock FROM dish WHERE id_dish = ?";
//            int newStock = jdbcTemplate.queryForObject(selectSql, new Object[]{dishId}, Integer.class);
//            if (newStock == 0)
//                setAvailability(dishId, false);
//            return newStock;
//        }
//    }
//
//    @Override
//    public void updateStock(int userId,int newStock,int dishId){
//        String updateSql = "UPDATE dish SET stock =? WHERE id_dish = ? and fk_user = ?";
//        jdbcTemplate.update(updateSql, newStock, dishId, userId);
//    }
//
//    private String arrayToFormatString(int[] array) {
//        StringBuilder string = new StringBuilder("(");
//        for (int i = 0; i < array.length; i++) {
//            string.append(array[i]);
//            if (i < array.length - 1) {
//                string.append(", ");
//            }
//        }
//        string.append(")");
//
//        return string.toString();
//    }
//
//
//
//    @Override
//    public void deleteDish(int userId,int dishId){
//        String updateSql = "UPDATE dish SET deleted = true WHERE id_dish = ? and fk_user = ?";
//        jdbcTemplate.update(updateSql, dishId, userId);
//    }
//
//    @Override
//    public boolean nextPage(int page,int fkUser) {
//        String selectSql;
//        if(fkUser != -1) {
//            selectSql = "SELECT count(*) FROM dish  WHERE status = TRUE AND deleted = false AND fk_user !=" + fkUser;
//        }else{
//            selectSql = "SELECT count(*) FROM dish  WHERE status = TRUE AND deleted = false";
//        }
//        int cantDishes = jdbcTemplate.queryForObject(selectSql, Integer.class);
//        return cantDishes > page*PAGE_QUANTITY;
//    }
//
//    @Override
//    public boolean nextPageByCategory(int[] category, int page, int fkUser) {
//        String selectSql;
//        if(fkUser != -1) {
//            selectSql = "SELECT count(*) FROM dish  WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category) + " AND fk_user !=" + fkUser;
//        }else{
//            selectSql = "SELECT count(*) FROM dish  WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category);
//        }
//        int cantDishes = jdbcTemplate.queryForObject(selectSql, Integer.class);
//        return cantDishes > page*PAGE_QUANTITY;
//    }
//
//    @Override
//    public boolean nextPageByNeighborhood(int[] neighborhood, int page, int fkUser) {
//        String selectSql;
//        if(fkUser != -1) {
//            selectSql = "SELECT count(*) FROM dish d inner join chef c on c.id_chef = d.fk_user  WHERE status = TRUE AND deleted = false AND fk_neighborhood IN " + arrayToFormatString(neighborhood) + " AND fk_user !=" + fkUser;
//        }else{
//            selectSql = "SELECT count(*) FROM dish d inner join chef c on c.id_chef = d.fk_user  WHERE status = TRUE AND deleted = false AND fk_neighborhood IN " + arrayToFormatString(neighborhood);
//        }
//        int cantDishes = jdbcTemplate.queryForObject(selectSql, Integer.class);
//        return cantDishes > page*PAGE_QUANTITY;
//    }
//
//    @Override
//    public boolean nextPageByCategoryAndNeighborhood(int[] category, int[] neighborhood, int page, int fkUser) {
//        String selectSql;
//        if(fkUser != -1) {
//            selectSql = "SELECT count(*) FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category) + " AND fk_neighborhood IN " + arrayToFormatString(neighborhood) + " AND fk_user !=" + fkUser;
//        }else{
//            selectSql = "SELECT count(*) FROM dish d inner join chef c on c.id_chef = d.fk_user WHERE status = TRUE AND deleted = false AND fk_category IN " + arrayToFormatString(category) + " AND fk_neighborhood IN " + arrayToFormatString(neighborhood);
//        }
//        int cantDishes = jdbcTemplate.queryForObject(selectSql, Integer.class);
//        return cantDishes > page*PAGE_QUANTITY;
//    }
//
//}
