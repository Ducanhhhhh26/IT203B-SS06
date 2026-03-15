package Exercise.Ex04;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// lớp vé
class Ticket {
    String ticketId;
    String roomName;
    boolean isSold;

    public Ticket(String ticketId, String roomName) {
        this.ticketId = ticketId;
        this.roomName = roomName;
        this.isSold = false;
    }
}

// kho vé của 1 phòng
class TicketPool {
    String roomName;
    List<Ticket> tickets;

    public TicketPool(String roomName, int totalTickets) {
        this.roomName = roomName;
        tickets = new ArrayList<>();

        for (int i = 1; i <= totalTickets; i++) {
            tickets.add(new Ticket(roomName + "-" + i, roomName));
        }
    }

    // bán vé (đồng bộ)
    public synchronized Ticket sellTicket() {
        for (Ticket t : tickets) {
            if (!t.isSold) {
                t.isSold = true;
                return t;
            }
        }
        return null;
    }

    public synchronized int remainingTickets() {
        int count = 0;
        for (Ticket t : tickets) {
            if (!t.isSold) {
                count++;
            }
        }
        return count;
    }
}

// quầy bán vé
class BookingCounter implements Runnable {

    String counterName;
    TicketPool roomA;
    TicketPool roomB;
    int soldCount = 0;

    public BookingCounter(String counterName, TicketPool roomA, TicketPool roomB) {
        this.counterName = counterName;
        this.roomA = roomA;
        this.roomB = roomB;
    }

    public int getSoldCount() {
        return soldCount;
    }

    @Override
    public void run() {

        Random random = new Random();

        while (roomA.remainingTickets() > 0 || roomB.remainingTickets() > 0) {

            Ticket ticket = null;

            if (random.nextBoolean()) {
                ticket = roomA.sellTicket();
                if (ticket == null) {
                    ticket = roomB.sellTicket();
                }
            } else {
                ticket = roomB.sellTicket();
                if (ticket == null) {
                    ticket = roomA.sellTicket();
                }
            }

            if (ticket != null) {
                soldCount++;
                System.out.println(counterName + " bán vé "
                        + ticket.ticketId + " (Phòng " + ticket.roomName + ")");
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println(counterName + " đã bán xong.");
    }
}

public class Bai4 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 10);
        TicketPool roomB = new TicketPool("B", 10);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n===== TỔNG KẾT =====");
        System.out.println("Quầy 1 bán: " + counter1.getSoldCount());
        System.out.println("Quầy 2 bán: " + counter2.getSoldCount());

        System.out.println("Vé còn phòng A: " + roomA.remainingTickets());
        System.out.println("Vé còn phòng B: " + roomB.remainingTickets());
    }
}