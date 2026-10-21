import java.util.*;
public class Forward extends Player{

  public Forward(int side){
    super(3, side);
    ovrlRating = defending + technique + (shooting * 2);
  }

    
}