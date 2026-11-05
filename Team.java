import java.util.*;
public class Team {
  String city;
  String mascot;
  String abbr;//the team's abbreviation for the scoreboard
  Player gk = new Goalie();//keeper
  Player cb1 = new Defender(1);//centerback (better defender)
  Player cb2 = new Defender(1);//centerback (better defender)
  Player lb = new Defender(0);//left back
  Player rb = new Defender(2);//right back
  Player cm = new Mid(1);//center mid
  Player lm = new Mid(0);//left mid
  Player rm = new Mid(2);//right mid
  //a 4th mid can exist in a 4-4-2 formation
  Player lf = new Forward(0);//left striker
  //a 3rd forward can exist in a 4-3-3 formation
  Player rf = new Forward(2);//right striker

  //subs are also part of the team
  Player d1 = new Defender(1);
  Player d2 = new Defender(1);
  Player d3 = new Defender(1);
  Player m1 = new Mid(1);
  Player m2 = new Mid(1);
  Player f1 = new Forward(1);
  Player f2 = new Forward(1);
  Player[] squad = new Player[11];
  Player[] substitutes = new Player[7];
  //This array is helpful for the toString
  String[] positions = new String[]{"G: #", "D: #", "M: #", "F: #"};
  //This boolean says if the team has the ball
  boolean ball;
  //This is how many points the team has in the current game
  int score = 0;
  //This player is needed for players to decide to shoot a goal
  public static Player goal = new Player("Goal", "Goal", 0, 0);
  //This arraylist keeps track of events of the game
  public static ArrayList<String> summary = new ArrayList<String>();
  //This player is the player who passed the ball to the active player
  static Player lastPlayer = new Player(0,0);
  //This variable says if this is the home team
  boolean homeTeam;
  //Each team has its own "field", which is created in the lineup subclass
  Field field = new Field(this);
  //This boolean specifies if it's overtime
  static boolean overtime = false;
  boolean outtaBounds = false;
  static boolean wasFoul = false;
  static boolean wasCorner = false;
  static boolean isCorner = false;
  //This int identifies what formation the team uses:
  //0 = 4-4-2, 1 = 4-3-3
  int formID;

  //these variables keep track of the team's stats during a game
  int shots = 0;
  int sOTs = 0;
  int gols = 0;
  int assists = 0;
  int passAttempt = 0;
  int passComplete = 0;
  int dribbleAttempt = 0;
  int dribbleComplete = 0;
  int blocks = 0;
  int fouls = 0;
  int tackles = 0;
  int possession = 0;//this int is how many plays they have the ball, and is used to calculate possession at the end of the game
  int subs = 0;//this is how many subs the team has made

  public Team(){

  }

  //the most important method for the game
  public void pass(Team other, int time, boolean fullSim){
    wasFoul = false;
    Player activePlayer = new Player(0, 0);//those numbers are irrelevant because this player will be replaced
    //For testing purposes
    //This for loop gets the player with the ball
    for(int i = 0; i < 11; i++){
        if(squad[i].hasBall()){
            activePlayer = squad[i];
            break;
        }
    }
    activePlayer.loseEnergy(time, fullSim, true, false, 0);
    Player receiver = getTarget(time, activePlayer, lastPlayer, other);
    Player defender = other.getDefender();
    //The receiver and defender can't both be red carded. Tie goes to the defense
    while(defender != null && receiver != null && defender.hasRedCard() && receiver.hasRedCard()){
      defender = other.getDefender();
    }
    //If the "receiver" is "goal", we use the shoot method
    if(receiver.equals(goal)){
      ifGoal(activePlayer.shoot(other, lastPlayer, defender, field, this, fullSim, time), fullSim, other, time, activePlayer, false);
      return;
    }
    //End shooting if statement
    //If the "receiver" is the same as the passer, he dribbles
    if(receiver.equals(activePlayer)){
      dribbleAttempt++;
      //Dribbling succeeds easier but you have to avoid two defenders
      Player defender2 = other.getDefender();
      while(defender.equals(defender2)){
        defender2 = other.getDefender();
      }
      if(!activePlayer.dribble(defender, defender2, fullSim, field, this, other, time)){
        ball = false;
        other.setBall(true);
        other.addBlock();
        other.setVertZone(4 - field.vertZone);
        other.setHoriZone(2 - field.horiZone);
        return;
      }
      else{
        dribbleComplete++;
        return;
      }
    }
    //End dribbling if statement
    passAttempt++;
    if(!activePlayer.pass(receiver, time, lastPlayer, field, defender, fullSim, outtaBounds, this, other)){
      ball = false;
      other.setBall(true);
      if(outtaBounds){
        substitutions(time, fullSim);
        other.substitutions(time, fullSim);
      }
      else{
        other.addBlock();
      }
      other.setVertZone(4 - field.vertZone);
      other.setHoriZone(2 - field.horiZone);
      other.setOuttaBounds(outtaBounds);
      outtaBounds = false;
    }
    else{
      if(!outtaBounds && !isCorner){
        passComplete++;
      }
    }
    //update the lastPlayer
    if(!wasFoul && !outtaBounds && !isCorner){
      lastPlayer = activePlayer;}
  }
  //End pass method


