public class four42 extends Team{
    Player cm2 = new Mid(1);//another center mid (defensive)
    
    public four42(){
      super();
      formID = 0;
      squad = new Player[]{gk, cb1, cb2, lb, rb, cm, cm2, lm, rm, lf, rf};
      //the squad members are not valid subs, bc they already played
      for(Player p : squad){
        p.setValidSub();
      }
      substitutes = new Player[]{d1, d2, d3, m1, m2, f1, f2};
      //the subs need to be ranked
      for(int i = 0; i < substitutes.length - 1; i++){
        if(substitutes[i].getOvrlRating() < substitutes[i + 1].getOvrlRating()){
          Player temp = substitutes[i];
          substitutes[i] = substitutes[i + 1];
          substitutes[i + 1] = temp;
        }
        i++;//only players of the same position are compared to each other, so we skip every other i
      }
  
      
    }
  }