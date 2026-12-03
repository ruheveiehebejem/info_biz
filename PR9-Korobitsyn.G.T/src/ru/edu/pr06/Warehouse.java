package ru.edu.pr06;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Warehouse {
    private final Map<String, StockItem> items = new HashMap<>();
    private final List<StockMovement> movements = new ArrayList<>();

    public void addItem(StockItem item) {
        if (item == null) {
            throw new IllegalArgumentException("item is null");
        }
        if (items.containsKey(item.getCode())) {
            throw new IllegalArgumentException("code already exists");
        }
        items.put(item.getCode(), item);
    }

    public void receive(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found");
        }
        if (q <= 0) {
            throw new IllegalArgumentException("q must be > 0");
        }
        if (q > 500) {
            movements.add(new StockMovement(code, MovementType.RECEIVE, q, false));
            return;
        }
        item.increase(q);
        movements.add(new StockMovement(code, MovementType.RECEIVE, q, true));
    }

    public void issue(String code, int q) {
        StockItem item = items.get(code);
        if (item == null) {
            throw new IllegalArgumentException("code not found");
        }
        item.decrease(q);
        movements.add(new StockMovement(code, MovementType.ISSUE, q, true));
    }

    public List<StockItem> findByCategory(Category c) {
        if (c == null) {
            throw new IllegalArgumentException("category is null");
        }
        List<StockItem> result = new ArrayList<>();
        for (StockItem item : items.values()) {
            if (item.getCategory() == c) {
                result.add(item);
            }
        }
        return result;
    }

    public Map<Category, Integer> totalsByCategory() {
        Map<Category, Integer> totals = new HashMap<>();
        for (StockItem item : items.values()) {
            Category category = item.getCategory();
            int current = totals.containsKey(category) ? totals.get(category) : 0;
            totals.put(category, current + item.getQuantity());
        }
        return totals;
    }

    public int itemsCount() { return items.size(); }
    public int movementsCount() { return movements.size(); }

    public List<StockMovement> addUnconfirmedMovements(Warehouse wh) {
        if (wh == null) {
            throw new IllegalArgumentException("warehouse is null");
        }
        List<StockMovement> result = new ArrayList<>();
        for (StockMovement movement : wh.movements) {
            if (movement.quantity() > 500 && !movement.confirmed()) {
                result.add(movement);
            }
        }
        return result;
    }
}
