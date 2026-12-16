package kaku.mayerdua.models; 
import kaku.mayerdua.enums.Role; 
public class Organizer extends User { 
  public Organizer(String id,String n,String e,String p) {
    super(id,n,e,p,Role.EVENT_ORGANIZER);
  } 
}
