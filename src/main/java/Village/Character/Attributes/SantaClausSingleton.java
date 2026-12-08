package Village.Character.Attributes;

import Village.Building.Building;
import Village.Character.Character;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

public enum SantaClausSingleton {
    SANTA_CLAUS;
   public String inspect(Building b){
       return Building.toString();
   }
   public void maintainBuilding(Building b) throws MaintenanceException {
       b.maintain();
   }
   public void transferCharacter(Character c, Building src, Building dest) throws VillageException {
       src.remove(c);
       if(dest.canAdmit(c)) dest.admit(c);
   }
   public void feedOccupants(){}

}
