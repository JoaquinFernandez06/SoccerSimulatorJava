/*To do's for this Update:
  - Expand field to 3 x 5
    - Normal players can pass up to 2, goalies up to 3
    - Plays made in the front zone more likely to be shot
    - Ball can be shot by front or second to front
  - Add corner kicks (out of bounds in front zone and some keeper saves)
  - Add post and crossbar hits (normal rebound shot)
  - Defenders can impact shots
  - Expand role of stars
  - Player location tracking?
  - Run many tests to check randomness and tweak as necessary
 */

//SoccerSimulator 1.9 - The Beautiful Game Update: multiple small updates to finish off simulating a full game*/
import java.util.*;

public class Main {
  public static void main(String[] args) {
    Scanner input = new Scanner(System.in);
    // get all the teams together
    Team[] teams = new Team[] { /*new Arg2022(), new Fra2022(),*/ new SantiagoGrizzlies(), new LVChippers(), new LAR5280s(),
        new LombardTB(), new MCRavens(), new ASTCaballeros(), new QUIWolverines(), new NLFC(), new NADutchmen(),
        new KEAKings() };

    // Print out the teams
    for (int i = 1; i <= teams.length; i++) {
      System.out.println(i + ": " + teams[i - 1].getCity() + " " + teams[i - 1].getMascot());
    }
    System.out.print("\nWho is the home team? (enter their number): ");
    Team team1 = teams[input.nextInt() - 1];
    team1.setHomeTeam(true);
    System.out.print("Who is the away team? (enter their number): ");
    Team team2 = teams[input.nextInt() - 1];
    team2.setHomeTeam(false);
    System.out.println();
    System.out.println(team1);
    System.out.println(team2);
    input.nextLine();
    System.out.print("Do you want to do a (f)ull sim or (q)uick sim? ");
    boolean fullSim = /*true;*/input.nextLine().equals("f");
    int time = 0;// Time in minutes
    team2.setBall(true);// road team starts with ball
    team2.getSquad()[6].setBall(true);// center mid starts with ball
    System.out.println("Press enter to start match");
    while (time <= 90) {
      if(fullSim){//only print and press enter if full sim
        input.nextLine();
        System.out.println(time + ":00");
      }
      if (team2.hasBall()) {
        team2.addPossession();//a team has possession every pass/shot they attempt
        team2.pass(team1, time, fullSim);
        //print the field
        if(fullSim){
          printField(team1, team2);
        }
        time = additionalTime(time, team1, team2, fullSim);
      } else {
        team1.addPossession();//a team has possession every pass/shot they attempt
        team1.pass(team2, time, fullSim);
        //print the field
        if(fullSim){
          printField(team1, team2);
        }
        time = additionalTime(time, team1, team2, fullSim);
      }
      
      // Give it to home team for 2nd half kickoff
      if (time == 45) {
        input.nextLine();
        System.out.println("Halftime\n");
        team1.setFalse();
        team2.setFalse();
        team1.setBall(true);
        team1.setOuttaBounds(false);
        team2.setOuttaBounds(false);
        team1.setHoriZone(1);
        team1.setHoriZone(2);
        // Print the scoreboard
        System.out.println(team1.getAbbr() + " " + team1.getScore() + ":" + team2.getScore() + " " + team2.getAbbr());
        // Print goals
        System.out.println("Goals:");
        for (String s : Team.goals) {
          System.out.println(s);
        }
        team1.regainEnergy(45);
        team2.regainEnergy(45);
        System.out.print("\nEnter (s) to see stats, or press enter twice to continue the game: ");
        if(input.nextLine().equals("s")){
          System.out.println(team1.teamStats(time + 1));
          System.out.println(team2.teamStats(time + 1));
          input.nextLine();
        }
        team1.substitutions(51, fullSim);
        team2.substitutions(51, fullSim);
        if(!team1.getSquad()[6].getLName().endsWith("(R)")){
        team1.getSquad()[6].setBall(true);}
        else{
          team1.getSquad()[7].setBall(true);
        }
      }
      team1.loseEnergy(time, fullSim);
      team2.loseEnergy(time, fullSim);
      time++;
    }

    // Overtime
    if (team1.getScore() == team2.getScore()) {
      System.out.println("\nThat's the game");
      System.out.println("Your teams are currently tied. Do you want to play overtime? (y/n)");
      if (input.nextLine().toLowerCase().substring(0, 1).equals("y")) {
        time = 90;
        Team.overtime = true;
        team1.setFalse();
        team2.setFalse();
        team2.setBall(true);
        if(!team2.getSquad()[6].getLName().endsWith("(R)")){
          team2.getSquad()[6].setBall(true);}
          else{
            team2.getSquad()[7].setBall(true);
          }
        team2.setVertZone(1);
        team1.setVertZone(1);
        team2.setHoriZone(1);
        team1.setHoriZone(1);
        while (time <= 120) {
          if (time != 90 && fullSim) {
            input.nextLine();
          }
          if(fullSim){
          System.out.println(time + ":00");}
          if (team2.hasBall()) {
            team2.addPossession();
            team2.pass(team1, time, fullSim);
          } else {
            team1.addPossession();
            team1.pass(team2, time, fullSim);
          }
          //print the field
          if(fullSim){
          printField(team1, team2);}
          // Give it to home team for 2nd half kickoff
          if (time == 105) {
            input.nextLine();
            System.out.println("Halftime\n");
            team1.setFalse();
            team2.setFalse();
            team1.setBall(true);
            team1.setVertZone(2);
            team1.setHoriZone(1);
            // Print the scoreboard
            System.out.println(team1.getAbbr() + " " + team1.getScore() + ":" + team2.getScore() + " " + team2.getAbbr());
            // Print goals
            System.out.println("Goals:");
            for (String s : Team.goals) {
              System.out.println(s);
            }
            team1.getSquad()[3].setBall(true);
          }
          time++;
        }
      }
    }
    //Penalty shootout
    if(team1.getScore() == team2.getScore()){
        System.out.println("End of OT");
        System.out.println("Your teams are still tied. Do you want to do a penalty shootout? (y/n)");
        if(input.nextLine().toLowerCase().substring(0, 1).equals("y")){
            pKShootout(team1, team2, true);
        }
    }
    // After the game ends
    else{input.nextLine();}
    System.out.println("\nThat's the game. Final score:");
    System.out.println(team1.getAbbr() + " " + team1.getScore() + ":" + team2.getScore() + " " + team2.getAbbr() + "\n");
    System.out.println("Goals:");
    for (String s : Team.goals) {
      System.out.println(s);
    }
    System.out.println();
    System.out.println("Press enter for stats:");
    input.nextLine();
    System.out.println(team1.teamStats(time));
    System.out.println(team2.teamStats(time));
  }

