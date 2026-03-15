package Exercise.Ex05;

import java.util.Random;

public class BookingCounter implements Runnable {

    private String name;
    private TicketPool pool;
    private Random random = new Random();

    public BookingCounter(String name, TicketPool pool) {
        this.name = name;
        this.pool = pool;
    }

    @Override
    public void run() {

        while (true) {

            boolean vip = random.nextBoolean();

            Ticket ticket = pool.holdTicket(name, vip);

            try {
                Thread.sleep(3000); // khách suy nghĩ
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (random.nextBoolean()) {
                pool.sellHeldTicket(name, ticket);
            }

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}