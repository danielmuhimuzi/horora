package dribblesoft.horaireCoursAlgorithm.utility;

import dribblesoft.DataRepresntation.Utility.Paire;

import java.util.*;

public class HCAPlageComparator implements Comparator<HCAPlage> {

    private static enum Order {
        NATURAL,
        REVERSE
    }

    private final HashMap<Integer, Paire<Integer, Order>> mapJournees;
    private static HCAPlageComparator instance;

    private HCAPlageComparator() {
        this.mapJournees = new HashMap<>();

        List<Integer> journees = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            journees.add(i);
        }

        Collections.shuffle(journees);

        Order[] orders = Order.values();
        Random random = new Random();

        int i = 1;
        for (int j : journees) {
            Order order = orders[random.nextInt(orders.length)];
            this.mapJournees.put(i, new Paire<>(j, order));
            i++;
        }
    }

    @Override
    public int compare(HCAPlage o1, HCAPlage o2) {
        int journee1 = o1.getJournee();
        int debut1 = o1.getDebut();

        int journee2 = o2.getJournee();
        int debut2 = o2.getDebut();

        Paire<Integer, Order> paire1 = this.mapJournees.get(journee1);
        Paire<Integer, Order> paire2 = this.mapJournees.get(journee2);

        int result = paire1.getFirst().compareTo(paire2.getFirst());
        if (result == 0) {
            switch (paire1.getLast()) {
                case NATURAL -> result = Integer.compare(debut1, debut2);
                case REVERSE -> result = Integer.compare(debut2, debut1);
            }
        }

        return result;
    }

    public static HCAPlageComparator getInstance() {
        if (instance == null) {
            instance = new HCAPlageComparator();
        }
        return instance;
    }
}