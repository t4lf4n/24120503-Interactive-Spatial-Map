package vn.mall.atlas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

final class Mall {
    enum Layout {
        PORTRAIT(2), LANDSCAPE(4);

        final int columns, width, height;
        Layout(int columns) {
            this.columns = columns;
            width = 334 * columns - 4;
            height = 430 * (4 / columns) - 4;
        }
        int zoneX(int zone) { return 15 + (zone % columns) * 334; }
        int zoneY(int zone) { return 14 + (zone / columns) * 430; }
        int x(Shop shop) { return zoneX(shop.zone) + shop.localX; }
        int y(Shop shop) { return zoneY(shop.zone) + shop.localY; }
        boolean contains(Shop shop, float wx, float wy) {
            int x = x(shop), y = y(shop);
            return wx >= x && wx < x + Shop.W && wy >= y && wy < y + Shop.H;
        }
    }
    static final String[] ZONES = {"Thời trang", "Ẩm thực", "Công nghệ", "Gia dụng"};
    static final String[] STATUS = {"Mở cửa", "Sắp mở", "Tạm đóng"};
    private static final String[][] NAMES = {
        {"Lụa", "Sợi", "Nếp", "Mộc Miên", "Chàm"},
        {"Bếp Nhà", "Lá Thơm", "Hạt Nâu", "Phố Bánh", "Gốm Café"},
        {"Pixel", "Quang Học", "Tần Số", "Âm Sắc", "Mạch"},
        {"Nhà Xinh", "Đan Mây", "Góc Bếp", "Đất Nung", "Đèn Mộc"}
    };
    static final class Shop {
        final String id, name;
        final int zone, status, localX, localY;
        static final int W = 50, H = 30;
        Shop(int zone, int row, int col) {
            int number = row * 5 + col + 1;
            this.zone = zone;
            id = String.format(Locale.ROOT, "%c%02d", 'A' + zone, number);
            name = NAMES[zone][col] + " " + (row + 1);
            status = number % 8 == 0 ? 2 : number % 5 == 0 ? 1 : 0;
            localX = 12 + 57 * col;
            localY = 55 + 37 * row;
        }
    }

    final List<Shop> shops;
    Mall() {
        List<Shop> all = new ArrayList<>(180);
        for (int zone = 0; zone < 4; zone++)
            for (int row = 0; row < 9; row++)
                for (int col = 0; col < 5; col++) all.add(new Shop(zone, row, col));
        shops = Collections.unmodifiableList(all);
    }
}
