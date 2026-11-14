package assignment2.tickets;

import java.util.List;

/**
 * Ticket generator utilizing primitive String concatenation (+) inside loops.
 * Demonstrates quadratic O(n^2) character copying overhead and heavy intermediate object churn
 * due to String immutability.
 */
public class StringConcatTicketService implements TicketService {

    @Override
    public String buildTicket(Ticket ticket) {
        String result = "========================================\n";
        result = result + "       INDIAN RAILWAYS E-TICKET         \n";
        result = result + "========================================\n";
        for (String field : ticket.getFields()) {
            result = result + field + "\n";
        }
        result = result + "----------------------------------------\n";
        result = result + "WISHING YOU A SAFE AND HAPPY JOURNEY\n";
        result = result + "========================================\n";
        return result;
    }

    @Override
    public String buildBatch(List<Ticket> tickets) {
        String master = "";
        for (Ticket t : tickets) {
            master = master + buildTicket(t);
        }
        return master;
    }

    @Override
    public String getTechniqueName() {
        return "String Concatenation (+)";
    }
}
