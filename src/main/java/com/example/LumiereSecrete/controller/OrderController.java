package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping
    public String list(Model model) {
        String sql = """
            SELECT o.orderid, o.totalamount, o.createdat,
                   COALESCE(u.firstname || ' ' || u.lastname, '') AS username,
                   s.namestatus AS statusname,
                   st.name AS storename
            FROM orders o
            LEFT JOIN users u ON o.userid = u.userid
            LEFT JOIN status s ON o.statusid = s.statusid
            LEFT JOIN stores st ON o.storeid = st.storeid
            ORDER BY o.orderid DESC
        """;
        model.addAttribute("user", new User());
        model.addAttribute("orders", jdbc.queryForList(sql));
        model.addAttribute("users", jdbc.queryForList("SELECT userid, firstname, lastname FROM users"));
        model.addAttribute("stores", jdbc.queryForList("SELECT storeid, name FROM stores"));
        model.addAttribute("statuses", jdbc.queryForList("SELECT statusid, namestatus FROM status"));
        model.addAttribute("order", new HashMap<String, Object>()); // ✅ пустой объект
        return "orders";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer orderid,
                       @RequestParam double totalamount,
                       @RequestParam Integer userid,
                       @RequestParam Integer statusid,
                       @RequestParam Integer storeid) {
        if (orderid != null) {
            jdbc.update("UPDATE orders SET totalamount=?, userid=?, statusid=?, storeid=? WHERE orderid=?",
                    totalamount, userid, statusid, storeid, orderid);
        } else {
            jdbc.update("INSERT INTO orders(totalamount, userid, statusid, storeid) VALUES (?, ?, ?, ?)",
                    totalamount, userid, statusid, storeid);
        }
        return "redirect:/orders";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        model.addAttribute("order", jdbc.queryForMap("SELECT * FROM orders WHERE orderid=?", id));
        model.addAttribute("orders", jdbc.queryForList("""
            SELECT o.orderid, o.totalamount, o.createdat,
                   COALESCE(u.firstname || ' ' || u.lastname, '') AS username,
                   s.namestatus AS statusname,
                   st.name AS storename
            FROM orders o
            LEFT JOIN users u ON o.userid = u.userid
            LEFT JOIN status s ON o.statusid = s.statusid
            LEFT JOIN stores st ON o.storeid = st.storeid
            ORDER BY o.orderid DESC
        """));
        model.addAttribute("users", jdbc.queryForList("SELECT userid, firstname, lastname FROM users"));
        model.addAttribute("stores", jdbc.queryForList("SELECT storeid, name FROM stores"));
        model.addAttribute("statuses", jdbc.queryForList("SELECT statusid, namestatus FROM status"));
        return "orders";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        jdbc.update("DELETE FROM orders WHERE orderid=?", id);
        return "redirect:/orders";
    }
}
