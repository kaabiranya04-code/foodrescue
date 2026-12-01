package com.foodrescue.fooddonation.util;

import java.time.LocalDate;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

public final class XmlDates {

    private static final DatatypeFactory FACTORY;

    static {
        try {
            FACTORY = DatatypeFactory.newInstance();
        } catch (DatatypeConfigurationException e) {
            throw new IllegalStateException(e);
        }
    }

    private XmlDates() {
    }

    /** xs:date (ex. 2026-11-23). */
    public static XMLGregorianCalendar toXmlDate(LocalDate date) {
        return FACTORY.newXMLGregorianCalendar(date.toString());
    }
}
