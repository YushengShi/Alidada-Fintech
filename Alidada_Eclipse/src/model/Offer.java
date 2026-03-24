package model;

public class Offer {
	private final String id;
	private final String title;
	private final String subtitle;
	private final String imagePath;
	private final String ctaText;
	
	public Offer(String id, String title, String subtitle,
			     String imagePath, String ctaText) {
		this.id = id;
		this.title = title;
		this.subtitle = subtitle;
		this.imagePath = imagePath;
		this.ctaText = ctaText;
	}

	public String getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getSubtitle() {
		return subtitle;
	}

	public String getImagePath() {
		return imagePath;
	}

	public String getCtaText() {
		return ctaText;
	}
}