  //This method uses the Field class to decide who will get the ball
  public Player getTarget(int time, Player active, Player lastPlayer, Team other){
    field.lastVertZone = field.vertZone;//we need to save the last zone for the message
    field.lastHoriZone = field.horiZone;
    //this array is to pick the vertical zone(moving the ball forward has priority)
    //it's an arraylist so that things can be added later
    ArrayList<Integer> vertZoneArray = new ArrayList<Integer>();
    for(int i = 0; i < 4; i++){vertZoneArray.add(field.vertZone);}
    vertZoneArray.add(field.vertZone - 1);
    for(int i = 0; i < 7; i++){vertZoneArray.add(field.vertZone + 1);}
    //better shooters are more likely to shoot
    if(field.vertZone == 3 && active.getShooting() > 8){
      vertZoneArray.add(field.vertZone + 1);
    }
    //you're also more likely to shoot in the middle
    if(field.vertZone == 3 && field.horiZone == 1){
      vertZoneArray.add(field.vertZone + 1);
    }
    //If it's a corner you keep it in the same zone
    if(isCorner){
      vertZoneArray.clear();
      vertZoneArray.add(3);
    }
    //If it was a corner you'll probably shoot
    if(wasCorner){
      for(int i = 0; i < 9; i++){
        vertZoneArray.add(field.vertZone + 1);
      }
      wasCorner = false;
    }
    field.vertZone = vertZoneArray.get((int)(Math.random() * vertZoneArray.size()));
    //this array is to pick the horizontal zone
    //horizontal gets kind of complicated because there's lots of special cases
    int[] horiZoneArray = {};
    //first, if there's a goal or pass to the keeper, the ball goes to the middle automatically
    if(field.vertZone == 0 || field.vertZone == 4){
      horiZoneArray = new int[]{1};
    }
    //if it's a corner you'll probably center it
    else if(isCorner){
      isCorner = false;
      wasCorner = true;
      if(field.lastHoriZone == 0){
        horiZoneArray = new int[]{0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 1, 2};
      }
      else{
        horiZoneArray = new int[]{2, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 0};
      }
    }
    //if the ball is in the middle, it can safely go anywhere (but more likely to be passed out for tiki taka)
    else if(field.lastHoriZone == 1){
      horiZoneArray = new int[]{0, 0, 1, 2, 2};
    }
    //passes will be different depending on the forward motion of the ball
    //if the ball is passed back, you won't send it across the field
    else if(field.lastVertZone > field.vertZone){
      if(field.lastHoriZone == 0){
        horiZoneArray = new int[]{0, 0, 1, 1, 1};
      }
      else{
        horiZoneArray = new int[]{2, 2, 1, 1, 1};
      }
    }
    //if the ball doesn't go forward or backwards, you won't pass it to a player in the same zone (probably)
    else if(field.lastVertZone == field.vertZone){
      if(field.lastHoriZone == 0){
        horiZoneArray = new int[]{2, 2, 2, 0, 1, 1, 1, 1, 1};
      }
      else{
        horiZoneArray = new int[]{0, 0, 0, 2, 1, 1, 1, 1, 1};
      }
    }
    //Finally, if the ball goes forward, you could send it across but probably not
    else{
      if(field.lastHoriZone == 0){
        horiZoneArray = new int[]{0, 0, 0, 0, 1, 1, 1, 2};
      }
      else{
        horiZoneArray = new int[]{2, 2, 2, 2, 1, 1, 1, 0};
      }
    }
    field.horiZone = horiZoneArray[(int)(Math.random() * horiZoneArray.length)];
    //End finding horiZone
    //kickoffs are always given to midfield
    if(time == 0 || time == 45 || (lastPlayer != null && lastPlayer.equals(goal)) || (time == 90 && overtime) || time == 105) {
      field.vertZone = 2;
      field.horiZone = 1;
    }
    //Throw ins can't change zones
    if(outtaBounds){
      field.vertZone = field.lastVertZone;
      field.horiZone = field.lastHoriZone;
    }
    //if the keeper has the ball, he can pass to the back or midfield
    if(field.lastVertZone == 0){
      field.vertZone = (int)(Math.random() * 2) + 1;
    }
    //make sure the other team's zones are up to date
    other.setVertZone(4 - field.vertZone);
    other.setHoriZone(2 - field.horiZone);
    //if the zone is one of the goals, the ball is shot or given to the keeper
    if(field.vertZone == 4){
      return goal;
    }
    if(field.vertZone == 0){
      return squad[0];
    }
    //Otherwise, we run the getPlayerTarget method
    return getPlayerTarget(active, (time == 45 || time == 90 || time == 105) || (lastPlayer != null && lastPlayer.equals(goal)));
  }
  //End getTarget method


