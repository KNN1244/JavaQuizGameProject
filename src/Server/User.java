package Server;

import java.io.Serializable;

public record User(String username, int score) implements Serializable {
}
