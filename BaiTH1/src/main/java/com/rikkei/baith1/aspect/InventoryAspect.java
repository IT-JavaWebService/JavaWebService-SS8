package com.rikkei.baith1.aspect;

import com.rikkei.baith1.entity.InventoryLog;
import com.rikkei.baith1.repository.InventoryLogRepository;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class InventoryAspect {
    private final InventoryLogRepository logRepository;

    public InventoryAspect(InventoryLogRepository logRepository) {
        this.logRepository = logRepository;
    }

    @Before(value="execution(* com.rikkei.baith1.service.ProductService.deleteProduct(..))&& args(id, username, role))",
            argNames = "id,username,role")
    public void checkSecurity(Long id, String username, String role) {
        if(!"ADMIN".equalsIgnoreCase(role)) {
            throw new SecurityException("Tai khoan: " + username + "' (Quyền: " + role + ") không có quyền xóa sản phẩm!");
        }
    }

    @AfterReturning(value="execution(* com.rikkei.baith1.service.ProductService.stockIn(..)) && args(sku, quantity, username, role)",
    argNames = "sku,quantity,username,role")
    public void logStockIn(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_IN", "Quantity changed: +" + quantity + " for SKU: " + sku);

    }

    @AfterReturning(value="execution(* com.rikkei.baith1.service.ProductService.stockOut(..))&& args(sku, quantity, username, role)",
            argNames = "sku,quantity,username,role")
    public void logStockOut(String sku, Integer quantity, String username, String role) {
        saveLog(username, "STOCK_OUT", "Quantity changed: +" + quantity + " for SKU: " + sku);

    }
    private void saveLog(String username, String action, String changeDetail) {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        InventoryLog log = new InventoryLog();
        log.setTimestamp(now);
        log.setUsername(username);
        log.setAction(action);
        log.setDetail("[" + now + "] - User: " + username + " performed " + action + " successfully. " + changeDetail);
        logRepository.save(log);
    }
    @Around("execution(* com.rikkei.baith1.service.ProductService.inspectInventory(..))")
    public Object trackPerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();

        Object result = joinPoint.proceed(); // Thực thi hàm gốc

        long executionTime = System.currentTimeMillis() - start;
        System.out.println(">>> [PERFORMANCE TRACKING] Hàm " + joinPoint.getSignature().getName() + " thực thi hết: " + executionTime + " ms");

        return result;
    }
}
