import java.util.*;
public class Player {
  //This variable is used only when a player misses a shot but his teammate gets the rebound
  boolean recoveredByTeammate = false;
  //Static "charts" used in some methods
  static final int[] NRG_BENCHMARKS = {70, 55, 45, 35, 30};
  static final int[] severity = {0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 4, 4, 5, 5, 5, 6, 6, 7, 8, 9, 10, 10, 11, 12, 13, 14, 15, 16, 17, 18, 20, 25, 25, 27, 30, 30, 35, 40, 45, 50, 55, 60};

  //Normal instance variables
  String team;
  String fName;
  String lName;
  int number;
  int position;

  //These ints are the player's ratings
  int defending;
  int technique;
  int shooting;
  int stamina;
  int ovrlRating;

  //The player's horizontal position on the field(back, midfield, front)
  int zone;
  //The player's side he's on(left, right, middle)
  int side;
  //This says if the player has the ball or not
  boolean ball = false;

  //These ints keep track of stats
  int shots = 0;
  int sOT = 0;//shots on target
  int goals = 0;
  int passAttempt = 0;
  int passComplete = 0;
  int dribbleAttempt = 0;
  int dribbleComplete = 0;
  int blocks = 0;//passes intercepted and shots deflected
  int assists = 0;
  int tackles = 0;//all tackles
  int fouls = 0;//unclean tackles

  //Some game attributes
  boolean yCard = false;
  double energy = 100;
  int injury = 0;

  //This int says if a player is a valid sub (if they already were subbed out, they can't be subbed in)
  boolean validSub = true;

  public Player(String fName, String lName, int number, /*int position,*/ int side){
    this.fName = fName;
    this.lName = lName;
    this.number = number;
    //this.position = position;
    //zone = position - 2;//This puts players in their respective zones using array notation
    //Keepers go in zone -1, which we'll have to put conditionals to avoid calling,
    //but that should prevent them from being passed to.
    this.side = side;
    ball = false;
  }

  //This constructor can be used in the Team class to make default position players,
  //making it easier to fill out a roster
  public Player(int position, int side){
    this.position = position;
    zone = position - 2;
    this.side = side;
  }

  //Then this method is used in Team subclasses to make the default players more specific
  public void fillOut(String fName, String lName, int number, String team, int def, int tech, int shoot, int stam){
    this.fName = fName;
    this.lName = lName;
    this.number = number;
    this.team = team;
    shooting = shoot;
    technique = tech;
    defending = def;
    stamina = stam;
    setOvrlRating();
  }

  public void setBall(boolean ball){
    this.ball = ball;
  }

