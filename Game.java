import java.util.ArrayList;
import java.util.Scanner;

public class Game {
    static Scanner input = new Scanner(System.in);
    public static int time;
    public static ArrayList<String> summary = new ArrayList<String>();
    public static Player lastPlayer = new Player(0,0);
    public static boolean outtaBounds = false;
    public static boolean wasFoul = false;
    public static boolean wasCorner = false;
    public static boolean isCorner = false;
    public static boolean isFreeKick = false;
    public static boolean additionalTime = false;
    public static boolean fullSim;
    public static Team homeTeam;
    public static Team awayTeam;

    public static void printSummary(){
        System.out.println();
        printScoreboard();
        // Print goals
        System.out.println("Match summary:");
        for (String s : summary) {
            System.out.println(s);
        }
        System.out.println();
    }

    public static void printScoreboard(){
        System.out.println(homeTeam.getAbbr() + " " + homeTeam.getScore() + ":" + awayTeam.getScore() + " " + awayTeam.getAbbr());
    }

    public static void printField(){
        String[][] fieldGraphic = new String[][]{{"O", "O", "O"}, {"O", "O", "O"}, {"O", "O", "O"}};//this 3*3 shows where the ball is on the field, so we don't need to explain it with messages
        if(homeTeam.hasBall() && homeTeam.getVertZone() != 0){
        fieldGraphic[homeTeam.getHoriZone()][homeTeam.getVertZone() - 1] = "X";
        }
        //the home team goes on the lefFt side, so everything is backwards for the away team
        else if(awayTeam.hasBall() && awayTeam.getVertZone() != 0){
        fieldGraphic[2 - awayTeam.getHoriZone()][2 - (awayTeam.getVertZone() - 1)] = "X";
        }
        //This handy arrow helps the user know which way the ball is going currently
        if(homeTeam.hasBall()){
        System.out.println("   ->");
        }
        else{
        System.out.println("   <-");
        }
        //now the loop to print the field
        for(int i = 0; i < 3; i++){
        //conveniently, each team's abbreviation is 3 characters, so it lines up vertically with the 3*3 array
        System.out.print(homeTeam.getAbbr().substring(i, i + 1) + " ");
        for(int j = 0; j < 3; j++){
            System.out.print(fieldGraphic[i][j] + " ");
        }
        System.out.println(awayTeam.getAbbr().substring(i, i + 1));
        }
        //reset the array
    }

    public static int playMinute(){
    if(fullSim){
        if(input.nextLine().equals("s")){
          //option to view score
          Game.printSummary();
        }
        System.out.println(Game.time + ":00");
      }
      if (awayTeam.hasBall()) {
        awayTeam.addPossession();//a team has possession every pass/shot they attempt
        awayTeam.executePlay(homeTeam);
      } else {
        homeTeam.addPossession();//a team has possession every pass/shot they attempt
        homeTeam.executePlay(awayTeam);
      }
      //print the field
      if(Game.fullSim){Game.printField();}
      Game.time = additionalTime();
      homeTeam.loseEnergy();
      awayTeam.loseEnergy();
      if(Game.time == 44 || Game.time == 104){
        halftime();
      }
      Game.time++;
      return Game.time;
  }

  public static void halftime(){
    input.nextLine();
    System.out.println("Halftime");
    homeTeam.setAllBallsFalse();
    awayTeam.setAllBallsFalse();
    homeTeam.setBall(true);
    Game.outtaBounds = false;
    homeTeam.setHoriZone(1);
    homeTeam.setVertZone(2);
    Game.printSummary();
    Game.summary.add("------- 2nd Half -------");
    homeTeam.regainEnergy();
    awayTeam.regainEnergy();
    System.out.print("Enter (s) to see stats, or press enter to continue the game: ");
    if(input.nextLine().equals("s")){
      System.out.println(homeTeam.teamStats());
      System.out.print(awayTeam.teamStats());
      input.nextLine();
    }
    System.out.println("Substitutions:");
    homeTeam.substitutions(true);
    awayTeam.substitutions(true);
    homeTeam.getKickoffTaker().setBall(true);
  }

