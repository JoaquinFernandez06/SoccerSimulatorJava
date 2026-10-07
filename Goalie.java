public class Goalie extends Player{

    //I didn't actually need this constructor, I forgot I use
    //the abbreviated constructor that the team class uses
    public Goalie(String fName, String lName, int number){
        super(fName, lName, number, 1);
        position = 0;
        zone = -1;
    }

    //Here's that abbreviated constructor
    public Goalie(){
        super(0, 1);
        /*position = 1;
        zone = -1;*/
    }

    //The goalie does not need to refine his targets
}