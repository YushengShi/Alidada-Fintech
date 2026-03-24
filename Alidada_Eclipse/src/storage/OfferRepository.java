//mine
package storage;

import java.util.List;
import java.util.ArrayList;
import model.Offer;

public class OfferRepository {
	private static final List<Offer> ALL_OFFERS = new ArrayList<>();
	
	static {
	    ALL_OFFERS.add(new Offer(
	            "offer-001",
	            "Apple AirPods Pro",
	            "Get $50 off Apple AirPods Pro today!",
	            "/ui/icons&pictures/airpods.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-002",
	            "PlayStation 5 Slim",
	            "$399 PS5 Slim Digital Edition — Limited Time Offer.",
	            "/ui/icons&pictures/playstation.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-003",
	            "Beats Solo 4",
	            "Save $30 on Beats Solo 4 Wireless Headphones.",
	            "/ui/icons&pictures/beats.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-004",
	            "iPad Air (2024)",
	            "iPad Air now starting at $499 — powerful and portable.",
	            "/ui/icons&pictures/ipad.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-005",
	            "Apple Watch Series 10",
	            "Track your health with 20% off Apple Watch S10.",
	            "/ui/icons&pictures/applewatch.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-006",
	            "MacBook Air M3",
	            "Save up to $150 on the new MacBook Air M3.",
	            "/ui/icons&pictures/macbook.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-007",
	            "Samsung Galaxy S24",
	            "Galaxy S24 unlocked — $120 instant discount.",
	            "/ui/icons&pictures/galaxy.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-008",
	            "Nintendo Switch OLED",
	            "Switch OLED bundle now $319 — limited stock.",
	            "/ui/icons&pictures/switch.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-009",
	            "Logitech MX Master 3S",
	            "Save 25% on the best productivity mouse.",
	            "/ui/icons&pictures/mxmaster.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-010",
	            "Sony WH-1000XM5",
	            "Top-rated noise cancelling headphones — $70 off.",
	            "/ui/icons&pictures/headphone.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-011",
	            "GoPro Hero 12",
	            "GoPro Hero 12 Black — get a $50 accessory credit.",
	            "/ui/icons&pictures/gopro.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-012",
	            "Kindle Paperwhite",
	            "Paperwhite Signature Edition now $139.",
	            "/ui/icons&pictures/kindle.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-013",
	            "Bose QuietComfort Ultra",
	            "Bose QC Ultra — premium sound, now $299.",
	            "/ui/icons&pictures/headphone.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-014",
	            "Fitbit Charge 6",
	            "Your fitness companion — save $40 today.",
	            "/ui/icons&pictures/fitbit.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-015",
	            "DJI Mini 4 Pro",
	            "DJI Mini 4 Pro drone — $100 launch discount.",
	            "/ui/icons&pictures/dji.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-016",
	            "Razer BlackWidow V4",
	            "Mechanical keyboard — save 20% now.",
	            "/ui/icons&pictures/razer.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-017",
	            "Alienware 27\" Gaming Monitor",
	            "240Hz QHD gaming monitor — $120 off.",
	            "/ui/icons&pictures/monitor.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-018",
	            "Anker PowerCore 24K",
	            "High-capacity USB-C fast charger — $20 discount.",
	            "/ui/icons&pictures/anker.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-019",
	            "Amazon Echo (Gen 5)",
	            "Smart home starts now — Echo is 35% off.",
	            "/ui/icons&pictures/echo.png",
	            "Learn More"
	    ));

	    ALL_OFFERS.add(new Offer(
	            "offer-020",
	            "NVIDIA RTX 4070 Super",
	            "RTX 4070 Super — $50 off limited promo.",
	            "/ui/icons&pictures/rtx.png",
	            "Learn More"
	    ));
	}

	
	public static List<Offer> getAllOffers() {
		return ALL_OFFERS;
	}
	
	public static List<Offer> getFeaturedOffers(int limit) {
		return ALL_OFFERS.subList(0, Math.min(limit, ALL_OFFERS.size()));
	}
}
