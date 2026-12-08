package Village.Character.Attributes;

import Village.Building.Building;
import Village.Character.Character;
import Village.exceptions.MaintenanceException;
import Village.exceptions.VillageException;

public enum SantaClausSingleton {
    SANTA_CLAUS;
   public String inspect(Building b){
       return b.toString();
   }
   public void maintainBuilding(Building b) throws MaintenanceException {
       b.maintain();
   }
   public void transferCharacter(Character c, Building src, Building dest) throws VillageException {
       if(c != null && dest.canAdmit(c)){
           src.remove(c);
           dest.admit(c);}
   }
   public void feedOccupants(){}

}
