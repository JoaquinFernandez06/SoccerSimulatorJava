public class NLFC extends four42{
    public NLFC(){
      //Great Defense (35) but bad offense (12)
      city = "New Lions";
      mascot = "FC";
      abbr = "NLFC";
      //(first, last, #, city, defending, passing, shooting)
      gk.fillOut("Tony", "Brandise", 1, city, 10, 10, 0, 0);
      cb1.fillOut("Fred", "Escarra", 4, city, 10, 10, 1, 4);
      cb2.fillOut("Albert", "Hasenkamp", 12, city, 10, 10, 1, 6);
      lb.fillOut("Gordo", "Sanchez", 6, city, 10, 10, 1, 3);
      rb.fillOut("Yorick", "Vogel", 14, city, 10, 10, 1, 6);
      cm.fillOut("Kirio", "Arrestcha", 5, city, 10, 10, 1, 5);
      cm2.fillOut("Johannes", "Pickering", 7, city, 10, 10, 1, 8);
      lm.fillOut("Marc", "Leclerc", 2, city, 1, 4, 3, 5);
      rm.fillOut("Sior", "Almer",16, city, 1, 4, 3, 9);
      lf.fillOut("Triston", "Dorsey", 10, city, 1, 3, 4, 4);
      rf.fillOut("Werner", "Kyanston", 11, city, 1, 3, 4, 8);
      //Subs can be saved in the comments for easy replacement
      //gk.fillOut("Trent", "Bonilix", 23, city, 7, 6, 0);
      d1.fillOut("Christopher", "Stetson", 15, city, 9, 9, 1, 4);
      d2.fillOut("Gideon", "Fiala", 2, city, 9, 9, 1, 4);
      d3.fillOut("Dominic", "Glass", 8, city, 9, 9, 1, 2);
      m1.fillOut("Alvin", "Harding", 3, city, 9, 9, 1, 7);
      m2.fillOut("Rosco", "Tam", 18, city, 1, 3, 2, 10);
      f1.fillOut("Gary", "Seffen", 21, city, 1, 2, 3, 9);
      f2.fillOut("Abo", "Peng", 9, city, 1, 2, 3, 5);
    }
}