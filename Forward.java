import java.util.*;
public class Forward extends Player{

  public Forward(int side){
    super(3, side);
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
  }

  public void setOvrlRating(){
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
  }

    
}