package fr.insa.gei.application.network;

import fr.insa.gei.application.network.messages.Message;
import java.util.ArrayList;
import java.util.List;

public class Discussion {

    private static int NEXT_ID = 1;

    private final int id;
    private final List<Message> messages = new ArrayList<Message>();

    public Discussion() {
        this.id = NEXT_ID++;
    }

    public int getIdOfDiscussion() {
        return id;
    }

    public List<Message> getMessagesOfDiscussion() {
        return messages;
    }

    /**
     * Ajoute un message à la discussion
     */
    public void addMessage(Message message) {
        if (message != null) {
            messages.add(message);
        }
    }

    /**
     * Supprime un message de la discussion
     */
    public boolean removeMessage(Message message) {
        return messages.remove(message);
    }

    /**
     * Affiche tous les messages de la discussion
     */
    public void displayDiscussion() {
        System.out.println("Discussion #" + id);

        if (messages.isEmpty()) {
            System.out.println("(Aucun message)");
            return;
        }

        for (Message message : messages) {
            System.out.println(message);
        }
    }
}
