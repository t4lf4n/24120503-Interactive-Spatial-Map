package vn.mall.atlas;

import org.junit.Test;
import java.util.Arrays;
import java.util.HashSet;
import static org.junit.Assert.*;

public class FloorTest {
    final VisitModel model = new VisitModel();
    final Mall.Layout layout = Mall.Layout.PORTRAIT;
    final Viewport view = new Viewport(layout);

    @Test public void floorHasFourZonesOf45UniqueShops() {
        HashSet<String> ids = new HashSet<>();
        int[] counts = new int[4], statuses = new int[3];
        for (Mall.Shop shop : model.mall.shops) {
            assertTrue(ids.add(shop.id));
            counts[shop.zone]++;
            statuses[shop.status]++;
            assertSame(shop, model.at(layout, layout.x(shop) + 1, layout.y(shop) + 1));
        }
        assertArrayEquals(new int[]{45,45,45,45}, counts);
        for (int count : statuses) assertTrue(count > 0);
    }
    @Test public void landscapeUsesOneRowWithTheSameLocalShopPositions() {
        Mall.Layout wide = Mall.Layout.LANDSCAPE;
        assertEquals(4, wide.columns);
        for (int zone = 1; zone < 4; zone++) {
            assertEquals(wide.zoneY(0), wide.zoneY(zone));
            assertTrue(wide.zoneX(zone) > wide.zoneX(zone - 1));
        }
        for (Mall.Shop shop : model.mall.shops) {
            assertEquals(layout.x(shop) - layout.zoneX(shop.zone), wide.x(shop) - wide.zoneX(shop.zone));
            assertEquals(layout.y(shop) - layout.zoneY(shop.zone), wide.y(shop) - wide.zoneY(shop.zone));
            int x = wide.x(shop), y = wide.y(shop);
            assertTrue(x + Mall.Shop.W < wide.width && y + Mall.Shop.H < wide.height);
            assertSame(shop, model.at(wide, x + Mall.Shop.W - 0.1f, y + 1));
            assertNull(model.at(wide, x + Mall.Shop.W + 0.1f, y + 1));
        }
    }
    private void checkEdge() {
        Mall.Shop shop = model.byId("A03");
        float edge = (layout.x(shop) + Mall.Shop.W) * view.scale + view.tx;
        float y = (layout.y(shop) + Mall.Shop.H / 2f) * view.scale + view.ty;
        assertSame(shop, model.at(layout, view.worldX(edge - 0.1f), view.worldY(y)));
        assertNull(model.at(layout, view.worldX(edge + 0.1f), view.worldY(y)));
    }
    @Test public void edgesInDefaultPannedZoomedAndCombinedViews() {
        view.resize(1080, 1300);
        checkEdge();
        view.pan(50, 75);
        checkEdge();
        view.center(layout.width / 2f, layout.height / 2f, 1);
        float x = view.worldX(300), y = view.worldY(400);
        view.pinch(300, 400, 320, 410, 2.5f);
        assertEquals(x, view.worldX(320), 0.001);
        assertEquals(y, view.worldY(410), 0.001);
        checkEdge();
        view.pan(-40, 25);
        checkEdge();
    }
    @Test public void cameraStaysVisibleAtBothZoomLimitsAndAllFourCorners() {
        view.resize(1080, 1500);
        for (float factor : new float[]{1000, 0.00001f}) {
            view.pinch(400, 500, 400, 500, factor);
            assertEquals(factor > 1 ? 6 : 1, view.scale / view.fit(), 0.001);
            for (int x : new int[]{-100000, 100000}) for (int y : new int[]{-100000, 100000}) {
                view.pan(x, y);
                assertTrue(view.tx < view.width && view.tx + layout.width * view.scale > 0);
                assertTrue(view.ty < view.height && view.ty + layout.height * view.scale > 0);
            }
        }
    }
    @Test public void filteringAndSelectionPreserveRouteOrder() {
        Mall.Shop a = model.byId("A03"), c = model.byId("C07");
        model.tap(a);
        model.addSelected();
        model.addSelected();
        model.tap(a);
        assertNull(model.selected);
        model.tap(c);
        model.addSelected();
        model.search(" a0 ");
        assertNull(model.selected);
        assertNull(model.at(layout, layout.x(c)+1, layout.y(c)+1));
        assertEquals(Arrays.asList("A03","C07"), new java.util.ArrayList<>(model.route));
        model.search("ZZZ");
        assertNull(model.at(layout, layout.x(a)+1, layout.y(a)+1));
        model.search("");
        assertSame(c, model.at(layout, layout.x(c)+1, layout.y(c)+1));
        model.route.remove(c.id);
        model.route.remove(a.id);
        assertTrue(model.route.isEmpty());
    }
}