  //Game methods
  public boolean pass(Player receiver, Field field, Player defender, Team hisTeam, Team other){
    Scanner input = new Scanner(System.in);
    passAttempt++;
    int advantage = 0;
    if(defender != null){//the keeper's defender is null
      advantage = technique - defender.getDefending();
    }
    if(field.vertZone < field.lastVertZone || field.vertZone < 2){//backwards passes and passes near your goal are 16% easier
      advantage += 5;
    }
    if(field.horiZone != 1){
      advantage -= 3;//passes to the sides of the field are more likely to go out of bounds and are therefore harder
    }
    int passChance = 20 + advantage;//average is 66%
    int complete = (int)(Math.random() * 30);
    //Passes to the keeper automatically work (screw you, Caballero)
    if(receiver.getPosition() == 1){
      complete = 0;
    }
    //if it's a kickoff
    if(!Game.additionalTime && Game.time == 0 || Game.time == 45 || Game.lastPlayer.equals(Team.goal) || (Game.time == 90) || (Game.time == 105)){
      ball = false;
      receiver.setBall(true);
      if(Game.fullSim){
        System.out.println(lName + " kicks off to " + receiver);
      }
      return true;
    }

    //Printing the ball's movement
    if(Game.fullSim && !Game.outtaBounds){
      if((Game.isCorner || (field.vertZone == 3 && field.lastVertZone == 3 && field.lastHoriZone != 1)) && field.horiZone == 1){
        System.out.print(lName + " crosses it");
      }
      else{
        System.out.print(lName + " passes it" + Field.firstMessage[(field.vertZone - field.lastVertZone) + 1]);
      }
      //if the ball changes horizontal and vertical position, we need an "and"
      if(field.horiZone != field.lastHoriZone && field.vertZone != field.lastVertZone){
        System.out.print(" and");
      }
      //if the ball goes out from the center
      if(field.lastHoriZone != field.horiZone && field.lastHoriZone == 1){
        System.out.print(" out");
      }
      //if the ball goes in to the center
      else if(field.lastHoriZone != field.horiZone && field.horiZone == 1){
        System.out.print(" in");
      }
      //if the ball is kicked across the field (left to right, vice versa)
      else if(field.lastHoriZone != field.horiZone && Math.abs(field.lastHoriZone - field.horiZone) == 2){
        System.out.print(" across the field");
      }
    }
    //The print if it's a throw in
    else if(Game.outtaBounds){
      if(Game.fullSim){
      System.out.print(lName + " throws it in");}
      Game.outtaBounds = false;
    }

    //The actual outcome of the pass
    boolean redCardRec = receiver.hasRedCard();
    boolean redCardDef = defender != null && defender.hasRedCard();
    //if the pass goes out of bounds
    if(defender != null && complete > passChance && field.horiZone != 1 && complete > 22 && !Game.outtaBounds && !Game.isCorner){
      ball = false;
      if(redCardDef){
        //Red card defenders can't take throw ins
        defender = other.getKickoffTaker();
      }
      defender.setBall(true);
      Game.outtaBounds = true;
      if(Game.fullSim){
        System.out.println(" but the ball falls out of bounds. " + defender + " takes the throw in");
      }
      return false;
    }
    //if the pass fails but doesn't go out of bounds
    else if(!redCardDef && (redCardRec || (defender != null && complete > passChance))){
      ball = false;
      //For testing purposes
      //System.out.println("Receiver was " + receiver);
      defender.setBall(true);
      if(complete == 19 && !redCardRec){
        if(Game.fullSim){System.out.println(" to " + receiver + " but he's fouled by " + defender + " and the ref doesn't catch it!");}
        receiver.foulConsequences(defender, true, hisTeam, other);
      }
      else if(complete < 19 + (defender.getDefending() / 4) && !redCardRec){
        if(Game.fullSim){System.out.println(" to " + receiver + " but " + defender + " gets a clean tackle on him and steals the ball!");}
        receiver.foulConsequences(defender, true, hisTeam, other);
      }
      //There's a chance a block goes out of bounds (better defenders have lower chance)
      else if(!redCardRec && field.horiZone != 1 && Math.random() < 0.6 - defender.getDefending() / 20.0){
        if(Game.fullSim){System.out.print(" but it's deflected out of bounds by " + defender);}
        defender.addBlock();
        defender.setBall(false);
        receiver.setBall(true);
        //corner kick
        if(field.vertZone == 3 && Math.random() < 0.7){
          cornerKick(hisTeam, other);
          if(Game.fullSim){System.out.println(". It's a corner kick for " + hisTeam.getCity() + "!");}
        }
        else{
          if(Game.fullSim){System.out.println(". " + receiver + " takes the throw in.");}
          Game.outtaBounds = true;
          hisTeam.substitutions(false);
          other.substitutions(false);
        }
        return true;
      }
      else if(Game.fullSim){
        System.out.println(" but it's intercepted by " + defender);
      }
      //Give the defender a block
      defender.addBlock();
      return false;
    }
    //if it isn't a kickoff and works
    else{
      ball = false;
      receiver.setBall(true);
      if(Game.fullSim){
        System.out.print(" to " + receiver);
      }

      //FOULS (for successful passes)
      if(defender != null && !redCardDef && complete > passChance - 2 /*play with this number */ && receiver.getPosition() != 0){
        //if a foul is committed, it doesn't count as a completed pass (for stats)
        if(Game.fullSim){
        System.out.print(" but he's fouled by " + defender + " and is awarded a ");
        }
        //if a player is fouled in middle front zone, they get a pk
        if(field.vertZone == 3 && field.horiZone == 1){
            if(Game.fullSim){
              System.out.println("penalty!");
            }
            receiver.foulConsequences(defender, false, hisTeam, other);
            receiver.setBall(false);
            Player taker = hisTeam.getBestShooter();
            taker.setBall(true);
            hisTeam.ifGoal(taker.pK(other.getSquad()[0], true, hisTeam, other), other, taker, true);
        }
        else{
          if(Game.fullSim){
            System.out.println("free kick");
          }
          Game.isFreeKick = true;
          Player sub = receiver.foulConsequences(defender, false, hisTeam, other);
          if(sub !=  null){receiver = sub;}
          if(field.vertZone == 3){
            if(Game.fullSim){
            input.nextLine();}
            //Let's try every free kick near the goal is shot
            Game.lastPlayer = null;
            Game.printField();
            hisTeam.ifGoal(receiver.shoot(other, other.getDefender(), field, hisTeam), other, receiver, false);
            Game.isFreeKick = false;
          }
        }
      }
      else{//
        if(Game.fullSim){
        System.out.println();
        }
        //Give them a completed pass for their statline
        passComplete++;
      }
      return true;
    }
  }
  //End pass method
  