  public Player getPlayerTarget(Player active, boolean kickoff){
    //this method makes an ArrayList of possible targets and picks one to return
    //For testing purposes
    /*System.out.println("Horizone = " +field.horiZone);
    System.out.println("Vertzone = " +field.vertZone);*/
    ArrayList<Player> targets = new ArrayList<Player>();
    for(Player p : squad){
      if(p.getSide() == field.horiZone || p.getSide() == field.horiZone - 1 || p.getSide() == field.horiZone + 1){
        //the first check is if the player is on, or close to, the same side as the ball, then if they're in the right vertzone
        if(p.getPosition() != 0 && (p.getPosition() == field.vertZone || p.getPosition() == field.vertZone - 1 || p.getPosition() == field.vertZone + 1)){
          targets.add(p);
        }
      }
    }
    //Then we refine the targets based on skill and location
    targets = refineTargets(targets, false);
    Player rtrn = targets.get((int)(Math.random() * targets.size()));
    //Players can pass to themselves to dribble but only to move forward and not two zones sideways (and not on a kickoff)
    while((active != null && rtrn.equals(active) && (field.vertZone <= field.lastVertZone || Math.abs(field.horiZone - field.lastHoriZone) == 2 || outtaBounds || active.getPosition() == 0 || wasFoul || kickoff))){
      rtrn = targets.get((int)(Math.random() * targets.size()));
    }
    //Red card players can't receive kickoffs
    while(kickoff && rtrn.getLName().endsWith("(R)")){
      rtrn = targets.get((int)(Math.random() * targets.size()));
    }
    //For testing only
    /*System.out.println("target horizone = " + rtrn.getSide());
    System.out.println("target vertzone = " + rtrn.getPosition());*/
    return rtrn;
  }
  //End getPlayerTarget method


  public Player getDefender(){
    //this method gets the defender based on the field location
    //Because it's set up for the other team, all zones must be reversed
    if(field.vertZone == 4){//if it's a pass to the keeper or a shot
      return null;
    }
    ArrayList<Player> targets = new ArrayList<Player>();
    for(Player p : squad){
      if(p.getSide() == field.horiZone || p.getSide() == field.horiZone - 1 || p.getSide() == field.horiZone + 1){
        //the first check is if the player is on, or close to, the same side as the ball
        if(p.getPosition() != 0 && (p.getPosition() == field.vertZone || p.getPosition() == field.vertZone - 1 || p.getPosition() == field.vertZone + 1)){
          targets.add(p);
        }
      }
    }
    //Then we refine the targets based on skill and location
    targets = refineTargets(targets, true);
    Player rtrn = targets.get((int)(Math.random() * targets.size()));
    return rtrn;
  }
  //End getDefender method


