
//! U can access the repo via : https://github.com/okan-can-nazli/SENG315HW.git

import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;


public class c202428405 {

static class Slot {
    ArrayList<Rabbit> rabbits = new ArrayList<>();
    ArrayList<Carrot> carrots = new ArrayList<>();
}

static class Rabbit implements Runnable {
    Box box; // all rabbits are in same box (not slot)
    String name;
    int points;
    int index;

    Rabbit(String name,Box box) {
        this.name = name;
        this.points = 0;
        this.index=0;
        this.box=box;
        box.slots[0].rabbits.add(this); 

    }

    public void run() {
        while (index < box.slots.length-1) {
            try {
                Thread.sleep(box.sleep_time);
            } catch (InterruptedException e) {
                return;
            }
            box.rabbit_jumps(this);
        }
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
    
    int sleep_time; // input
    Slot[] slots;
    Random rnd = new Random();

    Box(int n, int sleep_time) {

        this.sleep_time = sleep_time;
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
            System.out.printf("%s has %d points%n", r.name, r.points);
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
    System.out.printf("%s eats carrot in box %d%n", r.name, r.index);    }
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


        Box box = new Box(box_count, sleep_time);
        Rabbit[] rabbits = new Rabbit[rabbit_count];
        for (int i = 0; i < rabbit_count; i++) {
        rabbits[i] = new Rabbit("Rabbit " + (i + 1), box);}


    //!Create person,remover,rabbit threads

    Thread person_thread = new Thread(() -> {
        while (true) {
            try {
                Thread.sleep(carrot_rate);
            } catch (InterruptedException e) {
                return;
            }
            box.place_carrot();
        }
    });

    Thread remover_thread = new Thread(() -> {
        while (true) {
            try {
                Thread.sleep(10); //! give 10 ms for rabbits move because remove_carrot is synchronized 
            } catch (InterruptedException e) {
                return;
            }
            box.remove_carrot(carrot_timeout);
        }
    });

    Thread[] rabbit_threads = new Thread[rabbit_count];
    for (int i = 0; i < rabbit_count; i++) {
        rabbit_threads[i] = new Thread(rabbits[i]);
    }
        
    System.out.println("The game starts");

    //! Start threads 
    person_thread.start();
    remover_thread.start();
    for (Thread t : rabbit_threads) t.start();

    //! Join Threads
    try {
        for (Thread t : rabbit_threads) t.join();
        person_thread.interrupt();
        remover_thread.interrupt();
        person_thread.join();
        remover_thread.join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }
    
    System.out.println("Game over!");

     }
    }
   
    
