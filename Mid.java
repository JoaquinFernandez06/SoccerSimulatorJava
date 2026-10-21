import java.util.*;
public class Mid extends Player{

  public Mid(int side){
    super(2, side);
    ovrlRating = defending + (technique * 2) + shooting;
  }

    
}