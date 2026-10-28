import java.util.*;
public class Mid extends Player{

  public Mid(int side){
    super(2, side);
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
  }

  public void setOvrlRating(){
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
  }

    
}