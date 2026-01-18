# Cat-System Axel BOUTIE - Matteo SABBEN  

Hi !!! Welcome in this **wonderful** world, of a chat (cat in french) - system. This student's project is an application that let you communicate with all the people on your network with the same application.  The application is free from any server and works with UDP and TCP protocol. This project is program with java and maven manages all the dependencies. With this README, you'll get a tour of the project, how it works and how to install it.


**Enjoy !!!**


# Features

 - [x] Contact discovery using UDP protocol broadcast
 - [x] Choose of a unique name across the network
 - [x] Change your name when you want
 - [x] Private Message Sending to users of your choice using TCP protocol
 - [x] History of all your message


# Installation

To install this project you can use the following command
```bash 
git clone https://github.com/insa-4ir-chatsystem/chatsystem-2526-sc-boutie-sabben.git
```

# Compile and Execution

These commands will compile and exec your code

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="fr.insa.gei.application.Main"
```

# Testing

If you want to run the test implemented you can do :
```bash
mvn test
```

# Packaging

## Creation of the package

To create the .jar of the project that will be placed under ./target

```bash
mvn clean package
```

## Execution of the package
```bash
java -jar target/projet_chatsystem-1.0-SNAPSHOT.jar
```
# Acknowledgment

There are UML diagrams and the UML report (both in .md and .pdf ) in the repositery 'uml'.

# Project structure

 - `src/`
    - `main/java/fr/insa/gei/application`
      - `databases`
        - `DatabaseContactList.java`
        - `Databasesql.java`
      - `GUI`
        - `chatFrame.java`
        - `MainFrame.java`
        - `popupId.java`
        - `updatableWindows.java`
        - `WindowManager.java`
      - `network`
        - `UdpListenerLauncher.java`
        - `Handler`
          - `GestionMessagesUdp.java`
        - `manager`
          - `TcpManager.java`
          - `ThreadManager.java`
        - `messages`
          - `GenerateMessages.java`
          - `Message.java`
        - `Udp`
          - `UdpListener.java`
          - `UdpSender.java`
      - `People`
        - `User`
          - `User.java`
        - `Contact`
          - `Contact.java`
          - `ContactNotFound.java`
      - `Main.java`
      
 


# Acknowledgment
Big thanks to all the teachers from the GEI department at INSA Toulouse for the creation of this project and for all the helps and documentations that were created. 


# Authors
- Axel BOUTIE
- Matteo SABBEN
