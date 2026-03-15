package Exercise.Ex05;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 7);
        TicketPool roomC = new TicketPool("C", 6);

        List<TicketPool> pools = List.of(roomA, roomB, roomC);

        Thread timeoutManager = new Thread(new TimeoutManager(pools));
        timeoutManager.start();

        Thread c1 = new Thread(new BookingCounter("Quầy 1", roomA));
        Thread c2 = new Thread(new BookingCounter("Quầy 2", roomA));
        Thread c3 = new Thread(new BookingCounter("Quầy 3", roomB));
        Thread c4 = new Thread(new BookingCounter("Quầy 4", roomC));
        Thread c5 = new Thread(new BookingCounter("Quầy 5", roomC));

        c1.start();
        c2.start();
        c3.start();
        c4.start();
        c5.start();
    }
}