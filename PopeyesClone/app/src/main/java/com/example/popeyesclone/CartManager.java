package com.example.popeyesclone;

import com.example.popeyesclone.model.CartItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CartManager {

    private static CartManager instance;

    private final Set<CartCountListener> listeners = new HashSet<>();
    private final List<CartItem> localItems = new ArrayList<>();
    private int fallbackItemCount;
    private boolean isServerCartLoaded = false;

    private CartManager() {
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public int getItemCount() {
        int total = 0;
        for (CartItem item : localItems) {
            total += item.getQuantity();
        }
        return Math.max(total, fallbackItemCount);
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(localItems);
    }

    public long getSubtotal() {
        long total = 0;
        for (CartItem item : localItems) {
            total += item.getLineTotal();
        }
        return total;
    }

    public void setItemCount(int itemCount) {
        fallbackItemCount = Math.max(0, itemCount);
        notifyListeners();
    }

    public void addItem() {
        fallbackItemCount++;
        notifyListeners();
    }

    public void addItem(int quantity) {
        fallbackItemCount += Math.max(1, quantity);
        notifyListeners();
    }

    public void addCartItem(CartItem item) {
        if (item == null) {
            return;
        }
        String key = buildKey(item);
        for (CartItem currentItem : localItems) {
            if (buildKey(currentItem).equals(key)) {
                currentItem.setQuantity(currentItem.getQuantity() + item.getQuantity());
                fallbackItemCount = Math.max(0, fallbackItemCount);
                notifyListeners();
                return;
            }
        }
        localItems.add(item);
        fallbackItemCount = Math.max(0, fallbackItemCount);
        notifyListeners();
    }

    public void mergeWithServerCart(List<CartItem> serverItems) {
        Map<String, CartItem> mergedItems = new LinkedHashMap<>();
        if (serverItems != null) {
            for (CartItem item : serverItems) {
                if (item != null) {
                    mergedItems.put(buildKey(item), item);
                }
            }
        }
        for (CartItem item : localItems) {
            String key = buildKey(item);
            if (mergedItems.containsKey(key)) {
                CartItem mergedItem = mergedItems.get(key);
                mergedItem.setQuantity(mergedItem.getQuantity() + item.getQuantity());
            } else {
                mergedItems.put(key, item);
            }
        }

        localItems.clear();
        localItems.addAll(mergedItems.values());
        fallbackItemCount = 0;
        isServerCartLoaded = true;
        notifyListeners();
    }

    public void replaceWithServerCart(List<CartItem> serverItems) {
        localItems.clear();
        if (serverItems != null) {
            for (CartItem item : serverItems) {
                if (item != null) {
                    localItems.add(item);
                }
            }
        }
        fallbackItemCount = 0;
        isServerCartLoaded = true;
        notifyListeners();
    }

    public boolean isServerCartLoaded() {
        return isServerCartLoaded;
    }

    public void setServerCartLoaded(boolean loaded) {
        this.isServerCartLoaded = loaded;
    }

    public void updateQuantity(CartItem item, int quantity) {
        if (item == null) {
            return;
        }
        for (CartItem currentItem : localItems) {
            if (buildKey(currentItem).equals(buildKey(item))) {
                currentItem.setQuantity(quantity);
                notifyListeners();
                return;
            }
        }
    }

    public void removeItem(CartItem item) {
        if (item == null) {
            return;
        }
        localItems.removeIf(currentItem -> buildKey(currentItem).equals(buildKey(item)));
        notifyListeners();
    }

    public void removeItem() {
        if (fallbackItemCount > 0) {
            fallbackItemCount--;
            notifyListeners();
        }
    }

    public void clear() {
        fallbackItemCount = 0;
        localItems.clear();
        isServerCartLoaded = false;
        notifyListeners();
    }

    public void addListener(CartCountListener listener) {
        listeners.add(listener);
        listener.onCartCountChanged(getItemCount());
    }

    public void removeListener(CartCountListener listener) {
        listeners.remove(listener);
    }

    private String buildKey(CartItem item) {
        if (item.getCartId() != null && !item.getCartId().trim().isEmpty()) {
            return item.getCartId();
        }
        String id = item.getId() == null ? "" : item.getId();
        String options = item.getSelectedOptions() == null ? "" : item.getSelectedOptions();
        return id + "_" + options;
    }

    private void notifyListeners() {
        for (CartCountListener listener : listeners) {
            listener.onCartCountChanged(getItemCount());
        }
    }

    public interface CartCountListener {
        void onCartCountChanged(int itemCount);
    }
}
