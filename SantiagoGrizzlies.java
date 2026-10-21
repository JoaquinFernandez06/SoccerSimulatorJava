public class SantiagoGrizzlies extends four42{

    public SantiagoGrizzlies(){
      //This team is very bad (1/2 of average) with average stamina
      city = "Santiago";
      mascot = "Grizzlies";
      abbr = "SAN";
      //(first, last, #, city, defending, passing, shooting, stamina)
      gk.fillOut("Bobby", "Romell", 1, city, 3, 3, 0, 0);
      cb2.fillOut("Dean", "Rantro", 22, city, 3, 3, 1, 5);
      cb1.fillOut("Carl", "Dembo", 6, city, 3, 3, 1, 5);
      lb.fillOut("Tommy", "Evans", 24, city, 3, 3, 1, 5);
      rb.fillOut("Davin", "Raimer", 7, city, 3, 3, 1, 5);
      cm2.fillOut("Bilal", "Szchaka", 17, city, 2, 3, 2, 5);
      cm.fillOut("Colin", "Andreus", 4, city, 2, 3, 2, 5);
      lm.fillOut("Alberto", "Palancho", 9, city, 2, 3, 2, 5);
      rm.fillOut("Stefan", "Cambry", 5, city, 2, 3, 2, 7);
      lf.fillOut("Carlos", "Barran", 11, city, 1, 3, 3, 5);
      rf.fillOut("Edmund", "Taylor", 10, city, 1, 3, 3, 5);
      //Subs are kept down here
      //The keeper doesn't get subbed during a game, but he's kept in the comments for easy replacement
      //gk.fillOut("Wil", "McDermott", 30, city, 5, 4, 0);
      d1.fillOut("Vance", "Armtis", 12, city, 3, 1, 1, 7);
      d2.fillOut("Jepp", "Solberg", 8, city, 4, 1, 1, 7);
      d3.fillOut("Ralph", "Ughi", 2, city, 3, 2, 2, 5);
      m1.fillOut("Nico", "Tremblay", 23, city, 2, 3, 2, 6);
      m2.fillOut("Vincent", "Driscoll", 15, city, 1, 4, 1, 5);
      f1.fillOut("Gavi", "Cuerro", 16, city, 1, 2, 3, 5);
      f2.fillOut("Piter", "Rammit", 10, city, 1, 3, 3, 5);
    }
  
  }