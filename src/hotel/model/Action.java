package hotel.model;

import java.time.LocalTime;

public class Action {

    private final String description;
    private final Runnable undo;
    private final LocalTime time = LocalTime.now();

    public Action(String description, Runnable undo) {
        this.description = description;
        this.undo = undo;
    }

    public void undo() {
        undo.run();
    }

    public String getDescription() {
        return description;
    }

    public String getTime() {
        return String.format("%02d:%02d", time.getHour(), time.getMinute());
    }
}