  //The method for players to score
  public boolean shoot(Team other, Player defender, Field field, Team hisTeam){//we need the player's team in here to update its stats
    Scanner input = new Scanner(System.in);
    recoveredByTeammate = false;
    //Add a shot to their counter
    shots++;
    //Add a shot to the team stats
    hisTeam.addShot();
    if(Game.fullSim){
      System.out.print(lName + " shoots...");
      input.nextLine();
    }
    //First a defender has a (low) chance of deflecting it
    if(!defender.hasRedCard() && Math.random() * 45 < defender.getDefending()){
      if(Game.fullSim){System.out.print("But " + defender + " deflects it ");}
      defender.addBlock();
      //Could go out (corner kick), to another player, or still on target (og possibility)
      //Better defender are more likely to kick it out
      if((int)(Math.random() * 30) < 10 + defender.getDefending()){
        cornerKick(hisTeam, other);
        if(Game.fullSim){
          System.out.println("out of bounds for a corner!");
        }
      }
      else{//no og yet
        getRebound(hisTeam, other, defender, field.horiZone);
      }
      return false;
    }
    //Second we check if the shot is on target, which is impacted by the shooting skill
    int onTarget = 11 + (shooting - 5);
    if(field.horiZone == 1){//shooting is easier from the center
      onTarget += 5;
    }
    int targeting = (int)(Math.random() * 30);
    //If the shot is on target...
    if(targeting < onTarget){
      //add a shot on target to their counter and team stats
      sOT++;
      hisTeam.addSOT();
      if(Game.fullSim){
        System.out.print("It's on target and... ");
        input.nextLine();
      }
      //now we see if the keeper saves it, which is impacted by goalie's defense as well as the shooting skill
      int advantage = shooting - other.getSquad()[0].getDefending();
      int goalChance = 10 + advantage;//default goal is 33%
      //this is the "die roll" that is compared to the goalChance to see if there's a goal
      int dieRoll = (int)(Math.random() * 30);
      
      //if it's a goal
      if(dieRoll < goalChance){
        if(Game.fullSim){
          System.out.println("GOOOOOOOOOOL!!!!!!! By " + lName);
        }
        //If the last player is on the same team as the scorer, they get credited with an assist
        if(Game.lastPlayer != null && !Game.lastPlayer.equals(this) && Game.lastPlayer.getTeam().equals(team)){
          if(Game.fullSim){
            System.out.println("With the assist by " + Game.lastPlayer.getLName());
          }
          Game.lastPlayer.addAssist();
          hisTeam.addAssist();
        }
        //Add a goal to their statline
        goals++;
        ball = false;
        return true;
      }
        
      //if a shot on target is not a goal, either the keeper scoops it up or hits it away where another player gets it
      //better goalies get a lower goalChance, increasing the chance of scooping it up
      else if(dieRoll < 18){
        //The keeper gets a save
        other.getSquad()[0].addBlock();
        if(Game.fullSim){
          System.out.println("Saved! By " + other.getSquad()[0]);
        }
        ball = false;
        other.getSquad()[0].setBall(true);//keeper gets the ball
        other.setVertZone(0);
        other.setHoriZone(1);
        hisTeam.substitutions(false);
        other.substitutions(false);
        return false;
      }
      //otherwise the ball is gotten by another player or is a corner kick (25% chance of corner)
      else{
        if(Game.fullSim){
          System.out.print(other.getSquad()[0].getLName() + " hits it away");
        }
        if(Math.random() < 0.25){
          cornerKick(hisTeam, other);
          if(Game.fullSim){
          System.out.println(" but it goes out of bounds for a corner!");}
        }
        else{
          if(Game.fullSim){System.out.println("!");}
          getRebound(hisTeam, other, null, -1);
        }
        //The keeper gets a save
        other.getSquad()[0].addBlock();
        return false;
      }
    }//end on target if statement
    //if the shot is not on target, the goalie gets it or it's a post hit
    //Rebound (10% of shots)
    if(targeting <= onTarget + 2){
      if(Game.fullSim){
        System.out.println("And the ball bounces off the " + (Math.random() < 0.5 ? "crossbar! " : "post! "));
      }
      getRebound(hisTeam, other, null, -1);
    }
    //Goal Kick
    else{
      ball = false;
      if(Game.fullSim){
        System.out.println("And he misses it! The ball goes to " + other.getSquad()[0] + " for the goal kick");
      }
      //The ball goes out of bounds, so teams can make substitutions
      hisTeam.substitutions(false);
      other.substitutions(false);
      other.getSquad()[0].setBall(true);
      other.setBall(true);
      other.setVertZone(0);
      other.setHoriZone(1);
    }
    return false;  
  }
  //End shoot method

