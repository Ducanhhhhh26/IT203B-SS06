package Exercise.Ex05;

import java.util.ArrayList;
import java.util.List;

public class TicketPool {

    private String roomName;
    private List<Ticket> tickets = new ArrayList<>();

    public TicketPool(String roomName, int capacity) {
        this.roomName = roomName;

        for (int i = 1; i <= capacity; i++) {
            tickets.add(new Ticket(roomName + "-" + String.format("%03d", i)));
        }
    }

    public synchronized Ticket holdTicket(String counterName, boolean isVIP) {

        for (Ticket t : tickets) {

            if (!t.isSold() && !t.isHeld()) {

                t.setHeld(true);
                t.setVIP(isVIP);

                long expiry = System.currentTimeMillis() + 5000;
                t.setHoldExpiryTime(expiry);

                System.out.println(counterName + ": Đã giữ vé " + t.getId()
                        + (isVIP ? " (VIP)" : "")
                        + ". Vui lòng thanh toán trong 5s");

                return t;
            }
        }

        System.out.println(counterName + ": Không còn vé trống trong phòng " + roomName);
        return null;
    }

    public synchronized void sellHeldTicket(String counterName, Ticket ticket) {

        if (ticket == null) return;

        if (ticket.isHeld() && !ticket.isSold()) {

            ticket.setSold(true);
            ticket.setHeld(false);

            System.out.println(counterName + ": Thanh toán thành công vé " + ticket.getId());
        }
    }

    public synchronized void releaseExpiredTickets() {

        long now = System.currentTimeMillis();

        for (Ticket t : tickets) {

            if (t.isHeld() && !t.isSold() && now > t.getHoldExpiryTime()) {

                t.setHeld(false);

                System.out.println("TimeoutManager: Vé "
                        + t.getId()
                        + " hết hạn giữ, đã trả lại kho");
            }
        }
    }

    public String getRoomName() {
        return roomName;
    }
}