/*
 * Decompiled with CFR 0.152.
 */
package dribblesoft.application.examScheduleView;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;

public class DateManipulator {
    public static String jourDeLaSemaine(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return switch (day) {
            case MONDAY -> "LUNDI";
            case TUESDAY -> "MARDI";
            case WEDNESDAY -> "MERCREDI";
            case THURSDAY -> "JEUDI";
            case FRIDAY -> "VENDREDI";
            case SATURDAY -> "SAMEDI";
            case SUNDAY -> "DIMENSE";
        };
    }

    public static String month(LocalDate date) {
        Month month = date.getMonth();
        return switch (month) {
            case JANUARY -> "JANVIER";
            case FEBRUARY -> "FEVRIER";
            case MARCH -> "MARS";
            case APRIL -> "AVRIL";
            case MAY -> "MAI";
            case JUNE -> "JUIN";
            case JULY -> "JUILLET";
            case AUGUST -> "AOUT";
            case SEPTEMBER -> "SEPTEMBRE";
            case OCTOBER -> "OCTOBRE";
            case NOVEMBER -> "NOVEMBRE";
            case DECEMBER -> "DECEMBRE";
        };
    }

    public static String formatJJMMAAAA(LocalDate date) {
        String retour = "Le ";
        retour = String.valueOf(retour) + date.getDayOfMonth() + "-";
        retour = String.valueOf(retour) + date.getMonthValue() + "-";
        retour = String.valueOf(retour) + date.getYear();
        return retour;
    }
}
