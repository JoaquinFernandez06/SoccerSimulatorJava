public class SantiagoGrizzlies extends four42{

    public SantiagoGrizzlies(){
      city = "Santiago";
      mascot = "Grizzlies";
      abbr = "SAN";
      //(first, last, #, city, defending, passing, shooting)
      gk.fillOut("Bobby", "Romell", 1, city, 6, 5, 0, 0);
      cb2.fillOut("Dean", "Rantro", 22, city, 10, 5, 5, 9);
      cb1.fillOut("Carl", "Dembo", 6, city, 10, 8, 4, 9);
      lb.fillOut("Tommy", "Evans", 24, city, 10, 9, 3, 5);
      rb.fillOut("Davin", "Raimer", 7, city, 9, 9, 5, 3);
      cm2.fillOut("Bilal", "Szchaka", 17, city, 8, 9, 5, 2);
      cm.fillOut("Colin", "Andreus", 4, city, 8, 8, 8, 5);
      lm.fillOut("Alberto", "Palancho", 9, city, 4, 10, 8, 9);
      rm.fillOut("Stefan", "Cambry", 5, city, 4, 6, 5, 7);
      lf.fillOut("Carlos", "Barran", 11, city, 3, 4, 7, 1);
      rf.fillOut("Edmund", "Taylor", 10, city, 3, 8, 9, 3);
      //Subs are kept down here
      //The keeper doesn't get subbed during a game, but he's kept in the comments for easy replacement
      //gk.fillOut("Wil", "McDermott", 30, city, 5, 4, 0);
      d1.fillOut("Vance", "Armtis", 12, city, 9, 8, 1, 7);
      d2.fillOut("Jepp", "Solberg", 8, city, 7, 3, 2, 7);
      d3.fillOut("Ralph", "Ughi", 2, city, 5, 5, 5, 2);
      m1.fillOut("Nico", "Tremblay", 23, city, 3, 5, 2, 6);
      m2.fillOut("Vincent", "Driscoll", 15, city, 5, 7, 3, 1);
      f1.fillOut("Gavi", "Cuerro", 16, city, 1, 2, 7, 7);
      f2.fillOut("Piter", "Rammit", 10, city, 1, 2, 8, 8);
    }
  
  }