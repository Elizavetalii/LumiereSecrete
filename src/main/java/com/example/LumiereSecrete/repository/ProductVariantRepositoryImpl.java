package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.controller.ProductVariantController.VariantForm;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ProductVariantRepositoryImpl implements ProductVariantRepository {

    private final JdbcTemplate jdbc;
    private final BeanPropertyRowMapper<VariantForm> formRowMapper =
            new BeanPropertyRowMapper<>(VariantForm.class);

    public ProductVariantRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        String sortOrder = "ASC".equalsIgnoreCase(sortDir) ? "ASC" : "DESC";
        String validatedSortBy = switch (sortBy == null ? "" : sortBy.toLowerCase()) {
            case "productname" -> "p.name";
            case "colorname"   -> "c.namecolor";
            case "sizename"    -> "s.size";
            case "price"       -> "pv.price";
            case "quantity"    -> "pv.quantity";
            case "storename"   -> "st.name";
            default            -> "pv.productvariantid";
        };

        String baseSql = """
            SELECT pv.productvariantid, pv.structure, pv.price, pv.quantity,
                   pv.photo, pv.description, pv.productid, pv.colorid, pv.sizeid, pv.storeid,
                   p.name AS productname,
                   c.namecolor AS colorname, c.gemstoneid,
                   s.size AS sizename,
                   st.name AS storename
            FROM productvariant pv
            LEFT JOIN products p ON pv.productid = p.productid
            LEFT JOIN colors   c ON pv.colorid   = c.gemstoneid
            LEFT JOIN sizes    s ON pv.sizeid    = s.sizeid
            LEFT JOIN stores   st ON pv.storeid  = st.storeid
        """;

        List<Object> params = new ArrayList<>();
        String where = "";
        if (search != null && !search.isBlank()) {
            where = """
                WHERE p.name ILIKE ? OR c.namecolor ILIKE ? OR s.size ILIKE ?
                   OR pv.structure ILIKE ? OR st.name ILIKE ?
            """;
            String term = "%" + search + "%";
            params.add(term); params.add(term); params.add(term); params.add(term); params.add(term);
        }

        String sql = baseSql + where + " ORDER BY " + validatedSortBy + " " + sortOrder;
        return jdbc.queryForList(sql, params.toArray());
    }

    @Override
    public VariantForm findById(Integer id) throws EmptyResultDataAccessException {
        try {
            return jdbc.queryForObject("""
                SELECT productvariantid, productid, colorid, sizeid, structure, price,
                       photo, description, quantity, storeid
                FROM productvariant
                WHERE productvariantid = ?
            """, formRowMapper, id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("Variant with ID " + id + " not found", 1);
        }
    }

    @Override
    public void save(VariantForm form) {
        if (form.getProductvariantid() != null) {
            jdbc.update("""
                UPDATE productvariant
                   SET productid=?, colorid=?, sizeid=?, structure=?, price=?,
                       photo=?, description=?, quantity=?, storeid=?
                 WHERE productvariantid=?
            """,
                    form.getProductid(), form.getColorid(), form.getSizeid(), form.getStructure(),
                    form.getPrice(), form.getPhoto(), form.getDescription(), form.getQuantity(),
                    form.getStoreid(), form.getProductvariantid()
            );
        } else {
            jdbc.update("""
                INSERT INTO productvariant
                    (productid, colorid, sizeid, structure, price, photo, description, quantity, storeid)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
                    form.getProductid(), form.getColorid(), form.getSizeid(), form.getStructure(),
                    form.getPrice(), form.getPhoto(), form.getDescription(), form.getQuantity(),
                    form.getStoreid()
            );
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM productvariant WHERE productvariantid = ?", id);
    }

    @Override
    public void deleteMultiple(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return;
        String inSql = String.join(",", java.util.Collections.nCopies(ids.size(), "?"));
        jdbc.update("DELETE FROM productvariant WHERE productvariantid IN (" + inSql + ")", ids.toArray());
    }

    @Override
    public List<Map<String, Object>> findAllProducts() {
        return jdbc.queryForList("SELECT productid, name FROM products ORDER BY name");
    }

    @Override
    public List<Map<String, Object>> findAllColors() {
        return jdbc.queryForList("SELECT gemstoneid, namecolor FROM colors ORDER BY namecolor");
    }

    @Override
    public List<Map<String, Object>> findAllSizes() {
        return jdbc.queryForList("SELECT sizeid, size FROM sizes ORDER BY size");
    }

    @Override
    public List<Map<String, Object>> findAllStores() {
        return jdbc.queryForList("SELECT storeid, name FROM stores ORDER BY name");
    }

    @Override
    public VariantForm getNewForm() {
        return new VariantForm();
    }
}
