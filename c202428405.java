import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class c202428405 {



static class Slot {
    ArrayList<Rabbit> rabbits = new ArrayList<>();
    ArrayList<Carrot> carrots = new ArrayList<>();
}

static class Rabbit {
    String name;
    int points;
    int index;

    Rabbit(String name,Box box) {
        this.name = name;
        this.points = 0;
        this.index=0;
        box.slots[0].rabbits.add(this); 

    }
}

static class Carrot {
    int index;         
    long placedAt; // provides to obtain duration info

    Carrot(int index) {
        this.index = index;
        this.placedAt = System.currentTimeMillis();
    }
}


// I may also can use 2d array however ArrayList is so much easier
static class Box {
    
    Slot[] slots;
    Random rnd = new Random();

    Box(int n) {
    slots = new Slot[n];

        for (int i = 0; i < n; i++) { // I was expecting a better box structure from me anyway I jsut used "for loop"
            slots[i]= new Slot();
        }
    }

    synchronized void rabbit_jumps(Rabbit r) {
      
        slots[r.index].rabbits.remove(r);
        r.index++;
        slots[r.index].rabbits.add(r);
        System.out.printf("%s jumps to box %d%n", r.name, r.index);

        eat_carrot(r); // rabbit jumps and DİRECTLY eat if there is a carrot

          if (r.index == slots.length - 1) {
            System.out.println(r.name + "  has " + r.points + "points%n");
            return;
        }
    }

    synchronized void place_carrot() {
    int slot = rnd.nextInt(slots.length);  
    slots[slot].carrots.add(new Carrot(slot));   
    System.out.printf("Person puts carrot to box %d%n", slot);
}

    synchronized void remove_carrot(long timeout) {
        long now = System.currentTimeMillis();
        for (int i = 0; i < slots.length; i++) { // double for loop may cause speed issues, we will see that later
            ArrayList<Carrot> list = slots[i].carrots;
            for (int j = list.size() - 1; j >= 0; j--) { 
                if (now - list.get(j).placedAt >= timeout) {
                    list.remove(j);
                    System.out.printf("Carrot in box %d removed%n", i);
                }
            }
        }
    }

    synchronized void eat_carrot(Rabbit r) {
    ArrayList<Carrot> list = slots[r.index].carrots;
    if (!list.isEmpty()) {
        list.remove(0);
        r.points++;
        System.out.printf("%s ate a carrot in box %d%n", r.name, r.index);
    }
}
}













    public static void main(String[] args) { //!MAİN

        //!==================================================================
        Scanner sc = new Scanner(System.in);


        System.out.print("Enter number of rabbits: ");
        int rabbit_count = Integer.parseInt(sc.nextLine());

        System.out.print("Enter number of boxes: ");
        int box_count = Integer.parseInt(sc.nextLine());

        if (rabbit_count < 1 || box_count < 1) {
            System.out.println("Both numbers must be at least 1");
            sc.close();
            return;
        }

        System.out.print("Enter carrot producing rate (X): ");
        int carrot_rate = Integer.parseInt(sc.nextLine());

        System.out.print("Enter carrot timeout (Y): ");
        int carrot_timeout = Integer.parseInt(sc.nextLine());

        System.out.print("Enter sleeping time for rabbits (Z): ");
        int sleep_time = Integer.parseInt(sc.nextLine());
        //!=======================================================================


        Box box = new Box(box_count);
        Rabbit[] rabbits = new Rabbit[rabbit_count];
        for (int i = 0; i < rabbit_count; i++) {
        rabbits[i] = new Rabbit("Rabbit " + (i + 1), box);}

        System.out.println("The game starts");
    
     } 
    }
   
    