  //this method adds good players a few extra times to the targets list
  //Actually, what if players were added more based on zone(e.g. when passing to zone 3, you would want to pass to a good shooter)
  public ArrayList<Player> refineTargets(ArrayList<Player> targets, boolean defense){
    //First, players should get passed to/defend more in their respective zones
    for(Player p : squad){
      if(p.getSide() == field.horiZone && Math.abs(p.getPosition() - field.vertZone) < 2){
        targets.add(p);
      }
      if(p.getPosition() == field.vertZone && Math.abs(p.getSide() - field.horiZone) < 2){
        targets.add(p);
      }
      if(p.getSide() == field.horiZone && p.getPosition() == field.vertZone){
        targets.add(p);
        targets.add(p);
      }
    }
    if(!defense && field.vertZone == 2){//in midfield, you want better passers getting the ball
      for(Player p : squad){
        if(p.getTechnique() > 8 && Math.abs(p.getSide() - field.horiZone) < 2){
          for(int j = 0; j < p.getTechnique() - 7; j++){
          targets.add(p);
          }}}}
    else if(!defense && field.vertZone == 3){
      //in the forward zone, you want better shooters getting the ball
      for(Player p : squad){
        if(p.getShooting() > 7 && Math.abs(p.getSide() - field.horiZone) < 2){
          for(int j = 0; j < p.getShooting() - 7; j++){
          targets.add(p);
          }}
      }}
    //We also use this method to pick defenders, and you want better defenders playing defense more (but not forwards)
    else if(defense && field.vertZone == 1){
      for(Player p : squad){
        if(p.getDefending() > 8 && Math.abs(p.getSide() - field.horiZone) < 2 && Math.abs(p.getPosition() - field.vertZone) < 2){
          for(int j = 0; j < p.getDefending() - 7; j++){
            targets.add(p);}}}}
    //We also want star players getting added more
    //We'll say a star player is a player whose ovrlRating >= 30
    //if the rating is >= 35, they're a superstar
    for(Player p : squad){
      if(p.getOvrlRating() >= 30 && Math.abs(p.getSide() - field.horiZone) < 2){
        targets.add(p);
        if(p.getOvrlRating() >= 35 && Math.abs(p.getSide() - field.horiZone) < 2){
          targets.add(p);
          targets.add(p);}}}

    //Make sure the keeper doesn't get added
    for(int i = 0; i < targets.size(); i++){
      if(targets.get(i).getPosition() == 0){
        targets.remove(i);
        i--;
      }
    }
    return targets;
  }//end refineTargets method

  //The substitution method
  //Returns the sub for the active player (if he exists)
  public Player substitutions(int time, boolean fullSim){
    Player rtrn = null;
    //If this is the team's first time making subs they need to sort the subs
    if(subs == 0){
      for(int i = 0; i < substitutes.length - 1; i++){
        Player best = substitutes[i];
        int bestIndex = i;
        for(int j = i + 1; j < substitutes.length; j++){
          if(best.getOvrlRating() < substitutes[j].getOvrlRating()){
            best = substitutes[j];
            bestIndex = j;
          }
        }
        Player temp = substitutes[i];
        substitutes[i] = best;
        substitutes[bestIndex] = temp;
      }
    }
    //you can't do substitutions in the first half, you wouldn't do substitutions at the very end, and you only get 5 subs (or 6 in OT)
    if(time < 50 || (time < 90 && subs == 5) || (time > 86 && time <= 90) || (time > 90 && subs == 6)){
      return null;
    }
    //We need to sort the active squad (minus the keeper) from worst to best, so that the worst players get subbed out first
    Player[] tempSquad = new Player[10];
    for(int i = 1; i < 11; i++){
      tempSquad[i - 1] = squad[i];
    }//we need a temporary array that doesn't change the original squad
    for(int i = 0; i < tempSquad.length; i++){
      for(int j = 0; j < tempSquad.length; j++){
        if(tempSquad[i].getOvrlRating() < tempSquad[j].getOvrlRating()){
          Player temp = tempSquad[i];
          tempSquad[i] = tempSquad[j];
          tempSquad[j] = temp;
        }
      }
    }
    //Now we go through the lists and see who's ready to get subbed out
    for(int i = 0; i < tempSquad.length; i++){
      //for testing
      //System.out.println("Checking substitutions for " + tempSquad[i]);
      for(int j = 0; j < substitutes.length; j++){
        if(!tempSquad[i].getLName().endsWith("(R)") && (tempSquad[i].getOvrlRating() + 1 < substitutes[j].getOvrlRating() || tempSquad[i].getEnergy() <= 40) && tempSquad[i].getPosition() == substitutes[j].getPosition() && substitutes[j].getValidSub() && ((subs < 5 && time < 90) || (subs < 6 && time > 90))){
          //Get the index of the player being subbed out
          int index = 0;
          for(int k = 1; k < squad.length; k++){
            if(squad[k].equals(tempSquad[i])){
              index = k;
            }
          }
          Player temp = tempSquad[i];
          substitutes[j].setSide(temp);//this puts the sub on the correct side of the field
          if(temp.hasBall()){
            substitutes[j].setBall(true);
            temp.setBall(false);
            rtrn = substitutes[j];
          }
          squad[index] = substitutes[j];
          substitutes[j] = temp;
          subs++;
          if(fullSim){
            int numSubsLeft = (time < 90 ? 5 : 6) - subs;
            System.out.println(abbr + " Substitution: #" + temp.getNumber() + " " + temp + " < - > #" + squad[index].getNumber() + " " + squad[index] + " (" + numSubsLeft + ")");
          }
          break;
        }
      }
      if((time < 90 && subs == 5) || (time > 90 && subs == 6)){
        break;
      }
    }
    return rtrn;
  }
  //End substitutions method