  //The dribble method
  public boolean dribble(Player d1, Player d2, Field field, Team hisTeam, Team otherTeam){
    dribbleAttempt++;
    int adv1, adv2;
    adv1 = technique - d1.getDefending();
    adv2 = technique - d2.getDefending();
    int chance1 = 23 + adv1;//Default chance is 76% (23/30)
    int chance2 = 23 + adv2;
    //Printing movement
    if(Game.fullSim){
      System.out.print(this + " dribbles it up the ");
      if(field.horiZone != 1){
        System.out.print("side");
      }
      else{
        System.out.print("middle");
      }
    }
    boolean successful = true;
    Player defender = null;
    int complete1 = (int)(Math.random() * 30);
    int complete2 = (int)(Math.random() * 30);
    int complete = 0;
    //Dribble past the first defender
    if(complete1 > chance1 && !d1.hasRedCard()){
      successful = false;
      defender = d1;
      complete = complete1;
    }
    //Dribble past the second defender
    else if(complete2 > chance2 && !d2.hasRedCard()){
      successful = false;
      defender = d2;
      complete = complete2;
    }
    //If it failed
    if(!successful){
      ball = false;
      defender.setBall(true);
      defender.addBlock();
      if(complete == 22){
        if(Game.fullSim){System.out.println(" but he's fouled by " + defender + " and the ref doesn't catch it!");}
        foulConsequences(defender, true, hisTeam, otherTeam);
      }
      else if(complete < 22 + (defender.getDefending() / 3)){
        if(Game.fullSim){System.out.println(" but " + defender + " gets a clean tackle on him and steals the ball!");}
        foulConsequences(defender, true, hisTeam, otherTeam);
      }
      else if(Game.fullSim){System.out.println(" but it's stolen by " + defender);}
      return false;
    }
    if(Game.fullSim){System.out.println();}
    dribbleComplete++;
    return true;
  }

