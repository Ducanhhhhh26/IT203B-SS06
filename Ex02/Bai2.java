package Exercise.Ex02;

import java.util.*;

class Ticket {
    String ticketId;
    String roomName;
    boolean isSold = false;

    public Ticket(String id, String room) {
        this.ticketId = id;
        this.roomName = room;
    }
}

class TicketPool {

    String roomName;
    List<Ticket> tickets = new ArrayList<>();
    int nextId = 1;

    public TicketPool(String roomName, int initialTickets) {
        this.roomName = roomName;

        for (int i = 0; i < initialTickets; i++) {
            tickets.add(new Ticket(roomName + "-" + nextId++, roomName));
        }
    }

    // bán vé
    public synchronized Ticket sellTicket() {

        while (true) {

            for (Ticket t : tickets) {
                if (!t.isSold) {
                    t.isSold = true;
                    return t;
                }
            }

            // hết vé -> chờ
            try {
                System.out.println(Thread.currentThread().getName()
                        + " đang chờ vé phòng " + roomName);
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    // thêm vé mới
    public synchronized void addTickets(int amount) {

        for (int i = 0; i < amount; i++) {
            tickets.add(new Ticket(roomName + "-" + nextId++, roomName));
        }

        System.out.println("Nhà cung cấp thêm " + amount + " vé phòng " + roomName);

        notifyAll(); // đánh thức các thread đang chờ
    }
}

class BookingCounter implements Runnable {

    String counterName;
    TicketPool roomA;
    TicketPool roomB;
    Random random = new Random();

    public BookingCounter(String name, TicketPool a, TicketPool b) {
        this.counterName = name;
        this.roomA = a;
        this.roomB = b;
    }

    @Override
    public void run() {

        while (true) {

            Ticket ticket;

            if (random.nextBoolean()) {
                ticket = roomA.sellTicket();
            } else {
                ticket = roomB.sellTicket();
            }

            System.out.println(counterName + " bán vé "
                    + ticket.ticketId + " (Phòng " + ticket.roomName + ")");

            try {
                Thread.sleep(500);
            } catch (Exception e) {
            }
        }
    }
}

class TicketSupplier implements Runnable {

    TicketPool roomA;
    TicketPool roomB;
    Random random = new Random();

    public TicketSupplier(TicketPool a, TicketPool b) {
        this.roomA = a;
        this.roomB = b;
    }

    @Override
    public void run() {

        while (true) {

            try {
                Thread.sleep(3000);
            } catch (Exception e) {
            }

            if (random.nextBoolean()) {
                roomA.addTickets(3);
            } else {
                roomB.addTickets(3);
            }
        }
    }
}

public class Bai2 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 2);
        TicketPool roomB = new TicketPool("B", 2);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomA, roomB);

        TicketSupplier supplier = new TicketSupplier(roomA, roomB);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);
        Thread t3 = new Thread(supplier);

        t1.start();
        t2.start();
        t3.start();
    }
}