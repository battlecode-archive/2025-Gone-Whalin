package rushbot;

import battlecode.common.*;
public class CommsTest {
    public static void main(String[] args) {
        Message[] messages = new Message[1];

        messages[0] = new Message((1 << 28) | (1000 << 16) | (3 << 13),1,1);

        Comms.parse_messages(messages);
    }
}