  //this method adds additional time before halftime and end of game if a player could score
  public static int additionalTime(){
    if(Game.time != 44 && Game.time != 89 && Game.time != 104 && Game.time != 119){
      return Game.time;
    }
    Game.additionalTime = true;
    int resetTime = Game.time;//the time gets reset after the method is run, so we need to save it
    Team team;
    Team otherTeam;
    if(homeTeam.hasBall()){
      team = homeTeam;
      otherTeam = awayTeam;
    }
    else{
      team = awayTeam;
      otherTeam = homeTeam;
    }
    Game.time++;
    while(team.getVertZone() == 3 && team.hasBall()){
      if(Game.fullSim){
        input.nextLine();
        System.out.println(Game.time + ":00");}
      team.executePlay(otherTeam);//we use the reset time so the method doesn't think it's a kickoff
      if(Game.fullSim){
        Game.printField();
      }
      Game.time++;
    }
    Game.additionalTime = false;
    return resetTime;
  }

  //This is the method for penalty shootouts
  public static void pKShootout(){
    fullSim = true;
    //Both teams need to be sorted by shooting skill
    //I go through the array backwards because the best shooters are at the end
    //Before sorting, the keepers are moved to the end
    Player teemp = homeTeam.squad[0];//should be keeper
    homeTeam.squad[0] = homeTeam.squad[10];
    homeTeam.squad[10] = teemp;
    for(int i = 9; i >= 0; i--){
        int highest = homeTeam.squad[i].getShooting();
        int highLoc = i;
        for(int j = i - 1; j >= 0; j--){
            if(homeTeam.squad[j].getShooting() < highest){
                highest = homeTeam.squad[j].getShooting();
                highLoc = j;
            }
        }
        Player temp = homeTeam.squad[i];
        homeTeam.squad[i] = homeTeam.squad[highLoc];
        homeTeam.squad[highLoc] = temp;
    }
    teemp = awayTeam.squad[0];//should be keeper
    awayTeam.squad[0] = awayTeam.squad[10];
    awayTeam.squad[10] = teemp;
    for(int i = 9; i >= 0; i--){
        int highest = awayTeam.squad[i].getShooting();
        int highLoc = i;
        for(int j = i - 1; j >= 0; j--){
            if(awayTeam.squad[j].getShooting() < highest){
                highest = awayTeam.squad[j].getShooting();
                highLoc = j;
            }
        }
        Player temp = awayTeam.squad[i];
        awayTeam.squad[i] = awayTeam.squad[highLoc];
        awayTeam.squad[highLoc] = temp;
    }
    //Now for the actual shootout
    int round = 1;
    //int player = 0;
    int homeTeamGoals = 0;
    int awayTeamGoals = 0;
    ArrayList<String> homeTeamChart = new ArrayList<String>();
    ArrayList<String> awayTeamChart = new ArrayList<String>();
    for(int i = 0; i < 5; i++){
        homeTeamChart.add("-");
        awayTeamChart.add("-");
    }
    while(round <= 5 || homeTeamGoals == awayTeamGoals){//currently, the shootout won't end b4 5 rounds
        if(homeTeam.squad[round - 1].pK(awayTeam.squad[10], false, homeTeam, awayTeam)){
            homeTeamGoals++;
            if(round <= 5){
            homeTeamChart.set(round - 1, "X");}
            else{
                homeTeamChart.add("X");
            }
        }
        else{
            if(round <= 5){
            homeTeamChart.set(round - 1, "O");}
            else{
                homeTeamChart.add("O");
            }
        }
        System.out.println();
        if(awayTeam.squad[round - 1].pK(homeTeam.squad[10], false, homeTeam, awayTeam)){
            awayTeamGoals++;
            if(round <= 5){
            awayTeamChart.set(round - 1, "X");}
            else{
                awayTeamChart.add("X");
            }
        }
        else{
            if(round <= 5){
            awayTeamChart.set(round - 1, "O");}
            else{
                awayTeamChart.add("O");
            }
        }
        System.out.print("\n" + homeTeam.getAbbr() + ": ");
        for(String b : homeTeamChart){
            System.out.print(b + " ");
        }
        System.out.println();
        System.out.print(awayTeam.getAbbr() + ": ");
        for(String b : awayTeamChart){
            System.out.print(b + " ");
        }
        input.nextLine();
        System.out.println();
        round++;
    }
    if(homeTeamGoals > awayTeamGoals){
        System.out.println(homeTeam.getCity() + " wins the shootout!");
    }
    else{
        System.out.println(awayTeam.getCity() + " wins the shootout!");
    }
  }
}
