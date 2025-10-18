import java.util.*;
public class Mid extends Player{

  public Mid(int side){
    super(2, side);
    ovrlRating = defending + (passing * 2) + shooting;
  }

    
}