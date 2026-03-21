package Server;

import Server.Question;
import Server.ServerFrame;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientHandler {
    private ServerFrame frame;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private List<Question> questions;

    public ClientHandler(ServerFrame frame, Socket socket, List<Question> questions) {
        this.frame = frame;
        this.socket = socket;
        this.questions = questions;
    }

    public void sendQuestionsReceiveAnswers() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();

            in = new ObjectInputStream((socket.getInputStream()));

            for (Question question: questions) {
                out.writeObject("Q: " + question.getQuestion());
                for (int i = 0; i < 4; i++) {
                    out.writeObject((i + 1) + ") " + question.getOptions()[i]);
                    out.flush();
                }
                out.writeObject("Your answer is: ");
                out.flush();

                String answer = (String) in.readObject();
                if(frame.validateAnswers(question, answer)) {
                   // Scoring
                }
            }
        } catch(IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
