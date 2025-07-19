package dribblesoft.DatabaseAccess.Triggers;


import dribblesoft.DatabaseAccess.RootAccess.DatabaseObjects;

import java.util.HashMap;

public class TriggersKeeper {
	private final HashMap<String, Trigger> triggersTrack;
	
	private static TriggersKeeper singleInstance;
	
	private TriggersKeeper() {
		triggersTrack = new HashMap<String, Trigger>();
	}
	
	public Trigger getTrigger(String key) {
		
		Trigger trigger = triggersTrack.get(key);
		if(trigger == null) 
			trigger = createTrigger(key);		
		return trigger;
	}
	
	private Trigger createTrigger(String key) {
		// TODO Auto-generated method stub
		Trigger trigger = null;

        switch (key) {
            case DatabaseObjects.INFOS_GEN -> {
                trigger = BUpInfoGen.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.OPTION -> {
                trigger = BInOption.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.CLASSE -> {
                trigger = BInClasse.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.SALLE_EXAMEN -> {
                trigger = BSalleEX.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.ELEVE -> {
                trigger = BEleve.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.PROFS -> {
                trigger = BProf.getTrigger();
                triggersTrack.put(key, trigger);
            }
            case DatabaseObjects.COURS -> {
                trigger = BCours.getTrigger();
                triggersTrack.put(key, trigger);
            }
            default -> {
                trigger = NullTrigger.getTrigger();
                triggersTrack.put(key, trigger);
            }
        }
		
		
		return trigger;
	}

	public static TriggersKeeper getTriggerKeeper() {
		if(singleInstance == null)
			singleInstance = new TriggersKeeper();
		return singleInstance;
	}
}
