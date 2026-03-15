package Exercise.Ex03;

import java.util.*;

// Vé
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

// Kho vé của phòng
class TicketPool {

    String roomName;
    List<Ticket> tickets = new ArrayList<>();
    int nextId = 1;

    public TicketPool(String roomName, int totalTickets) {
        this.roomName = roomName;

        for (int i = 0; i < totalTickets; i++) {
            tickets.add(new Ticket(roomName + "-" + nextId++, roomName));
        }
    }

    // bán vé
    public synchronized Ticket sellTicket() {
        for (Ticket t : tickets) {
            if (!t.isSold) {
                t.isSold = true;
                return t;
            }
        }
        return null;
    }

    // thêm vé mới
    public synchronized void addTickets(int count) {
        for (int i = 0; i < count; i++) {
            tickets.add(new Ticket(roomName + "-" + nextId++, roomName));
        }

        System.out.println("Nhà cung cấp thêm " + count + " vé cho phòng " + roomName);
    }

    public synchronized int remainingTickets() {
        int count = 0;
        for (Ticket t : tickets) {
            if (!t.isSold) count++;
        }
        return count;
    }
}

// Quầy bán vé
class BookingCounter implements Runnable {

    String counterName;
    TicketPool roomA;
    TicketPool roomB;
    Random random = new Random();
    int soldCount = 0;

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
                if (ticket == null) ticket = roomB.sellTicket();
            } else {
                ticket = roomB.sellTicket();
                if (ticket == null) ticket = roomA.sellTicket();
            }

            if (ticket != null) {
                soldCount++;
                System.out.println(counterName + " bán vé "
                        + ticket.ticketId + " (Phòng " + ticket.roomName + ")");
            }

            try {
                Thread.sleep(500);
            } catch (Exception e) {}
        }
    }
}

// Nhà cung cấp vé
class TicketSupplier implements Runnable {

    TicketPool roomA;
    TicketPool roomB;
    int supplyCount;
    int interval;
    int rounds;

    public TicketSupplier(TicketPool a, TicketPool b,
                          int supplyCount, int interval, int rounds) {
        this.roomA = a;
        this.roomB = b;
        this.supplyCount = supplyCount;
        this.interval = interval;
        this.rounds = rounds;
    }

    @Override
    public void run() {

        for (int i = 1; i <= rounds; i++) {

            try {
                Thread.sleep(interval);
            } catch (Exception e) {}

            roomA.addTickets(supplyCount);
            roomB.addTickets(supplyCount);

            System.out.println(">>> Đợt cung cấp vé lần " + i + " hoàn tất");
        }

        System.out.println("Nhà cung cấp đã dừng.");
    }
}

// Main
public class Bai3 {

    public static void main(String[] args) {

        TicketPool roomA = new TicketPool("A", 5);
        TicketPool roomB = new TicketPool("B", 5);

        BookingCounter counter1 = new BookingCounter("Quầy 1", roomA, roomB);
        BookingCounter counter2 = new BookingCounter("Quầy 2", roomA, roomB);

        TicketSupplier supplier =
                new TicketSupplier(roomA, roomB, 3, 3000, 5);

        Thread t1 = new Thread(counter1);
        Thread t2 = new Thread(counter2);
        Thread t3 = new Thread(supplier);

        t1.start();
        t2.start();
        t3.start();
    }
}