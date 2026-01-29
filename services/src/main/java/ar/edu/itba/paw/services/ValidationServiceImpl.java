package ar.edu.itba.paw.services;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.interfaces.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ValidationServiceImpl implements ValidationService {

    private final UserService userService;

    @Autowired
    public ValidationServiceImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public PriceRange parsePriceRange(String minPrice, String maxPrice) {
        int minPriceValue;
        int maxPriceValue;
        try {
            minPriceValue = minPrice != null ? Integer.parseInt(minPrice) : 0;
        } catch (NumberFormatException e) {
            minPriceValue = 0;
        }
        try {
            maxPriceValue = maxPrice != null ? Integer.parseInt(maxPrice) : 0;
        } catch (NumberFormatException e) {
            maxPriceValue = 0;
        }
        return new PriceRange(minPriceValue, maxPriceValue);
    }

    @Override
    public String normalizeSearchText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim();
    }
}




