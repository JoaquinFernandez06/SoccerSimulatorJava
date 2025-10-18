public class four33 extends Team{
    Player cf = new Forward(1);//center striker (best striker)
    
    
    public four33(){
      super();
      formID = 1;
      squad = new Player[]{gk, cb1, cb2, lb, rb, cm, lm, rm, lf, rf, cf};
      //the squad members are not valid subs, bc they already played
      for(Player p : squad){
        p.setValidSub();
      }
      substitutes = new Player[]{d1, d2, d3, m1, m2, f1, f2};
    }
  }