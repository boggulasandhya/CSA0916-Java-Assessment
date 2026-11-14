package assignment2.tickets;

import java.util.List;

/**
 * Interface defining ticket string formatting contracts.
 */
public interface TicketService {
    /**
     * Builds a single printable ticket string from a Ticket object.
     */
    String buildTicket(Ticket ticket);

    /**
     * Batch formats multiple tickets into a printable string or master manifest.
     */
    String buildBatch(List<Ticket> tickets);

    /**
     * Returns the name of the string-building technique.
     */
    String getTechniqueName();
}