  //this method adds additional time before halftime and end of game if a player could score
  public static int additionalTime(int time, Team team1, Team team2, boolean fullSim){
    Scanner input = new Scanner(System.in);
    int resetTime = time;//the time gets reset after the method is run, so we need to save it
    Team team;
    Team otherTeam;
    if(team1.hasBall()){
      team = team1;
      otherTeam = team2;
    }
    else{
      team = team2;
      otherTeam = team1;
    }
    if(time == 45 || time == 90 || time == 105 || time == 120){
      time++;
      while(team.getVertZone() == 3){
        if(fullSim){
          input.nextLine();
          System.out.println(time + ":00");}
        //}
        team.pass(otherTeam, resetTime, fullSim);//we use the reset time so the method doesn't think it's a kickoff
        if(fullSim){
          printField(team1, team2);
        }
        time++;
      }
    }
    return resetTime;

  }
  //This is the method to print the field
  public static void printField(Team team1, Team team2){
    String[][] fieldGraphic = new String[][]{{"O", "O", "O"}, {"O", "O", "O"}, {"O", "O", "O"}};//this 3*3 shows where the ball is on the field, so we don't need to explain it with messages
    if(team1.hasBall() && team1.getVertZone() != 0){
      fieldGraphic[team1.getHoriZone()][team1.getVertZone() - 1] = "X";
    }
    //the home team goes on the left side, so everything is backwards for the away team
    else if(team2.hasBall() && team2.getVertZone() != 0){
      fieldGraphic[2 - team2.getHoriZone()][2 - (team2.getVertZone() - 1)] = "X";
    }
    //now the loop to print the field
    //add an extra line
    //System.out.println();
    //This handy arrow helps the user know which way the ball is going currently
    if(team1.hasBall()){
      System.out.println("   ->");
    }
    else{
      System.out.println("   <-");
    }
    for(int i = 0; i < 3; i++){
      //conveniently, each team's abbreviation is 3 characters, so it lines up vertically with the 3*3 array
      System.out.print(team1.getAbbr().substring(i, i + 1) + " ");
      for(int j = 0; j < 3; j++){
        System.out.print(fieldGraphic[i][j] + " ");
      }
      System.out.println(team2.getAbbr().substring(i, i + 1));
    }
    //reset the array
  }
  //End printField method
  
