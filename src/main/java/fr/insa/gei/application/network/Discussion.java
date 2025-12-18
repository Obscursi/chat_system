package fr.insa.gei.application.network;

import java.util.ArrayList;
import java.util.List;

import fr.insa.gei.application.network.messages.Message;

public class Discussion {

    private static int numberOfDiscussions = 0;

    private final int idOfDiscussion;
    private final List<Message> messages = new ArrayList<Message>();
    private long idOfContact; 

    public Discussion(long idOfContact) {
        numberOfDiscussions++;
        this.idOfDiscussion = numberOfDiscussions;
        this.idOfContact=idOfContact;
    }

    public int getIdOfDiscussion() {
        return idOfDiscussion;
    }

    public long getIdOfContact() {
        return idOfContact;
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
        System.out.println("Discussion #" + idOfDiscussion);

        if (messages.isEmpty()) {
            System.out.println("(Aucun message)");
            return;
        }

        for (Message message : messages) {
            System.out.println(message);
        }
    }

    public int getNumberOfDiscussions(){
        return numberOfDiscussions;
    }
}
