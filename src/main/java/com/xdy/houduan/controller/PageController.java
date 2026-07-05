package com.xdy.houduan.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.xdy.houduan.model.Category;
import com.xdy.houduan.model.Product;
import com.xdy.houduan.model.SysUser;
import com.xdy.houduan.model.SysUserRole;
import com.xdy.houduan.model.Cart;
import com.xdy.houduan.model.Order;
import com.xdy.houduan.model.FreqAddress;
import com.xdy.houduan.service.CategoryService;
import com.xdy.houduan.service.ProductService;
import com.xdy.houduan.service.OrderService;
import com.xdy.houduan.mapper.CategoryMapper;
import com.xdy.houduan.mapper.SysUserMapper;
import com.xdy.houduan.mapper.SysUserRoleMapper;
import com.xdy.houduan.mapper.CartMapper;
import com.xdy.houduan.mapper.OrderMapper;
import com.xdy.houduan.mapper.FreqAddressMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Controller
public class PageController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ProductService productService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private FreqAddressMapper freqAddressMapper;

    @Autowired
    private javax.sql.DataSource dataSource;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/welcome")
    public String welcome() {
        return "welcome";
    }

    @GetMapping("/product/list")
    public String productList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer catId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            Model model) {
        PageHelper.startPage(page, pageSize);
        List<Product> list = productService.search(name, catId, minPrice, maxPrice);
        PageInfo<Product> pageInfo = new PageInfo<>(list);

        // 直接使用mapper查询，绕过缓存
        List<Category> categories = categoryMapper.findAll();
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("categories", categories);
        model.addAttribute("name", name);
        model.addAttribute("catId", catId);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "product/list";
    }

    @GetMapping("/product/add")
    public String productAdd(Model model) {
        List<Category> categories = categoryMapper.findAll();
        model.addAttribute("categories", categories);
        return "product/form";
    }

    @GetMapping("/product/edit/{id}")
    public String productEdit(@PathVariable Integer id, Model model) {
        Product product = productService.findByIdWithCategory(id);
        List<Category> categories = categoryMapper.findAll();
        model.addAttribute("product", product);
        model.addAttribute("categories", categories);
        return "product/form";
    }

    @GetMapping("/category/list")
    public String categoryList(Model model) {
        List<Category> categories = categoryMapper.findAll();
        model.addAttribute("categories", categories);
        return "category/list";
    }

    @GetMapping("/debug/categories")
    @ResponseBody
    public java.util.Map<String, Object> debugCategories() {
        // 直接JDBC查询，绕过所有缓存和mapper
        java.util.List<java.util.Map<String, Object>> result = new java.util.ArrayList<>();
        try (java.sql.Connection conn = dataSource.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement("SELECT id, name FROM category ORDER BY id");
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                java.util.Map<String, Object> map = new java.util.HashMap<>();
                int id = rs.getInt("id");
                String name = rs.getString("name");
                map.put("id", id);
                map.put("name", name);
                map.put("nameHex", name != null ? bytesToHex(name.getBytes(java.nio.charset.StandardCharsets.UTF_8)) : null);
                // 也检查原始字节
                byte[] rawBytes = rs.getBytes("name") != null ? rs.getBytes("name") : null;
                map.put("rawHex", rawBytes != null ? bytesToHex(rawBytes) : null);
                result.add(map);
            }
        } catch (Exception e) {
            result.add(java.util.Collections.singletonMap("error", e.getMessage()));
        }
        java.util.Map<String, Object> response = new java.util.HashMap<>();
        response.put("categories", result);
        response.put("count", result.size());
        return response;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @GetMapping("/category/add")
    public String categoryAdd() {
        return "category/form";
    }

    @GetMapping("/category/edit/{id}")
    public String categoryEdit(@PathVariable Integer id, Model model) {
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        return "category/form";
    }

    @GetMapping("/shopping-cart")
    public String cartList() {
        return "cart/list";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/doRegister")
    public String doRegister(@RequestParam String username,
                             @RequestParam String account,
                             @RequestParam String password,
                             @RequestParam String confirmPassword,
                             Model model) {
        if (username == null || username.trim().isEmpty()) {
            model.addAttribute("errorMsg", "用户名不能为空");
            return "register";
        }
        if (account == null || account.trim().isEmpty()) {
            model.addAttribute("errorMsg", "账号不能为空");
            return "register";
        }
        if (!account.matches("\\d+")) {
            model.addAttribute("errorMsg", "账号必须是纯数字");
            return "register";
        }
        if (password == null || password.length() < 6) {
            model.addAttribute("errorMsg", "密码长度不能少于6位");
            return "register";
        }
        if (!password.equals(confirmPassword)) {
            model.addAttribute("errorMsg", "两次输入的密码不一致");
            return "register";
        }
        if (sysUserMapper.findByAccount(account.trim()) != null) {
            model.addAttribute("errorMsg", "该账号已被注册");
            return "register";
        }

        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setAccount(account.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.setActive(1);
        sysUserMapper.insert(user);

        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(2);
        sysUserRoleMapper.insert(userRole);

        model.addAttribute("successMsg", "注册成功，请登录");
        return "register";
    }

    @GetMapping("/user/list")
    public String userList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Model model) {
        PageHelper.startPage(page, pageSize);
        List<SysUser> list = sysUserMapper.findAll();
        PageInfo<SysUser> pageInfo = new PageInfo<>(list);
        // 查询每个用户的订单数量（容错：表不存在时返回空map）
        Map<Integer, Integer> orderCountMap = new HashMap<>();
        try {
            for (SysUser user : pageInfo.getList()) {
                orderCountMap.put(user.getId(), orderMapper.countByUserId(user.getId()));
            }
        } catch (Exception e) {
            // t_order 表可能不存在，忽略错误，订单数显示为0
        }
        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("orderCountMap", orderCountMap);
        return "user/list";
    }

    @GetMapping("/admin/user/{userId}/orders")
    @ResponseBody
    public Map<String, Object> adminUserOrders(@PathVariable Integer userId) {
        Map<String, Object> result = new HashMap<>();
        List<Order> orders = orderMapper.findByUserId(userId);
        for (Order order : orders) {
            order.setItems(orderMapper.findItemsByOrderId(order.getId()));
        }
        result.put("success", true);
        result.put("orders", orders);
        return result;
    }

    @GetMapping("/user/form")
    public String userForm(@RequestParam(required = false) Integer id, Model model) {
        if (id != null) {
            SysUser user = sysUserMapper.findById(id);
            if (user != null) {
                List<String> roles = sysUserMapper.findRolesByUserId(id);
                user.setRoles(roles);
                model.addAttribute("user", user);
            }
        }
        return "user/form";
    }

    // ========== 订单模块 ==========

    @GetMapping("/order/confirm")
    public String orderConfirm() {
        return "order/confirm";
    }

    @GetMapping("/order/list")
    public String orderList(Authentication auth, Model model) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        List<Order> orders = orderMapper.findByUserId(user.getId());
        for (Order order : orders) {
            order.setItems(orderMapper.findItemsByOrderId(order.getId()));
        }
        model.addAttribute("orders", orders);
        return "order/list";
    }

    @GetMapping("/order/detail/{id}")
    public String orderDetail(@PathVariable Integer id, Authentication auth, Model model) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        Order order = orderService.getOrderWithItems(id);
        if (order == null || !order.getUserId().equals(user.getId())) {
            return "redirect:/order/list";
        }
        model.addAttribute("order", order);
        return "order/detail";
    }

    @PostMapping("/order/create")
    @ResponseBody
    public Map<String, Object> createOrder(
            @RequestParam List<Integer> cartIds,
            @RequestParam String receiverName,
            @RequestParam String receiverPhone,
            @RequestParam String address,
            @RequestParam String payMethod,
            Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        List<Cart> cartItems = cartMapper.findByIds(cartIds);

        Map<String, Object> result = new java.util.HashMap<>();
        if (cartItems.isEmpty()) {
            result.put("success", false);
            result.put("message", "购物车为空");
            return result;
        }

        Order order = orderService.createOrder(user.getId(), cartItems,
                receiverName, receiverPhone, address, payMethod);

        result.put("success", true);
        result.put("orderId", order.getId());
        result.put("orderNo", order.getOrderNo());
        return result;
    }

    @PostMapping("/order/pay/{id}")
    @ResponseBody
    public Map<String, Object> payOrder(@PathVariable Integer id, Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        Order order = orderMapper.findById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        if (order == null || !order.getUserId().equals(user.getId())) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return result;
        }
        orderMapper.markPaid(id);
        result.put("success", true);
        return result;
    }

    @PostMapping("/order/cancel/{id}")
    @ResponseBody
    public Map<String, Object> cancelOrder(@PathVariable Integer id, Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        Order order = orderMapper.findById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        if (order == null || !order.getUserId().equals(user.getId())) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return result;
        }
        if (!"pending".equals(order.getStatus())) {
            result.put("success", false);
            result.put("message", "只能取消待支付的订单");
            return result;
        }
        orderMapper.updateStatus(id, "cancelled");
        result.put("success", true);
        return result;
    }

    @PostMapping("/order/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteOrder(@PathVariable Integer id, Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        Order order = orderMapper.findById(id);
        Map<String, Object> result = new java.util.HashMap<>();
        if (order == null || !order.getUserId().equals(user.getId())) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return result;
        }
        orderMapper.deleteById(id);
        result.put("success", true);
        return result;
    }

    // ========== 常用地址 ==========

    @GetMapping("/address/list")
    public String addressList(Authentication auth, Model model) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        List<FreqAddress> addresses = freqAddressMapper.findByUserId(user.getId());
        model.addAttribute("addresses", addresses);
        return "address/list";
    }

    @GetMapping("/address/api/list")
    @ResponseBody
    public List<FreqAddress> addressApiList(Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        return freqAddressMapper.findByUserId(user.getId());
    }

    @PostMapping("/address/save")
    @ResponseBody
    public Map<String, Object> saveAddress(
            @RequestParam(required = false) Integer id,
            @RequestParam String receiverName,
            @RequestParam String receiverPhone,
            @RequestParam String address,
            @RequestParam(defaultValue = "0") Integer isDefault,
            Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        Map<String, Object> result = new java.util.HashMap<>();

        if (isDefault != null && isDefault == 1) {
            freqAddressMapper.clearDefault(user.getId());
        }

        FreqAddress addr = new FreqAddress();
        addr.setUserId(user.getId());
        addr.setReceiverName(receiverName);
        addr.setReceiverPhone(receiverPhone);
        addr.setAddress(address);
        addr.setIsDefault(isDefault != null ? isDefault : 0);

        if (id != null) {
            addr.setId(id);
            freqAddressMapper.update(addr);
        } else {
            freqAddressMapper.insert(addr);
        }
        result.put("success", true);
        return result;
    }

    @PostMapping("/address/delete/{id}")
    @ResponseBody
    public Map<String, Object> deleteAddress(@PathVariable Integer id, Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        freqAddressMapper.deleteByIdAndUserId(id, user.getId());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        return result;
    }

    @PostMapping("/address/setDefault/{id}")
    @ResponseBody
    public Map<String, Object> setDefaultAddress(@PathVariable Integer id, Authentication auth) {
        SysUser user = sysUserMapper.findByAccount(auth.getName());
        freqAddressMapper.clearDefault(user.getId());
        freqAddressMapper.setDefault(id, user.getId());
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        return result;
    }

    @GetMapping("/debug/order-tables")
    @ResponseBody
    public Map<String, Object> debugOrderTables() {
        Map<String, Object> result = new java.util.HashMap<>();
        try (java.sql.Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            java.sql.ResultSet rs1 = stmt.executeQuery("SHOW TABLES LIKE 't_order'");
            result.put("t_order_exists", rs1.next());
            java.sql.ResultSet rs2 = stmt.executeQuery("SHOW TABLES LIKE 't_order_item'");
            result.put("t_order_item_exists", rs2.next());

            if (!(boolean) result.get("t_order_exists")) {
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS t_order (" +
                    "    id INT AUTO_INCREMENT PRIMARY KEY," +
                    "    order_no VARCHAR(50) NOT NULL UNIQUE," +
                    "    user_id INT NOT NULL," +
                    "    total_amount DOUBLE NOT NULL DEFAULT 0," +
                    "    status VARCHAR(20) NOT NULL DEFAULT 'pending'," +
                    "    receiver_name VARCHAR(50)," +
                    "    receiver_phone VARCHAR(20)," +
                    "    address VARCHAR(500)," +
                    "    pay_method VARCHAR(20)," +
                    "    created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "    paid_at DATETIME," +
                    "    FOREIGN KEY (user_id) REFERENCES t_user(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS t_order_item (" +
                    "    id INT AUTO_INCREMENT PRIMARY KEY," +
                    "    order_id INT NOT NULL," +
                    "    product_id INT NOT NULL," +
                    "    product_name VARCHAR(100)," +
                    "    product_photo VARCHAR(255)," +
                    "    price DOUBLE NOT NULL DEFAULT 0," +
                    "    quantity INT NOT NULL DEFAULT 1," +
                    "    FOREIGN KEY (order_id) REFERENCES t_order(id)," +
                    "    FOREIGN KEY (product_id) REFERENCES product(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                result.put("created", true);
            }
        } catch (Exception e) {
            result.put("error", e.getMessage());
        }
        return result;
    }
}