  //This is the method for penalty shootouts
  public static void pKShootout(Team team1, Team team2, boolean fullSim){
      Scanner input = new Scanner(System.in);
      //Both teams need to be sorted by shooting skill
      //I go through the array backwards because the best shooters are at the end
      //Before sorting, the keepers are moved to the end
      Player teemp = team1.squad[0];//should be keeper
      team1.squad[0] = team1.squad[10];
      team1.squad[10] = teemp;
      for(int i = 9; i >= 0; i--){
          int highest = team1.squad[i].getShooting();
          int highLoc = i;
          for(int j = i - 1; j >= 0; j--){
              if(team1.squad[j].getShooting() < highest){
                  highest = team1.squad[j].getShooting();
                  highLoc = j;
              }
          }
          Player temp = team1.squad[i];
          team1.squad[i] = team1.squad[highLoc];
          team1.squad[highLoc] = temp;
      }
      /*for(int i = 0; i < 11; i++){
          System.out.println(team1.squad[i] + " - " + team1.squad[i].getShooting());
      }*/
      teemp = team2.squad[0];//should be keeper
      team2.squad[0] = team2.squad[10];
      team2.squad[10] = teemp;
      for(int i = 9; i >= 0; i--){
          int highest = team2.squad[i].getShooting();
          int highLoc = i;
          for(int j = i - 1; j >= 0; j--){
              if(team2.squad[j].getShooting() < highest){
                  highest = team2.squad[j].getShooting();
                  highLoc = j;
              }
          }
          Player temp = team2.squad[i];
          team2.squad[i] = team2.squad[highLoc];
          team2.squad[highLoc] = temp;
      }
      /*for(int i = 0; i < 11; i++){
          System.out.println(team2.squad[i] + " - " + team2.squad[i].getShooting());
      }*/
      //Now for the actual shootout
      int round = 1;
      //int player = 0;
      int team1Goals = 0;
      int team2Goals = 0;
      ArrayList<String> team1Chart = new ArrayList<String>();
      ArrayList<String> team2Chart = new ArrayList<String>();
      for(int i = 0; i < 5; i++){
          team1Chart.add("-");
          team2Chart.add("-");
      }
      while(round <= 5 || team1Goals == team2Goals){//currently, the shootout won't end b4 5 rounds
          if(team1.squad[round - 1].pK(team2.squad[10], fullSim, false, team1, team2, 0)){
              team1Goals++;
              if(round <= 5){
              team1Chart.set(round - 1, "X");}
              else{
                  team1Chart.add("X");
              }
          }
          else{
              if(round <= 5){
              team1Chart.set(round - 1, "O");}
              else{
                  team1Chart.add("O");
              }
          }
          System.out.println();
          if(team2.squad[round - 1].pK(team1.squad[10], fullSim, false, team1, team2, 0)){
              team2Goals++;
              if(round <= 5){
              team2Chart.set(round - 1, "X");}
              else{
                  team2Chart.add("X");
              }
          }
          else{
              if(round <= 5){
              team2Chart.set(round - 1, "O");}
              else{
                  team2Chart.add("O");
              }
          }
          System.out.print("\n" + team1.getAbbr() + ": ");
          for(String b : team1Chart){
              System.out.print(b + " ");
          }
          System.out.println();
          System.out.print(team2.getAbbr() + ": ");
          for(String b : team2Chart){
              System.out.print(b + " ");
          }
          input.nextLine();
          System.out.println();
          round++;
      }
      if(team1Goals > team2Goals){
          System.out.println(team1.getCity() + " wins the shootout!");
      }
      else{
          System.out.println(team2.getCity() + " wins the shootout!");
      }
  }
}