  //The penalty kick method
  public boolean pK(Player gK, boolean inGame/*if the pk isn't part of a shootout*/, Team hisTeam, Team other){
    Scanner input = new Scanner(System.in);
    if(inGame){shots++;
      hisTeam.addShot();
    }
    if(Game.fullSim){
    System.out.print(this + " steps up to take the penalty.");
    }
    //The player taking the shot shoots center(1)(easier to defend, harder to miss) left(0) or right(2)(harder to defend, easier to miss). Better shooters are more likely to shoot outside
    ArrayList<Integer> goalSides = new ArrayList<Integer>();
    int shotDifficulty = 1;//this int represents a multiplier for how difficult the shot is to hit and defend
    for(int i = 0; i < shooting; i++){
      goalSides.add(0);
      goalSides.add(2);
      goalSides.add(0);
      goalSides.add(2);
      goalSides.add(0);
      goalSides.add(2);
      goalSides.add(0);
      goalSides.add(2);
      //because we add left and right, players are much more likely to shoot to a side then up the middle
    }
    for(int i = 0; i < 10 - shooting; i++){
      goalSides.add(1);
    }
    int goalSide = goalSides.get((int)(Math.random() * goalSides.size()));
    if(goalSide != 1){
      shotDifficulty *= 2;//if the shot goes to one of the sides, the difficulty increases
    }
    //The shot also is low(easier to defend, less likely to miss) or high (harder to defend, more likely to miss).
    ArrayList<Integer> goalHeights = new ArrayList<Integer>();
    //the low/high ratio should be more balanced
    for(int i = 0; i < shooting; i++){
      goalHeights.add(1);
      //if it's up the middle it's more likely to go up
      if(goalSide == 1){
        goalHeights.add(1);
      }
    }
    for(int i = 0; i < 11 - shooting; i++){
      goalHeights.add(0);
    }
    int goalHeight = goalHeights.get((int)(Math.random() * goalHeights.size()));
    if(goalHeight == 1){
      shotDifficulty *= 2;
    }
    String[] sideMessage = {"left", "middle", "right"};
    String[] heightMessage = {"bottom", "top"};
    //difficulty multiplier increases chance keeper misses
    //Based on shooting skill and the keeper's blocking skill, the keeper is more or less likely to go the right direction
    int keeperAdvantage = (gK.getDefending() - shooting)/2;
    //it's mostly 50/50 though
    int keeperSide;
    int keeperSideDeterminer = (int)(Math.random() * 50);
    if(keeperSideDeterminer > 25 - keeperAdvantage){
        keeperSide = goalSide;
    }
    else if(keeperSideDeterminer > 24 - keeperAdvantage){
        keeperSide = 1;
    }
    else{
        keeperSide = 2 - goalSide;//the wrong way
    }
    if(Game.fullSim){
    input.nextLine();
    System.out.println(lName + " shoots at the " + heightMessage[goalHeight] + " " + sideMessage[goalSide] + "...");
    if(keeperSide == 1){
        System.out.print(gK.getLName() + " stays near the middle...");
    }
    else{
        System.out.print(gK.getLName() + " dives " + sideMessage[keeperSide] + "...");
    }}
    int goalChance = 0;
    //Based on shot difficulty, the keeper is more or less likely to block it (if he goes the right direction)
    if(keeperSide == goalSide){
        //Default goal if the goalie guesses right is low chance
        goalChance = 45 - (shotDifficulty * (shooting / 4));
    }
    else if(keeperSide == 1){
        //if the keeper stays in the middle, he has a better chance of saving then if he goes the wrong way
        goalChance = 5 - (shotDifficulty * (shooting / 4));
    }
    else if(keeperSide != goalSide){
        //if the keeper goes the wrong way, it's near impossible he saves it
        goalChance = 0 - (shotDifficulty * (shooting / 4));
    }
    int keeperSave = (int)(Math.random() * 50);
    if(Game.fullSim){
      input.nextLine();
    }
    if(keeperSave <= goalChance){
      if(Game.fullSim){
        System.out.println("and he saves it! No goal!");
      }
      if(inGame){
        //The keeper gets a save
        other.getSquad()[0].addBlock();
        other.addBlock();
        //The player gets a SOT
        sOT++;
        hisTeam.addSOT();
        ball = false;
        hisTeam.setBall(false);
        other.setBall(true);
        other.getSquad()[0].setBall(true);//keeper gets the ball
        other.setVertZone(0);
        other.setHoriZone(1);
      }
      return false;
    }
    else{
      //Based on shooting skill, the shot may or may not miss
      if(Game.fullSim){
        System.out.print(gK.getLName() + " misses it ");
      }
      int missChance = 15 + (shooting - shotDifficulty * 2);
      int hitOrMiss = (int)(Math.random() * 20);
      if(hitOrMiss < missChance || (goalSide == 1 && goalHeight == 0)){
        if(Game.fullSim){
          System.out.println("and the ball goes in! Goooool!");
        }
        if(inGame){
            goals++;
            sOT++;
            ball = false;
        }
        return true;
      }
      else if(hitOrMiss <= missChance + 1){
        if(Game.fullSim){
          String[] postMessage = {"post", "crossbar", "post"};
          System.out.println("but the ball bounces off the " + postMessage[goalSide] + "! No goal!");
        }
        //If we're in a game somebody needs to get the rebound
        if(inGame){
          hisTeam.setBall(false);
          getRebound(hisTeam, other, null, -1);
          return false;
        }}
      else{
        if(Game.fullSim){
          String[] missMessage = {"wide", "too high"};
          System.out.println("but the ball goes " + missMessage[goalHeight] + "! No goal!");
        }
        if(inGame){
        ball = false;
        hisTeam.setBall(false);
        other.setBall(true);
        other.getSquad()[0].setBall(true);//keeper gets the ball
        other.setVertZone(0);
        other.setHoriZone(1);
        hisTeam.substitutions(false);
        other.substitutions(false);}
      }
    }
    return false;
  }

