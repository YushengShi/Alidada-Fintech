package model;

public class Item {
	private final String itemId;
	private String merchantName;
	private String title;
	private String priceText; // e.g. "$99.95"
	private String cashbackText; // e.g. "2.5% cash back"
	private String imagePath;
	
	public Item(String itemId, String merchantName, String title,
			    String priceText, String cashbackText, String imagePath) {
		this.itemId = itemId;
        this.merchantName = merchantName;
        this.title = title;
        this.priceText = priceText;
        this.cashbackText = cashbackText;
        this.imagePath = imagePath;
	}
	
	public String getItemId() { return itemId; }
    public String getMerchantName() { return merchantName; }
    public String getTitle() { return title; }
    public String getPriceText() { return priceText; }
    public String getCashbackText() { return cashbackText; }
    public String getImagePath() { return imagePath; }
	
}