  public void ifGoal(boolean wasGoal, boolean fullSim, Team other, int time, Player activePlayer, boolean wasPK){//if a goal is scored, this is what happens afterwards
  //it's its own method because I need it for free kicks and pks
    if(wasGoal){
      //update score
      score++;
      //add a goal to team stats
      addGol();
      //print scoreboard
      if(fullSim){
        System.out.println(abbr + " " + score + ":" + other.getScore() + " " + other.getAbbr());
      }
      //Add the goal to the goals ArrayList
      if(!wasPK){summary.add("(G) " + activePlayer + " (" + abbr + ") " + time + "'");}
      else{summary.add("(G) " + activePlayer + " (" + abbr + ") " + time + "' (P)");}
      lastPlayer = goal;//The "last player" was the goal, making the next pass a kickoff
      other.setVertZone(2);
      other.setHoriZone(1);
      ball = false;
      other.setBall(true);
      other.getKickoffTaker().setBall(true);//ball goes back to midfield for kickoff
      wasFoul = true;
      activePlayer = goal;
    }
    if(activePlayer.recoveredByTeammate){
      field.vertZone = 3;//the ball needs to stay in the final third
      lastPlayer = other.getSquad()[0];//nobody gets an assist, the other keeper is considered the last player
    }
    else{
      ball = false;
      other.setBall(true);
    }
  }

  //The methods for players to lose and regain energy
  public void loseEnergy(int time, boolean fullSim){
    for(Player p : squad){
      if(!p.getLName().endsWith("(R)")){
        p.loseEnergy(time, fullSim, false, false, 0);
      }
    }
  }
  public void regainEnergy(int time){
    for(Player p : squad){
      p.regainEnergy(time);
    }
  }


  //This method sets the team and all the players' ball to false (for halftime)
  public void setAllBallsFalse(){
      ball = false;
      for(Player p : squad){
          p.setBall(false);
      }
  }
  //This method returns the first kickoff taker who doesn't have a red
  public Player getKickoffTaker(){
    if(!squad[6].getLName().endsWith("(R)")){
      return squad[6];
    }
    else if(!squad[7].getLName().endsWith("(R)")){
      return squad[7];
    }
    //God forbid...
    else if(!squad[5].getLName().endsWith("(R)")){
      return squad[5];
    }
    else if(!squad[8].getLName().endsWith("(R)")){
      return squad[8];
    }
    else if(!squad[4].getLName().endsWith("(R)")){
      return squad[4];
    }
    else if(!squad[3].getLName().endsWith("(R)")){
      return squad[3];
    }
    else if(!squad[2].getLName().endsWith("(R)")){
      return squad[2];
    }
    else if(!squad[1].getLName().endsWith("(R)")){
      return squad[1];
    }
    else if(!squad[9].getLName().endsWith("(R)")){
      return squad[9];
    }
    else if(!squad[10].getLName().endsWith("(R)")){
      return squad[10];
    }
    return squad[0];//Goalie needs to kick it off then hurry back to the goal
  }
  //Getter methods
  public Player[] getSquad(){
      return squad;
  }
  public boolean hasBall(){
      return ball;
  }
  public String getAbbr(){
      return abbr;
  }
  public int getScore(){
      return score;
  }
  public String getCity(){
      return city;
  }
  public String getMascot(){
      return mascot;
  }
  public int getVertZone(){
    return field.vertZone;
  }
  public int getHoriZone(){
    return field.horiZone;
  }
  public Field getField(){
    return field;
  }
  public Player getBestPasser(){
    Player rtrn = null;
    for(int i = 2; i < squad.length; i++){
      if(!squad[i].hasRedCard() && (rtrn == null || squad[i].getTechnique() > rtrn.getTechnique())){
        rtrn = squad[i];
      }
      //in a tie you chose the worse shooter
      else if(squad[i].getTechnique() == rtrn.getTechnique() && squad[i].getShooting() < rtrn.getShooting()){
        rtrn = squad[i];
      }
    }
    return rtrn;
  }
  public Player getBestShooter(){
    Player rtrn = null;
    for(int i = 2; i < squad.length; i++){
      if(!squad[i].hasRedCard() && (rtrn == null || squad[i].getShooting() > rtrn.getShooting())){
        rtrn = squad[i];
      }
    }
    return rtrn;
  }
  //End getter methods

