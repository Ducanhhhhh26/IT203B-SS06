package Exercise.Ex01;

public class BookingCounter implements Runnable {

    private String name;
    private TicketPool first;
    private TicketPool second;

    public BookingCounter(String name, TicketPool first, TicketPool second) {
        this.name = name;
        this.first = first;
        this.second = second;
    }

    public void sellCombo() {

        synchronized (first) {

            Ticket ticket1 = first.getTicket();

            if (ticket1 == null) {
                System.out.println(name + ": Hết vé phòng " + first.getRoomName());
                return;
            }

            System.out.println(name + ": Đã lấy vé " + ticket1.getId());

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
            }

            synchronized (second) {

                Ticket ticket2 = second.getTicket();

                if (ticket2 == null) {
                    System.out.println(name + ": Không lấy được vé phòng " + second.getRoomName());

                    first.returnTicket(ticket1);
                    return;
                }

                ticket1.setSold(true);
                ticket2.setSold(true);

                System.out.println(name + " bán combo thành công: "
                        + ticket1.getId() + " & " + ticket2.getId());
            }
        }
    }

    @Override
    public void run() {
        while (true) {
            sellCombo();
        }
    }
}