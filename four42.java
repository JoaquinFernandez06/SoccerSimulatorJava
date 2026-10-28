public class four42 extends Team{
    Player cm2 = new Mid(1);//another center mid (defensive)
    
    public four42(){
      formID = 0;
      squad = new Player[]{gk, cb1, cb2, lb, rb, cm, cm2, lm, rm, lf, rf};
      substitutes = new Player[]{d1, d2, d3, m1, m2, f1, f2};
      for(Player p : squad){
        p.setValidSub();
      }
    }
  }