  //setter methods
  public void setBall(boolean ball){
      this.ball = ball;
  }
  public void setHomeTeam(boolean homeTeam){
    this.homeTeam = homeTeam;
  }
  public void setVertZone(int zone){
    field.vertZone = zone;
  }
  public void setHoriZone(int zone){
    field.horiZone = zone;
  }
  public void addShot(){
    shots++;
  }
  public void addSOT(){
    sOTs++;
  }
  public void addGol(){
    gols++;
  }
  public void addAssist(){
    assists++;
  }
  public void addBlock(){
    blocks++;
  }
  public void addPossession(){
    possession++;
  }
  public void setOuttaBounds(boolean set){
    outtaBounds = set;
  }
  public void addScore(){
      score++;
  }
  public void addFoul(){
    fouls++;
  }
  public void addTackle(){
    tackles++;
  }
  //This method prints out all player's statlines
  public String teamStats(int time){
    String print = "(Player/Team): Shots, SOTs, Goals, Assists, Passing, Dribbling, Blocks/Saves, Fouls/Tackles, Possession/Energy\n";
    String passing = passComplete + "/" + passAttempt;
    String dribbling = dribbleComplete + "/" + dribbleAttempt;
    print += city + " " + mascot + ": " + shots + ", " + sOTs + ", " + gols + ", " + assists + 
    ", " + passing + ", " + dribbling + ", " + blocks + ", " + fouls + "/" + tackles + ", " + 
    (int)(((double)possession / time) * 100.0 + 0.5) + "%\n";
    for(Player a : squad){
        print += positions[a.getPosition()] + a.getNumber() + " " + a.printStats() + "\n";
    }
    print += "Subs\n";
    for(Player a : substitutes){
      print += positions[a.getPosition()] + a.getNumber() + " " + a.printStats() + "\n";
    }
    return print;
  }

  //This methods isn't used in the actual code but is used for testing when I want to do multiple games at once
  public void resetStats(){
    summary = new ArrayList<String>();
    lastPlayer = new Player(0,0);
    field = new Field(this);
    overtime = false;
    outtaBounds = false;
    wasFoul = false;
    wasCorner = false;
    isCorner = false;
    shots = 0;
    sOTs = 0;
    gols = 0;
    assists = 0;
    passAttempt = 0;
    passComplete = 0;
    dribbleAttempt = 0;
    dribbleComplete = 0;
    blocks = 0;
    fouls = 0;
    tackles = 0;
    possession = 0;
    score = 0;
    for(Player p : squad){
      p.shots = 0;
      p.sOT = 0;
      p.goals = 0;
      p.passAttempt = 0;
      p.passComplete = 0;
      p.dribbleAttempt = 0;
      p.dribbleComplete = 0;
      p.blocks = 0;
      p.assists = 0;
      p.tackles = 0;
      p.fouls = 0;
      p.yCard = false;
      p.energy = 100;
    }
    for(Player p : substitutes){
      p.shots = 0;
      p.sOT = 0;
      p.goals = 0;
      p.passAttempt = 0;
      p.passComplete = 0;
      p.dribbleAttempt = 0;
      p.dribbleComplete = 0;
      p.blocks = 0;
      p.assists = 0;
      p.tackles = 0;
      p.fouls = 0;
      p.yCard = false;
      p.energy = 100;
    }
  }

  public String toString(){
    String print = city + " " + mascot + "\n";
    for(Player a : squad){
        print += positions[a.getPosition()] + a.getNumber() + " " + a + "\n";
    }
    print += "Subs\n";
    for(Player a : substitutes){
      print += positions[a.getPosition()] + a.getNumber() + " " + a + "\n";
    }
    return print;
  }
}