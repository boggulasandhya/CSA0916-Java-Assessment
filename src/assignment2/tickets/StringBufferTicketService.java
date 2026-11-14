package assignment2.tickets;

import java.util.List;

/**
 * Thread-safe ticket generator using synchronized StringBuffer.
 * Demonstrates thread synchronization overhead even when used in a single-threaded execution context.
 */
public class StringBufferTicketService implements TicketService {

    @Override
    public String buildTicket(Ticket ticket) {
        StringBuffer sb = new StringBuffer(512);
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
        StringBuffer master = new StringBuffer(tickets.size() * 512);
        for (Ticket t : tickets) {
            master.append(buildTicket(t));
        }
        return master.toString();
    }

    @Override
    public String getTechniqueName() {
        return "StringBuffer (synchronized)";
    }
}
