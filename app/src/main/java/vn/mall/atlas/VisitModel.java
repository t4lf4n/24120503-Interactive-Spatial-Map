package vn.mall.atlas;

import androidx.lifecycle.ViewModel;
import java.util.LinkedHashSet;

public final class VisitModel extends ViewModel {
    final Mall mall = new Mall();
    final LinkedHashSet<String> route = new LinkedHashSet<>();
    final java.util.Set<String> favorites = new java.util.HashSet<>();
    boolean favoritesOnly;
    Mall.Shop selected;
    boolean expanded;
    String query = "";
    private String prefix = "";

    void search(String input) {
        query = input;
        prefix = input.trim().toUpperCase(java.util.Locale.ROOT);
        clearHiddenSelection();
    }
    void filterFavorites(boolean enabled) {
        favoritesOnly = enabled;
        clearHiddenSelection();
    }
    void toggleFavorite() {
        if (selected == null) return;
        String id = selected.id;
        if (!favorites.remove(id)) favorites.add(id);
        clearHiddenSelection();
    }
    private void clearHiddenSelection() {
        if (selected != null && !matches(selected.id)) selected = null;
    }
    boolean filtering() { return !prefix.isEmpty() || favoritesOnly; }
    boolean matches(String id) { return id.startsWith(prefix) && (!favoritesOnly || favorites.contains(id)); }

    void tap(Mall.Shop shop) { selected = selected == shop ? null : shop; }
    void addSelected() { if (selected != null) route.add(selected.id); }
    Mall.Shop byId(String id) {
        for (Mall.Shop shop : mall.shops) if (shop.id.equals(id)) return shop;
        return null;
    }
    Mall.Shop at(Mall.Layout layout, float x, float y) {
        for (Mall.Shop shop : mall.shops) if (matches(shop.id) && layout.contains(shop, x, y)) return shop;
        return null;
    }
}
