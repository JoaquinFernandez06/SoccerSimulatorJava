import java.util.*;
public class Defender extends Player{

  public Defender(int side){
    super(1, side);
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
  }

  public void setOvrlRating(){
    ovrlRating = (defending * 2) + technique + shooting + (stamina / 3);
    //Stamina is not majorly important, mostly just a tiebreaker
  }

}