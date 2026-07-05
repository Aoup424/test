package com.xdy.houduan.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.cache.CacheManager;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.Collection;

/**
 * 数据库初始化器 - 仅首次启动时建表并插入数据，之后保留所有数据
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);
    private final DataSource dataSource;
    private final CacheManager cacheManager;

    public DatabaseInitializer(DataSource dataSource, CacheManager cacheManager) {
        this.dataSource = dataSource;
        this.cacheManager = cacheManager;
    }

    @Override
    public void run(String... args) {
        try {
            // 检查 t_user 表是否已存在
            if (tableExists("t_user")) {
                log.info("数据库已初始化，跳过建表和数据插入");
                // 检查并创建新增的表（如 cart）
                ensureCartTable();
                ensureOrderTables();
                ensureFreqAddressTable();
                return;
            }

            ResourceDatabasePopulator populator = new ResourceDatabasePopulator();
            populator.setSqlScriptEncoding("UTF-8");
            populator.setSeparator(";");
            populator.setContinueOnError(false);

            populator.addScript(new ClassPathResource("schema.sql"));
            populator.addScript(new ClassPathResource("data.sql"));

            populator.execute(dataSource);
            log.info("数据库首次初始化完成，字符集: UTF-8");

            // 清除所有缓存
            Collection<String> cacheNames = cacheManager.getCacheNames();
            for (String name : cacheNames) {
                var cache = cacheManager.getCache(name);
                if (cache != null) {
                    cache.clear();
                }
            }
            log.info("缓存已清除");
        } catch (Exception e) {
            log.error("数据库初始化失败", e);
        }
    }

    /** 确保 cart 表存在 */
    private void ensureCartTable() {
        if (tableExists("cart")) {
            return;
        }
        try (Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS cart (" +
                "    id         INT AUTO_INCREMENT PRIMARY KEY," +
                "    user_id    INT NOT NULL," +
                "    product_id INT NOT NULL," +
                "    quantity   INT NOT NULL DEFAULT 1," +
                "    created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "    FOREIGN KEY (user_id) REFERENCES t_user(id)," +
                "    FOREIGN KEY (product_id) REFERENCES product(id)," +
                "    UNIQUE KEY uk_user_product (user_id, product_id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );
            log.info("cart 表已自动创建");
        } catch (Exception e) {
            log.warn("创建 cart 表失败: " + e.getMessage());
        }
    }

    /** 确保订单表存在 */
    private void ensureOrderTables() {
        try (Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            if (!tableExists("t_order")) {
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS t_order (" +
                    "    id            INT AUTO_INCREMENT PRIMARY KEY," +
                    "    order_no      VARCHAR(50) NOT NULL UNIQUE," +
                    "    user_id       INT NOT NULL," +
                    "    total_amount  DOUBLE NOT NULL DEFAULT 0," +
                    "    status        VARCHAR(20) NOT NULL DEFAULT 'pending'," +
                    "    receiver_name VARCHAR(50)," +
                    "    receiver_phone VARCHAR(20)," +
                    "    address       VARCHAR(500)," +
                    "    pay_method    VARCHAR(20)," +
                    "    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP," +
                    "    paid_at       DATETIME," +
                    "    FOREIGN KEY (user_id) REFERENCES t_user(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                log.info("t_order 表已自动创建");
            }
            if (!tableExists("t_order_item")) {
                stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS t_order_item (" +
                    "    id          INT AUTO_INCREMENT PRIMARY KEY," +
                    "    order_id    INT NOT NULL," +
                    "    product_id  INT NOT NULL," +
                    "    product_name VARCHAR(100)," +
                    "    product_photo VARCHAR(255)," +
                    "    price       DOUBLE NOT NULL DEFAULT 0," +
                    "    quantity    INT NOT NULL DEFAULT 1," +
                    "    FOREIGN KEY (order_id) REFERENCES t_order(id)," +
                    "    FOREIGN KEY (product_id) REFERENCES product(id)" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                log.info("t_order_item 表已自动创建");
            }
        } catch (Exception e) {
            log.warn("创建订单表失败: " + e.getMessage());
        }
    }

    /** 确保常用地址表存在 */
    private void ensureFreqAddressTable() {
        if (tableExists("t_freq_address")) {
            return;
        }
        try (Connection conn = dataSource.getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS t_freq_address (" +
                "    id            INT AUTO_INCREMENT PRIMARY KEY," +
                "    user_id       INT NOT NULL," +
                "    receiver_name VARCHAR(50) NOT NULL," +
                "    receiver_phone VARCHAR(20) NOT NULL," +
                "    address       VARCHAR(500) NOT NULL," +
                "    is_default    INT DEFAULT 0," +
                "    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP," +
                "    FOREIGN KEY (user_id) REFERENCES t_user(id)" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
            );
            log.info("t_freq_address 表已自动创建");
        } catch (Exception e) {
            log.warn("创建常用地址表失败: " + e.getMessage());
        }
    }

    private boolean tableExists(String tableName) {
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getTables(null, null, tableName, new String[]{"TABLE"});
            return rs.next();
        } catch (Exception e) {
            return false;
        }
    }
}
