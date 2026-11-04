public class NADutchmen extends four42{
    public NADutchmen(){
      //Second best team (27) but bad subs (<15)
      city = "New Amsterdam";
      mascot = "Dutchmen";
      abbr = "NAD";
      //(first, last, #, city, defending, passing, shooting)
      gk.fillOut("Teddy", "Gilliam", 1, city, 9, 6, 0, 0);
      cb1.fillOut("Trent", "O'Hara", 4, city, 9, 6, 3, 7);
      cb2.fillOut("Frank", "Bruno", 8, city, 9, 6, 3, 5);
      lb.fillOut("Stanley", "DeTosey", 24, city, 9, 6, 3, 10);
      rb.fillOut("Killian", "Sennkinde", 13, city, 9, 6, 3, 4);
      cm.fillOut("Braden", "Garnett", 11, city, 5, 9, 4, 10);
      cm2.fillOut("Narendra", "Vukovic", 5, city, 5, 9, 4, 2);
      lm.fillOut("Monro", "Baptista", 14, city, 4, 9, 5, 6);
      rm.fillOut("Roland", "Villenueve", 9, city, 4, 9, 5, 3);
      lf.fillOut("Ben", "Langdon", 10, city, 3, 6, 9, 5);
      rf.fillOut("Rene", "Coemans", 12, city, 3, 6, 9, 3);
      //Subs can be saved in the comments for easy replacement
      //gk.fillOut("Woulf", "Doraz", 30, city, 8, 7, 0);
      d1.fillOut("Oscar", "Monette", 2, city, 5, 3, 1, 3);
      d2.fillOut("Lorro", "D'amor", 7, city, 4, 3, 2, 7);
      d3.fillOut("Will", "Higgins", 16, city, 4, 2, 1, 2);
      m1.fillOut("Shidar", "Goncal", 3, city, 2, 5, 3, 10);
      m2.fillOut("Jason", "Barr", 18, city, 2, 4, 4, 4);
      f1.fillOut("Graham", "Huber", 15, city, 1, 3, 4, 9);
      f2.fillOut("D'Angelo", "Vegas", 6, city, 1, 1, 6, 4);
    }
}