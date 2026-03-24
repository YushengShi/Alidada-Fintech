//mine
package storage;

import model.Item;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ItemRepository {

    private static final List<Item> ALL_ITEMS = new ArrayList<>();

    static {
        ALL_ITEMS.add(new Item(
                "item-001",
                "Finish Line",
                "Men's Jordan Spizike Low Casual Shoes",
                "$165.00",
                "2.5% cash back",
                "/ui/icons&pictures/jordan.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-002",
                "Lands' End",
                "Long Sleeve Flagship Flannel Shirt",
                "$41.97",
                "6.5% cash back",
                "/ui/icons&pictures/flannel.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-003",
                "Macy's",
                "UGG® Classic UGGfluff Throw, 50\" x 70\"",
                "$39.99",
                "3% cash back",
                "/ui/icons&pictures/throw.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-004",
                "Samsung",
                "Galaxy Tab A9+, 64GB, Silver (Wi-Fi)",
                "$219.99",
                "4% cash back",
                "/ui/icons&pictures/galaxytab.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-005",
                "Sony",
                "Wireless Noise-Cancelling Headphones",
                "$129.99",
                "5% cash back",
                "/ui/icons&pictures/headphones.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-006",
                "Bed Bath & Beyond",
                "Sherpa Plush Reversible Blanket",
                "$34.95",
                "3% cash back",
                "/ui/icons&pictures/blanket.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-007",
                "H&M",
                "Men’s Premium Twill Overshirt",
                "$49.99",
                "2% cash back",
                "/ui/icons&pictures/overshirt.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-008",
                "Best Buy",
                "Portable Bluetooth Speaker",
                "$79.99",
                "3.5% cash back",
                "/ui/icons&pictures/speaker.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-009",
                "Nike",
                "Men's Running Sneakers",
                "$89.50",
                "3% cash back",
                "/ui/icons&pictures/sneakers.png"
        ));

        ALL_ITEMS.add(new Item(
                "item-010",
                "LG",
                "27'' UltraFine 4K Monitor",
                "$329.99",
                "3% cash back",
                "/ui/icons&pictures/lg.png"
        ));
    }

    /** Return all items */
    public static List<Item> getAllItems() {
        return ALL_ITEMS;
    }

    /** Shuffle and return N random items */
    public static List<Item> getRandomItems(int limit) {
        List<Item> copy = new ArrayList<>(ALL_ITEMS);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(limit, copy.size()));
    }
}
