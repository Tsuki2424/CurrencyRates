package com.example.currencyrates;

import java.util.Locale;

/** One currency and its rate against the base currency. */
public class CurrencyRate {
    private final String code;
    private final String name;
    private final double rate;

    public CurrencyRate(String code, String name, double rate) {
        this.code = code;
        this.name = name;
        this.rate = rate;
    }

    public boolean matches(String query) {
        String lowerQuery = query.toLowerCase(Locale.ROOT);
        return code.toLowerCase(Locale.ROOT).contains(lowerQuery)
                || name.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s – %.3f", code, rate);
    }
}
