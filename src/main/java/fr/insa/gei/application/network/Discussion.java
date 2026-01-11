package fr.insa.gei.application.network;

import java.util.ArrayList;
import java.util.List;

import fr.insa.gei.application.People_Manager.User_Manager.User;
import fr.insa.gei.application.network.messages.Message;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Discussion {

    private static int numberOfDiscussions = 0;

    private final int idOfDiscussion;
    private final List<Message> messages = new ArrayList<Message>();
    private long idOfContact;
    
    private static final Logger LOGGER = LogManager.getLogger(Discussion.class);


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
        LOGGER.info("Discussion #{}", idOfDiscussion);

        if (messages.isEmpty()) {
            LOGGER.info("Aucun message reçu");
            return;
        }

        for (Message message : messages) {
            LOGGER.info(message);
        }
    }

    public int getNumberOfDiscussions(){
        return numberOfDiscussions;
    }
}