  //The method for recovering goal rebounds
  public void getRebound(Team hisTeam, Team other, Player notAllowed, int horiZone){
    int side = horiZone == -1 ? (int)(Math.random() * 3) : horiZone;
    setZones(3, side, hisTeam, other);
    Player oRecoverer = hisTeam.getPlayerTarget(null, false);
    Player dRecoverer = other.getDefender();
    while(dRecoverer.equals(notAllowed) || (oRecoverer.hasRedCard() && dRecoverer.hasRedCard())){
      dRecoverer = other.getDefender();
    }
    //Initially, both players have a 50% chance of getting the rebound, but we then subtract the defender's defense from the offender's offense (avg of pass and shoot) to give the better player a better chance
    int oChance = 10 + ((oRecoverer.getTechnique() + oRecoverer.getShooting()) / 2) - dRecoverer.getDefending();
    Player recoverer;
    if(!oRecoverer.hasRedCard() && ((int)(Math.random() * 20) < oChance) || dRecoverer.hasRedCard()){
      recoverer = oRecoverer;
    }
    else{
      recoverer = dRecoverer;
    }
    //now all the things need to be updated depending on who got the ball
    //If the same guy gets the ball, all we need to do is return false bc the goal missed
    if(recoverer.equals(this)){
      if(Game.fullSim){
        System.out.println("but it's recovered by " + lName + " again!");
      }
      recoveredByTeammate = true;
      hisTeam.setBall(true);
      //return false;
    }
    //an attacking teammate gets the ball
    else if(recoverer.getTeam().equals(team)){
      if(Game.fullSim){
        System.out.println("but it's recovered by " + recoverer + "!");
      }
      recoveredByTeammate = true;
      setBall(false);
      recoverer.setBall(true);
      hisTeam.setBall(true);
      //return false;
    }
    //a defender gets it
    else{
      if(Game.fullSim){
        System.out.println("and it's recovered by " + recoverer);
      }
      setBall(false);
      recoverer.setBall(true);
      other.setBall(true);
      other.setVertZone(1);
      other.setHoriZone(side);
      //return false;
    }   
  }

  public void cornerKick(Team hisTeam, Team other){
    Game.isCorner = true;
    setBall(false);
    hisTeam.getBestPasser().setBall(true);
    recoveredByTeammate = true;
    hisTeam.setVertZone(3);
    other.setVertZone(1);
    if(hisTeam.getHoriZone() == 1){
      hisTeam.setHoriZone(2 * (int)(Math.random() * 2));
      other.setHoriZone(2 - side);
    }
  }

