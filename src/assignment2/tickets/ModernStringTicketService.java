package assignment2.tickets;

import java.util.List;
import java.util.StringJoiner;

/**
 * Demonstrates modern Java string-joining facilities:
 * 1. StringJoiner (with prefix, delimiter, and suffix)
 * 2. String.join()
 * 3. String.format() / formatted()
 */
public class ModernStringTicketService implements TicketService {

    @Override
    public String buildTicket(Ticket ticket) {
        return buildWithStringJoiner(ticket);
    }

    /**
     * Builds ticket using StringJoiner with header prefix and footer suffix.
     */
    public String buildWithStringJoiner(Ticket ticket) {
        String header = "========================================\n"
                + "       INDIAN RAILWAYS E-TICKET         \n"
                + "========================================\n";
        String footer = "\n----------------------------------------\n"
                + "WISHING YOU A SAFE AND HAPPY JOURNEY\n"
                + "========================================\n";

        StringJoiner joiner = new StringJoiner("\n", header, footer);
        for (String field : ticket.getFields()) {
            joiner.add(field);
        }
        return joiner.toString();
    }

    /**
     * Builds ticket using String.join().
     */
    public String buildWithStringJoin(Ticket ticket) {
        String header = "========================================\n"
                + "       INDIAN RAILWAYS E-TICKET         \n"
                + "========================================\n";
        String body = String.join("\n", ticket.getFields());
        String footer = "\n----------------------------------------\n"
                + "WISHING YOU A SAFE AND HAPPY JOURNEY\n"
                + "========================================\n";
        return header + body + footer;
    }

    /**
     * Builds ticket using String.format().
     */
    public String buildWithStringFormat(Ticket ticket) {
        StringBuilder fieldsBlock = new StringBuilder();
        for (String field : ticket.getFields()) {
            fieldsBlock.append(String.format("  * %s%n", field));
        }

        return String.format(
                "========================================%n"
                + "       INDIAN RAILWAYS E-TICKET         %n"
                + "========================================%n"
                + "PNR       : %s%n"
                + "TRAIN     : %s - %s%n"
                + "DATE      : %s%n"
                + "DETAILS   :%n%s"
                + "----------------------------------------%n"
                + "WISHING YOU A SAFE AND HAPPY JOURNEY%n"
                + "========================================%n",
                ticket.getPnr(),
                ticket.getTrainNo(),
                ticket.getTrainName(),
                ticket.getJourneyDate(),
                fieldsBlock.toString()
        );
    }

    @Override
    public String buildBatch(List<Ticket> tickets) {
        StringJoiner batchJoiner = new StringJoiner("\n\n");
        for (Ticket t : tickets) {
            batchJoiner.add(buildWithStringJoiner(t));
        }
        return batchJoiner.toString();
    }

    @Override
    public String getTechniqueName() {
        return "Modern String Utilities (StringJoiner / String.join / format)";
    }
}
