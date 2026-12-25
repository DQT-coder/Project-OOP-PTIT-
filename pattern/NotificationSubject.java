package pattern;

import java.util.ArrayList;
import java.util.List;

public class NotificationSubject {
    private List<NotificationObserver> listObservers;

    public NotificationSubject() {
        this.listObservers = new ArrayList<>();
    }

    public void registerObserver(NotificationObserver o) {
        if (!listObservers.contains(o)) {
            listObservers.add(o);
        }
    }

    public void removeObserver(NotificationObserver o) {
        listObservers.remove(o);
    }

    public void notifyObservers(String message) {
        for (NotificationObserver observer : listObservers) {
            observer.update(message);
        }
    }
}

