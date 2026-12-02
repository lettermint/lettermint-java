package co.lettermint;

import co.lettermint.types.CreateInboundRuleRequest;
import co.lettermint.types.InboundRuleListResponse;
import co.lettermint.types.InboundRuleMutationResponse;
import co.lettermint.types.MessageResponse;
import co.lettermint.types.Operations;
import co.lettermint.types.UpdateInboundRuleRequest;

/**
 * The inbound rules of an inbound route. A rule allows, quarantines or rejects the email of a list of
 * senders, each an email address or a domain that also covers its subdomains. Rules are checked in
 * order, and the first rule that matches the From address of a message decides it. Messages that no
 * rule matches follow the route's {@code inbound_unmatched_action}. Needs the team token. Thread-safe.
 */
public final class InboundRules {
    private final Transport transport;

    InboundRules(Transport transport) {
        this.transport = transport;
    }

    /**
     * Lists the inbound rules of a route, in the order they are checked. A route has up to 50 rules,
     * so the list is not paginated.
     *
     * @param routeId the route id
     * @return the response
     */
    public InboundRuleListResponse list(String routeId) {
        return list(routeId, null);
    }

    /**
     * Lists the inbound rules of a route, in the order they are checked. A route has up to 50 rules,
     * so the list is not paginated.
     *
     * @param routeId the route id
     * @param options per-call options, or null
     * @return the response
     */
    public InboundRuleListResponse list(String routeId, RequestOptions options) {
        return transport.call(Operations.LIST_ROUTE_INBOUND_RULES, Transport.call("routes.inboundRules.list").path(routeId).options(options));
    }

    /**
     * Adds an inbound rule to a route. {@code allow} skips the spam threshold, but only for senders that
     * pass DMARC, or aligned DKIM or SPF; {@code quarantine} holds the message; {@code reject} refuses it
     * during SMTP with a 550 reply, and it is not stored or billed. Without a position the rule goes below
     * the other rules. A route can have up to 50 rules and 1,000 senders together. A sender can be in only
     * one rule with the same action; a duplicate throws a {@link co.lettermint.exceptions.ValidationException}.
     *
     * @param routeId the route id
     * @param body the request body
     * @return the response
     */
    public InboundRuleMutationResponse create(String routeId, CreateInboundRuleRequest body) {
        return create(routeId, body, null);
    }

    /**
     * Adds an inbound rule to a route. {@code allow} skips the spam threshold, but only for senders that
     * pass DMARC, or aligned DKIM or SPF; {@code quarantine} holds the message; {@code reject} refuses it
     * during SMTP with a 550 reply, and it is not stored or billed. Without a position the rule goes below
     * the other rules. A route can have up to 50 rules and 1,000 senders together. A sender can be in only
     * one rule with the same action; a duplicate throws a {@link co.lettermint.exceptions.ValidationException}.
     *
     * @param routeId the route id
     * @param body the request body
     * @param options per-call options, or null
     * @return the response
     */
    public InboundRuleMutationResponse create(String routeId, CreateInboundRuleRequest body, RequestOptions options) {
        return transport.call(Operations.CREATE_ROUTE_INBOUND_RULE, Transport.call("routes.inboundRules.create").path(routeId).body(body).options(options));
    }

    /**
     * Changes an inbound rule. Set only the fields to change: {@code senders} replaces the current senders,
     * and a new {@code position} moves the other rules to make room. A sender can be in only one rule with
     * the same action; a duplicate throws a {@link co.lettermint.exceptions.ValidationException}. The change
     * applies to the next inbound message.
     *
     * @param routeId the route id
     * @param ruleId the inbound rule id
     * @param body the request body
     * @return the response
     */
    public InboundRuleMutationResponse update(String routeId, String ruleId, UpdateInboundRuleRequest body) {
        return update(routeId, ruleId, body, null);
    }

    /**
     * Changes an inbound rule. Set only the fields to change: {@code senders} replaces the current senders,
     * and a new {@code position} moves the other rules to make room. A sender can be in only one rule with
     * the same action; a duplicate throws a {@link co.lettermint.exceptions.ValidationException}. The change
     * applies to the next inbound message.
     *
     * @param routeId the route id
     * @param ruleId the inbound rule id
     * @param body the request body
     * @param options per-call options, or null
     * @return the response
     */
    public InboundRuleMutationResponse update(String routeId, String ruleId, UpdateInboundRuleRequest body, RequestOptions options) {
        return transport.call(Operations.UPDATE_ROUTE_INBOUND_RULE, Transport.call("routes.inboundRules.update").path(routeId, ruleId).body(body).options(options));
    }

    /**
     * Deletes an inbound rule. The rules below it move up one position. The change applies to the next
     * inbound message.
     *
     * @param routeId the route id
     * @param ruleId the inbound rule id
     * @return the response
     */
    public MessageResponse delete(String routeId, String ruleId) {
        return delete(routeId, ruleId, null);
    }

    /**
     * Deletes an inbound rule. The rules below it move up one position. The change applies to the next
     * inbound message.
     *
     * @param routeId the route id
     * @param ruleId the inbound rule id
     * @param options per-call options, or null
     * @return the response
     */
    public MessageResponse delete(String routeId, String ruleId, RequestOptions options) {
        return transport.call(Operations.DELETE_ROUTE_INBOUND_RULE, Transport.call("routes.inboundRules.delete").path(routeId, ruleId).options(options));
    }

    @Override
    public String toString() {
        return "InboundRules{}";
    }
}
