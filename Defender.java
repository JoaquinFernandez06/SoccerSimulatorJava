import java.util.*;
public class Defender extends Player{

  public Defender(int side){
    super(1, side);
    ovrlRating = (defending * 2) + technique + shooting;
  }

}