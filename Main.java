/*To do's for this Update:
  - Add kickoff boolean to Game.java
  - Keep an eye out for red card errors
 */

//SoccerSimulator 1.9 - The Beautiful Game Update: many small updates to finish off simulating a full game*/
import java.util.*;

public class Main {
  static Scanner input = new Scanner(System.in);
  public static void main(String[] args) {
    // get all the teams together
    Team[] teams = new Team[] {new SantiagoGrizzlies(), new LVChippers(), new LAR5280s(), new LombardTB(), new MCRavens(), 
      new ASTCaballeros(), new QUIWolverines(), new NLFC(), new NADutchmen(), new KEAKings(), new NewYorkTitans(), new FresnoFizzles() };

    // Print out the teams
    for (int i = 1; i <= teams.length; i++) {
      System.out.println(i + ": " + teams[i - 1].getCity() + " " + teams[i - 1].getMascot());
    }
    System.out.print("\nWho is the home team? (enter their number): ");
    Team team1 = teams[1];//teams[input.nextInt() - 1];
    team1.setHomeTeam(true);
    Game.homeTeam = team1;
    System.out.print("Who is the away team? (enter their number): ");
    Team team2 = teams[9];//teams[input.nextInt() - 1];
    team2.setHomeTeam(false);
    Game.awayTeam = team2;
    System.out.println();
    System.out.println(team1);
    System.out.println(team2);
    input.nextLine();
    System.out.print("Do you want to do a (f)ull sim or (q)uick sim? ");
    Game.fullSim = true;//input.nextLine().equals("f");
    Game.time = 0;// Time in minutes
    team2.setBall(true);// road team starts with ball
    team2.getSquad()[6].setBall(true);// center mid starts with ball
    System.out.println("Press enter to start match");

    while (Game.time <= 89) {
      Game.time = Game.playMinute();
    }

    // Overtime
    String selection = "";
    if (team1.getScore() == team2.getScore()) {
      System.out.println("\nThat's the game");
      Game.printSummary();
      System.out.println("Your teams are currently tied. Do you want to play overtime? (y/n) Or go straight to a shootout? (s)");
      selection = input.nextLine().toLowerCase();
      if (selection.startsWith("y")) {
        team1.setAllBallsFalse();
        team2.setAllBallsFalse();
        team2.setBall(true);
        team2.getKickoffTaker().setBall(true);
        team2.setVertZone(2);
        team1.setVertZone(2);
        team2.setHoriZone(1);
        team1.setHoriZone(1);
        Game.summary.add("------- OT -------");
        Game.time = 90;
        System.out.println("Press enter to begin OT");
        while (Game.time <= 120) {
          Game.time = Game.playMinute();
        }
      }
    }
    //Penalty shootout
    if(!selection.startsWith("n") && team1.getScore() == team2.getScore()){
      if(!selection.startsWith("s")){
        System.out.println("End of OT");
        Game.printSummary();
        System.out.println("Your teams are still tied. Do you want to do a penalty shootout? (y/n)");
      }
      if(selection.startsWith("s") || input.nextLine().toLowerCase().substring(0, 1).equals("y")){
          Game.pKShootout();
      }
    }
    // After the game ends
    input.nextLine();
    System.out.println("\nThat's the game. Final score:");
    Game.printSummary();
    System.out.println("Press enter for stats:");
    input.nextLine();
    System.out.println(team1.teamStats());
    System.out.println(team2.teamStats());
  }
}