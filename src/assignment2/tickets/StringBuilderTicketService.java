package assignment2.tickets;

import java.util.List;

/**
 * High-performance, single-threaded ticket generator using mutable StringBuilder.
 * Operates in linear O(n) amortized time with minimal heap object allocations.
 */
public class StringBuilderTicketService implements TicketService {

    @Override
    public String buildTicket(Ticket ticket) {
        StringBuilder sb = new StringBuilder(512);
        sb.append("========================================\n");
        sb.append("       INDIAN RAILWAYS E-TICKET         \n");
        sb.append("========================================\n");
        for (String field : ticket.getFields()) {
            sb.append(field).append('\n');
        }
        sb.append("----------------------------------------\n");
        sb.append("WISHING YOU A SAFE AND HAPPY JOURNEY\n");
        sb.append("========================================\n");
        return sb.toString();
    }

    @Override
    public String buildBatch(List<Ticket> tickets) {
        StringBuilder master = new StringBuilder(tickets.size() * 512);
        for (Ticket t : tickets) {
            master.append(buildTicket(t));
        }
        return master.toString();
    }

    @Override
    public String getTechniqueName() {
        return "StringBuilder (append)";
    }
}