  public void setZones(int vert, int hori, Team hisTeam, Team other){
    hisTeam.setVertZone(vert);
    hisTeam.setHoriZone(hori);
    other.setVertZone(4 - vert);
    other.setHoriZone(2 - hori);
  }

  //The method for players to lose energy based on stamina and have their stats updated based on their energy
  public void loseEnergy(boolean play, boolean foul, int foulUpdate){
    //Goalies don't lose energy
    if(position == 0 || Game.time < 2){
      return;
    }
    double prevEnergy = energy;//we need to save what their energy was so we know if stats change
    if(!foul){
    if(stamina == 1 && !play){
        energy -= 1.5;
    }
    //Players lose energy every (stamina / 2) minutes
    else if(stamina != 1 && Game.time % (stamina / 2) == 0 && !play){
      energy--;
    }
    if(play){//players lose energy every time they touch the ball
      energy--;
    }}
    else{
      energy -= foulUpdate;
    }
    //Now their stats change as they pass benchmarks
    for(int bmark : NRG_BENCHMARKS){
      if(prevEnergy >= bmark && energy < bmark){
        defending--;
        technique--;
        shooting--;
      }
      else{
        break;
      }
      if(bmark == 30 && Game.fullSim && !foul && !lName.endsWith("(R)")){
        System.out.println(fName + " " + lName + " is very tired.");
      }
    }
    if(prevEnergy >= 0 && energy < 0 && !lName.endsWith("(R)")){
      defending = -1;
      technique = -1;
      shooting = -1;
      energy = 0;
    }
    setOvrlRating();
  }

  public void regainEnergy(){//the method for players to get energy back during halftime and before overtime
    double prevEnergy = energy;
    if(Game.time == 44){//halftime has the biggest return of energy
      energy += (2 * stamina);
    }
    else if(Game.time == 89){//small boost between full & halftime
      energy += stamina;
    }
    else if(Game.time == 104){//OT halftime is short
      energy += 0.5 * stamina;
    }
    //Now we undo the benchmarks they passed when they were tired
    for(int bmark : NRG_BENCHMARKS){
      if(prevEnergy <= bmark && energy > bmark){
        defending++;
        technique++;
        shooting++;
      }
      else{
        break;
      }
    }
    if(energy > 100){
      energy = 100;
    }
  }

