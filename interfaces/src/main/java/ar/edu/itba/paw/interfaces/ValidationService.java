package ar.edu.itba.paw.interfaces;

public interface ValidationService {

    PriceRange parsePriceRange(String minPrice, String maxPrice);

    String normalizeSearchText(String text);

    class PriceRange {
        private final int minPrice;
        private final int maxPrice;
        
        public PriceRange(int minPrice, int maxPrice) {
            this.minPrice = minPrice;
            this.maxPrice = maxPrice;
        }
        
        public int getMinPrice() {
            return minPrice;
        }
        
        public int getMaxPrice() {
            return maxPrice;
        }
    }
}




