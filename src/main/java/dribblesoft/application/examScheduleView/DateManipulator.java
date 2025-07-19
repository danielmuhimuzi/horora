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
        switch (day) {
            case MONDAY: {
                return "LUNDI";
            }
            case TUESDAY: {
                return "MARDI";
            }
            case WEDNESDAY: {
                return "MERCREDI";
            }
            case THURSDAY: {
                return "JEUDI";
            }
            case FRIDAY: {
                return "VENDREDI";
            }
            case SATURDAY: {
                return "SAMEDI";
            }
            case SUNDAY: {
                return "DIMENSE";
            }
        }
        return null;
    }

    public static String month(LocalDate date) {
        Month month = date.getMonth();
        switch (month) {
            case JANUARY: {
                return "JANVIER";
            }
            case FEBRUARY: {
                return "FEVRIER";
            }
            case MARCH: {
                return "MARS";
            }
            case APRIL: {
                return "AVRIL";
            }
            case MAY: {
                return "MAI";
            }
            case JUNE: {
                return "JUIN";
            }
            case JULY: {
                return "JUILLET";
            }
            case AUGUST: {
                return "AOUT";
            }
            case SEPTEMBER: {
                return "SEPTEMBRE";
            }
            case OCTOBER: {
                return "OCTOBRE";
            }
            case NOVEMBER: {
                return "NOVEMBRE";
            }
            case DECEMBER: {
                return "DECEMBRE";
            }
        }
        return null;
    }

    public static String formatJJMMAAAA(LocalDate date) {
        String retour = "Le ";
        retour = String.valueOf(retour) + date.getDayOfMonth() + "-";
        retour = String.valueOf(retour) + date.getMonthValue() + "-";
        retour = String.valueOf(retour) + date.getYear();
        return retour;
    }
}
