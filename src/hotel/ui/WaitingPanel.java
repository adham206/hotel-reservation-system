package hotel.ui;

import hotel.ds.DoublyLinkedList;
import hotel.model.WaitingRequest;

/** Waiting list screen. The records come from the Queue. */
public class WaitingPanel extends RecordPanel<WaitingRequest> {

    public WaitingPanel(MainFrame frame) {
        super(frame, "Waiting list", "Stored in a Queue. The first guest who joined is the first one served.",
                "Guest or type", "Place", "Guest", "Phone", "Needs", "Check-in", "Nights", "State");
        addButton("Remove", Theme.CARD, request ->
                frame.run("Removed from the waiting list", () -> hotel.removeFromWaitingList(request)));
        buttons.add(new Theme.Button("Serve next guest", Theme.BLUE, () ->
                frame.run("The next guest got a room", hotel::serveNextWaiting)));
    }

    @Override
    protected DoublyLinkedList<WaitingRequest> find(String text) {
        DoublyLinkedList<WaitingRequest> result = new DoublyLinkedList<>();
        for (WaitingRequest w : hotel.getWaiting().display()) {
            if ((w.getCustomer() + " " + w.getType()).toLowerCase().contains(text)) {
                result.addLast(w);
            }
        }
        return result;
    }

    @Override
    protected Object[] row(WaitingRequest w) {
        int place = hotel.getWaiting().display().indexOf(w) + 1;
        String state = w.isExpired() ? "Expired" : hotel.roomFor(w) != null ? "Room ready" : "Waiting";
        return new Object[]{place, w.getCustomer().getName(), w.getCustomer().getPhone(), w.getType(),
            w.getCheckIn(), w.getNights(), state};
    }

    @Override
    protected void edit(WaitingRequest request) {
        frame.message("Remove the request, then add it again from the Reservations screen", Theme.MUTED);
    }
}