  //returns the sub for the injured player (if he exists)
  public Player foulConsequences(Player fouler, boolean wasClean, Team team1, Team team2){
    Scanner input = new Scanner(System.in);
    int severityPicker = (int)(Math.random() *  severity.length);
    //System.out.println(damagePicker);
    if(wasClean){
      //Clean tackles don't cause significant damage (usually)
      severityPicker -= 9;
    }
    if(severityPicker < 0){
      severityPicker = 0;
    }
    int severe = severity[severityPicker];
    int damage = severe / ((int)(Math.random() * 6) + 1);//an aggressive foul won't necessarily produce injury
    loseEnergy(false, true, damage);
    //Record their injury
    if(damage >= 55){
      if(Game.fullSim){
        input.nextLine();
        String[] prints = {" looks pretty severely injured", " isn't getting back up", " is struggling to rise", " doesn't look too great"};
        System.out.println(lName + prints[(int)(Math.random() * 4)]);
      }
      injury += 3;
    }
    else if(damage >= 30){
      if(Game.fullSim){
        input.nextLine();
        String[] prints = {" is struggling to rise", " doesn't look too great", " looks a bit shaken up", " is looking for a card", " is rolling on the ground"};
        System.out.println(lName + prints[(int)(Math.random() * 5)]);
      }
      injury += 2;
    }
    else if(damage >= 11){
      if(Game.fullSim){
        input.nextLine();
        String[] prints = {" looks a bit shaken up", " is looking for a card", " gets to his feet wincing", " is rolling on the ground"};
        System.out.println(lName + prints[(int)(Math.random() * 4)]);
      }
      injury += 1;
    }
    boolean injured;
    //Severely injured players can be subbed out in the first half
    injured = injury >= 3;
    //End recording injury
    fouler.addTackle();
    team2.addTackle();
    if(!wasClean){
      fouler.addFoul();
      team2.addFoul();
      //determine if ref gives a card or not
      if(severe >= 55 || (severe >= 25 && fouler.hasYellow())){
        //red card
        if(Game.fullSim && fouler.hasYellow()){
          input.nextLine();
          System.out.println("And the ref is going to give " + fouler.getLName() + " a yellow card! That's his second of the match! The ref pulls out the red! " + fouler.getLName() + " is out!");
        }
        else if(Game.fullSim){
          input.nextLine();
          System.out.println("The ref pulls out the red card! He's sending " + fouler.getLName() + " out of the game!");
        }
        Game.summary.add("(R) " + fouler + " (" + team2.abbr + ") " + Game.time + "'");
        fouler.setLName(false);
        //The code (shouldn't) need this but it's a good extra security measure
        // fouler.setDefending(-100);
        // fouler.setTechnique(-100);
        // fouler.setShooting(-100);
      }
      else if(severe > 25){
        //yellow card
        fouler.giveYellow();
        if(Game.fullSim){
          input.nextLine();
          System.out.println("And the ref is going to give " + fouler.getLName() + " a yellow card!");
        }
        Game.summary.add("(Y) " + fouler + " (" + team2.abbr + ") " + Game.time + "'");
        fouler.setLName(true);
      }
      //Both teams can make substitutions
      Player t1 = team1.substitutions(injured);
      Player t2 = team2.substitutions(injured);
      if(t1 != null){
        return t1;
      }
      if(t2 != null){
        return t2;
      }
    }
    return null;
  }

  //Getter methods
  public String getFName(){
      return fName;
  }
  public String getLName(){
      return lName;
  }
  public int getNumber(){
      return number;
  }
  public int getPosition(){
      return position;
  }
  public int getZone(){
      return zone;
  }
  public int getSide(){
      return side;
  }
  public boolean hasBall(){
      return ball;
  }
  public String getTeam(){
      return team;
  }
  public int getShooting(){
      return shooting;
  }
  public int getTechnique(){
      return technique;
  }
  public int getDefending(){
      return defending;
  }
  public boolean getValidSub(){
    return validSub;
  }
  public int getOvrlRating(){
      return ovrlRating;
  }
  public int getStamina(){
    return stamina;
  }
  public double getEnergy(){
    return energy;
  }
  public boolean hasYellow(){
    return yCard;
  }
  public boolean hasRedCard(){
    return lName.endsWith("(R)");
  }
  //End getter methods

  //Setter methods
  public void setSide(Player p){
    side = p.getSide();
  }
  public void setDefending(int i){
    defending = i;
  }
  public void setTechnique(int i){
    technique = i;
  }
  public void setShooting(int i){
    shooting = i;
  }
  public void addShot(){
      shots++;
  }
  public void addGoal(){
      goals++;
  }
  public void addBlock(){
      blocks++;
  }
  public void addAssist(){
      assists++;
  }
  public void addTackle(){
    tackles++;
  }
  public void addFoul(){
    fouls++;
  }
  public void giveYellow(){
    yCard = true;
  }
  public void setLName(boolean yellow){
    if(yellow){
      lName += "(Y)";
    }
    else{
      lName += "(R)";
    }
  }
  public void setValidSub(){
    //a player can't become a valid sub during the game, so this method only needs to set to false
    validSub = false;
  }
  //This method is overwritten in each player's class
  public void setOvrlRating(){
  
  }

    public String printStats(){
    String passing = passComplete + "/" + passAttempt;
    String dribbling = dribbleComplete + "/" + dribbleAttempt;
      return fName + " " + lName + ": " + shots + ", " + sOT + ", " + goals + ", " + assists + ", " + 
      passing + ", " + dribbling + ", " + blocks + ", " + fouls + "/" + tackles + ", " + energy + "%";
    }

    public String toString(){
        //The toString returns the player's full name
        return fName + " " + lName;
    }
}