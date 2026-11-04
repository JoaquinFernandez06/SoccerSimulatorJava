public class LombardTB extends four33{
    //Great offense (35) but bad defense (12)
    public LombardTB(){
      city = "Lombard";
      mascot = "Thunderbirds";
      abbr = "LOM";
      //(first, last, #, city, defending, passing, shooting)
      gk.fillOut("Angus", "Sheridan", 1, city, 4, 3, 0, 0);
      cb1.fillOut("Salvador", "Pope", 14, city, 4, 3, 1, 7);
      cb2.fillOut("Tohari", "Kumagi", 15, city, 4, 3, 1, 4);
      lb.fillOut("Khai", "Prohaszka", 16, city, 4, 3, 1, 4);
      rb.fillOut("Daryl", "Hirsch", 18, city, 4, 3, 1, 5);
      cm.fillOut("Nicolao", "Bach", 19, city, 3, 4, 1, 1);
      lm.fillOut("Federico", "Brennan", 11, city, 1, 10, 10, 5);
      rm.fillOut("Didac", "Valentino", 6, city, 1, 10, 10, 6);
      lf.fillOut("Martin", "Jimenez", 9, city, 1, 10, 10, 4);
      rf.fillOut("Mazhe", "Byers", 8, city, 1, 10, 10, 9);
      cf.fillOut("Lonan", "Lysenko", 10, city, 1, 10, 10, 6);
      //Subs can be saved in the comments for easy replacement
      //gk.fillOut("Vincent", "Costello", 29, city, 8, 5, 0);
      d1.fillOut("Daniel", "Gerben", 13, city, 3, 2, 1, 6);
      d2.fillOut("Derek", "Caito", 5, city, 3, 2, 1, 10);
      d3.fillOut("Abram", "Fuller", 4, city, 3, 2, 1, 10);
      m1.fillOut("Ely", "Heineken", 25, city, 2, 3, 1, 6);
      m2.fillOut("Ramirez", "Bardos", 12, city, 1, 8, 8, 4);
      f1.fillOut("Tino", "Sims", 20, city, 1, 9, 9, 4);
      f2.fillOut("Halo", "Matos", 7, city, 1, 9, 9, 9);
    }
}