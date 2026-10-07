public class Field{//fields are instance variables of each team
    //the field class mostly stores info for getting targets
    //Goal-to-goal Field: 0 - 1 - 2 - 3 - 4 - 5 - 6
    //Left-to-Right Field: 0 - 1 - 2
    //int[][] standardField = new int[][]{{0, 1, 2}, {3, 4, 5}, {6, 7, 8}};
    int vertZone = 2;
    int lastVertZone;
    int horiZone = 1;
    int lastHoriZone;
    static String[] firstMessage = {" back", "", " up", " up"};//this message goes in the middle of the normal statement
    //static String[] secondMessage = {" on the left", " in the center", " on the right "};//this is the horizontal message. It actually goes after the thirdMessage but I don't want to change it
    //static String[] thirdMessage = {" ", " in the backfield ", " at midfield ", " in the final third "};//this message goes at the end of the normal statement(the first one is for passes to the keeper)
    public Field(Team t){
      
    }
    
  
  }