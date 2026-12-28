package com.example.currencyrates;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/** Reads currency rates from the floatrates XML using the DOM approach. */
public class Parser {
    public List<CurrencyRate> parse(InputStream input)
            throws ParserConfigurationException, SAXException, IOException {
        Document document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(input);
        NodeList items = document.getElementsByTagName("item");

        List<CurrencyRate> rates = new ArrayList<>();
        for (int i = 0; i < items.getLength(); i++) {
            Element item = (Element) items.item(i);
            String rateText = getText(item, "exchangeRate").replace(",", "");
            rates.add(new CurrencyRate(
                    getText(item, "targetCurrency"),
                    getText(item, "targetName"),
                    Double.parseDouble(rateText)));
        }
        return rates;
    }

    private String getText(Element item, String tagName) {
        return item.getElementsByTagName(tagName).item(0).getTextContent().trim();
    }
}
