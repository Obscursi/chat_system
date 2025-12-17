package fr.insa.gei.application.databases;
import java.util.ArrayList;
import java.util.List;

import fr.insa.gei.application.network.Discussion;

public class DatabaseDiscussion {

    private List<Discussion> listDiscussions = new ArrayList<Discussion>();

    public DatabaseDiscussion(List<Discussion> listDiscussions) {
        this.listDiscussions = listDiscussions;
    }



    public int getNumberOfDiscussions() {
        if (listDiscussions == null){
            System.err.println("problème, listDiscussion==null"); // à changer
        }
        return listDiscussions.size();
        
    }

    public Discussion getDiscussion(int idOfDiscussion) {
        if (listDiscussions == null || idOfDiscussion < 0) {
            return null;
        }
        return listDiscussions.get(idOfDiscussion);
    }
}
