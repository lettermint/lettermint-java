package co.lettermint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import co.lettermint.exceptions.ApiException;
import co.lettermint.exceptions.AuthenticationException;
import co.lettermint.exceptions.ConflictException;
import co.lettermint.exceptions.LettermintConfigException;
import co.lettermint.exceptions.NotFoundException;
import co.lettermint.exceptions.PermissionException;
import co.lettermint.exceptions.RateLimitException;
import co.lettermint.exceptions.UnexpectedResponseException;
import co.lettermint.exceptions.ValidationException;
import co.lettermint.types.AnalyticsMetric;
import co.lettermint.types.AnalyticsQuery;
import co.lettermint.types.ApiTokenSource;
import co.lettermint.types.CreateInboundRuleRequest;
import co.lettermint.types.CreateTeamInviteData;
import co.lettermint.types.CreateTeamInviteDataProjectAccess;
import co.lettermint.types.CreateTeamRoleData;
import co.lettermint.types.DeleteTeamRoleQuery;
import co.lettermint.types.DkimMode;
import co.lettermint.types.DkimTransitionPhase;
import co.lettermint.types.DkimTransitionType;
import co.lettermint.types.DnsVerificationScope;
import co.lettermint.types.DomainData;
import co.lettermint.types.DomainMutationResponse;
import co.lettermint.types.CursorPage;
import co.lettermint.types.DomainListData;
import co.lettermint.types.DuplicateTeamRoleData;
import co.lettermint.types.GetStatsQuery;
import co.lettermint.types.InboundMalwareKind;
import co.lettermint.types.InboundRule;
import co.lettermint.types.InboundRuleAction;
import co.lettermint.types.InboundRuleListResponse;
import co.lettermint.types.InboundRuleMutationResponse;
import co.lettermint.types.InboundSenderType;
import co.lettermint.types.InboundUnmatchedAction;
import co.lettermint.types.ListDomainsQuery;
import co.lettermint.types.ListProjectApiTokensQuery;
import co.lettermint.types.ListProjectApiTokensQuerySortItem;
import co.lettermint.types.ListTeamApiTokensQuery;
import co.lettermint.types.ListTeamApiTokensQuerySortItem;
import co.lettermint.types.ListTeamInvitesQuery;
import co.lettermint.types.ListTeamMembersQuery;
import co.lettermint.types.ListWebhookDeliveriesQuery;
import co.lettermint.types.MessageData;
import co.lettermint.types.MessageEventType;
import co.lettermint.types.MessageMalwareData;
import co.lettermint.types.MessageMalwareDetectionData;
import co.lettermint.types.MessageResponse;
import co.lettermint.types.Operations;
import co.lettermint.types.PendingSendMailResponse;
import co.lettermint.types.ProjectApiToken;
import co.lettermint.types.ProjectApiTokenCreatedResponse;
import co.lettermint.types.ProjectAccessScope;
import co.lettermint.types.ProjectData;
import co.lettermint.types.ProjectTrackingDomain;
import co.lettermint.types.ProjectTrackingDomainMutationResponse;
import co.lettermint.types.ProjectTrackingDomainVerificationResponse;
import co.lettermint.types.RbacPermission;
import co.lettermint.types.ReportForwardingRequest;
import co.lettermint.types.RescheduleMessageRequest;
import co.lettermint.types.ResendMessageRequest;
import co.lettermint.types.RetryWebhookDeliveryResponse;
import co.lettermint.types.RouteData;
import co.lettermint.types.RouteMutationResponse;
import co.lettermint.types.RouteType;
import co.lettermint.types.StoreDomainData;
import co.lettermint.types.StoreProjectApiTokenData;
import co.lettermint.types.StoreProjectData;
import co.lettermint.types.StoreRouteData;
import co.lettermint.types.StoreSuppressionData;
import co.lettermint.types.StoreTeamApiTokenData;
import co.lettermint.types.StoreWebhookData;
import co.lettermint.types.SuppressionCreateReason;
import co.lettermint.types.SuppressionCreateScope;
import co.lettermint.types.SuppressionStoreResponse;
import co.lettermint.types.TeamApiToken;
import co.lettermint.types.TeamApiTokenCreatedResponse;
import co.lettermint.types.TeamInviteData;
import co.lettermint.types.TeamRoleData;
import co.lettermint.types.TestWebhookData;
import co.lettermint.types.TestWebhookResponse;
import co.lettermint.types.UpdateDomainProjectsData;
import co.lettermint.types.UpdateInboundRuleRequest;
import co.lettermint.types.UpdateProjectData;
import co.lettermint.types.UpdateProjectTrackingDomainData;
import co.lettermint.types.UpdateRouteData;
import co.lettermint.types.UpdateRouteInboundSettingsData;
import co.lettermint.types.UpdateTeamApiTokenData;
import co.lettermint.types.UpdateTeamData;
import co.lettermint.types.UpdateTeamInviteData;
import co.lettermint.types.UpdateTeamInviteDataProjectAccess;
import co.lettermint.types.UpdateTeamMemberAssignmentData;
import co.lettermint.types.UpdateTeamMemberAssignmentDataProjectAccess;
import co.lettermint.types.UpdateTeamRoleData;
import co.lettermint.types.UpdateWebhookData;
import co.lettermint.types.VerifyReportForwardingRequest;
import co.lettermint.types.WebhookDeliveryData;
import co.lettermint.types.WebhookDeliveryListData;
import co.lettermint.types.WebhookDeliveryStatus;
import co.lettermint.types.WebhookEvent;
import co.lettermint.types.WebhookListData;
import co.lettermint.types.WebhookMutationResponse;
import co.lettermint.types.WebhookScope;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TeamApiTest {
    private FakeServer server;
    private Lettermint client;

    @BeforeEach
    void start() throws Exception {
        server = new FakeServer();
        client = Lettermint.builder().sendingToken(ClientTest.SENDING).teamToken(ClientTest.TEAM).baseUrl(server.baseUrl()).build();
    }

    @AfterEach
    void stop() {
        server.close();
    }

    private static String page(String cursor, String... ids) {
        String data = List.of(ids).stream().map(id -> "{\"id\":\"" + id + "\"}").collect(Collectors.joining(","));
        return "{\"data\":[" + data + "],\"path\":null,\"per_page\":2,\"next_cursor\":" + (cursor == null ? "null" : "\"" + cursor + "\"")
                + ",\"next_page_url\":null,\"prev_cursor\":null,\"prev_page_url\":null}";
    }

    /** Maps a recorded request back to its operation key by matching the path templates. */
    private static String operationKey(FakeServer.Request request) {
        String best = request.method() + " " + request.path();
        int fewest = Integer.MAX_VALUE;
        for (Operations.Operation<?> operation : Operations.ALL.values()) {
            String pattern = "/v1" + operation.path().replaceAll("\\{\\w+}", "[^/]+");
            // Prefer literal segments over placeholders, e.g. /send/batch is not /send/{x}.
            if (operation.method().equals(request.method()) && request.path().matches(pattern) && operation.pathParams().size() < fewest) {
                best = operation.key();
                fewest = operation.pathParams().size();
            }
        }
        return best;
    }

    @SuppressWarnings("deprecation")
    private void rotateToken(String projectId) {
        client.projects().rotateToken(projectId);
    }

    @Test
    void everyOperationIsReachable() {
        server.fallback(request -> {
            String key = operationKey(request);
            if (key.equals("GET /ping") || key.endsWith("/html") || key.endsWith("/text") || key.endsWith("/source")) {
                return FakeServer.Response.text(200, "text/plain", "pong");
            }
            if (key.equals("DELETE /projects/{projectId}/report-forwarding") || key.equals("DELETE /projects/{projectId}/tracking-domain")) {
                return FakeServer.Response.empty(204);
            }
            Operations.Operation<?> operation = Operations.ALL.get(key);
            if (operation != null && operation.pagination() != null) {
                return FakeServer.Response.json(200, page(null, "x"));
            }
            if (key.equals("POST /send/batch")) {
                return FakeServer.Response.json(202, "[]");
            }
            return FakeServer.Response.json(200, "{}");
        });
        EmailMessage email = EmailMessage.create().from("a@b.c").to("d@e.f").subject("s");
        List<Runnable> calls = List.of(
                () -> client.ping(),
                () -> client.analytics(AnalyticsQuery.builder().metrics(List.of(AnalyticsMetric.of("sent"))).build()),
                () -> client.analyticsPages(AnalyticsQuery.builder().metrics(List.of(AnalyticsMetric.of("sent"))).build()).forEach(item -> { }),
                () -> client.blockedFileTypes(),
                () -> client.emails().send(email),
                () -> client.emails().sendBatch(List.of(email)),
                () -> client.domains().list(),
                () -> client.domains().iterate().forEach(item -> { }),
                () -> client.domains().create(StoreDomainData.builder().domain("acme.com").build()),
                () -> client.domains().retrieve("d1"),
                () -> client.domains().delete("d1"),
                () -> client.domains().verifyDnsRecords("d1"),
                () -> client.domains().verifyDnsRecord("d1", "r1"),
                () -> client.domains().updateProjects("d1", new UpdateDomainProjectsData(List.of("p1"))),
                () -> client.domains().startDkimUpgrade("d1"),
                () -> client.domains().cancelDkimUpgrade("d1"),
                () -> client.domains().activateDkimUpgrade("d1"),
                () -> client.domains().rotateDkimKey("d1"),
                () -> client.domains().reactivate("d1"),
                () -> client.messages().list(),
                () -> client.messages().iterate().forEach(item -> { }),
                () -> client.messages().retrieve("m1"),
                () -> client.messages().events("m1"),
                () -> client.messages().iterateEvents("m1").forEach(item -> { }),
                () -> client.messages().source("m1"),
                () -> client.messages().html("m1"),
                () -> client.messages().text("m1"),
                () -> client.messages().reschedule("m1", new RescheduleMessageRequest("2026-10-20T09:00:00Z")),
                () -> client.messages().cancel("m1"),
                () -> client.messages().process("m1"),
                () -> client.messages().resend("m1"),
                () -> client.projects().list(),
                () -> client.projects().iterate().forEach(item -> { }),
                () -> client.projects().create(StoreProjectData.builder().name("Production").build()),
                () -> client.projects().retrieve("p1"),
                () -> client.projects().update("p1", UpdateProjectData.builder().name("Renamed").build()),
                () -> client.projects().delete("p1"),
                () -> rotateToken("p1"),
                () -> client.projects().apiTokens().list("p1"),
                () -> client.projects().apiTokens().iterate("p1").forEach(item -> { }),
                () -> client.projects().apiTokens().create("p1", new StoreProjectApiTokenData("Production", null)),
                () -> client.projects().apiTokens().delete("p1", "t1"),
                () -> client.projects().reportForwarding().retrieve("p1"),
                () -> client.projects().reportForwarding().update("p1", new ReportForwardingRequest("dmarc@acme.com")),
                () -> client.projects().reportForwarding().delete("p1"),
                () -> client.projects().reportForwarding().verify("p1", new VerifyReportForwardingRequest("123456")),
                () -> client.projects().reportForwarding().resendCode("p1"),
                () -> client.projects().trackingDomain().retrieve("p1"),
                () -> client.projects().trackingDomain().update("p1", new UpdateProjectTrackingDomainData("track.acme.com")),
                () -> client.projects().trackingDomain().delete("p1"),
                () -> client.projects().trackingDomain().verify("p1"),
                () -> client.routes().list("p1"),
                () -> client.routes().iterate("p1").forEach(item -> { }),
                () -> client.routes().create("p1", StoreRouteData.builder().name("Inbound").routeType(RouteType.of("inbound")).build()),
                () -> client.routes().retrieve("r1"),
                () -> client.routes().update("r1", UpdateRouteData.builder().name("New").build()),
                () -> client.routes().delete("r1"),
                () -> client.routes().verifyInboundDomain("r1"),
                () -> client.routes().inboundRules().list("r1"),
                () -> client.routes().inboundRules().create("r1", new CreateInboundRuleRequest(InboundRuleAction.REJECT, List.of("spam.example"), null)),
                () -> client.routes().inboundRules().update("r1", "ir1", UpdateInboundRuleRequest.builder().position(1).build()),
                () -> client.routes().inboundRules().delete("r1", "ir1"),
                () -> client.stats().retrieve(GetStatsQuery.builder().from("2026-10-01").to("2026-10-31").build()),
                () -> client.suppressions().list(),
                () -> client.suppressions().iterate().forEach(item -> { }),
                () -> client.suppressions().create(StoreSuppressionData.builder().email("a@b.c")
                        .reason(SuppressionCreateReason.of("manual")).scope(SuppressionCreateScope.of("team")).build()),
                () -> client.suppressions().delete("s1"),
                () -> client.team().retrieve(),
                () -> client.team().update(UpdateTeamData.builder().name("Acme").build()),
                () -> client.team().usage(),
                () -> client.team().roles(),
                () -> client.team().retrieveRole("role1"),
                () -> client.team().createRole(CreateTeamRoleData.builder().name("Support").permissions(List.of(RbacPermission.MEMBERS_READ)).build()),
                () -> client.team().updateRole("role1", UpdateTeamRoleData.builder().name("Support").permissions(List.of()).build()),
                () -> client.team().deleteRole("role1"),
                () -> client.team().duplicateRole("role1", DuplicateTeamRoleData.builder().name("Support 2").build()),
                () -> client.team().apiTokens().list(),
                () -> client.team().apiTokens().iterate().forEach(item -> { }),
                () -> client.team().apiTokens().create(new StoreTeamApiTokenData("CI", List.of("read:projects"), null)),
                () -> client.team().apiTokens().update("t1", UpdateTeamApiTokenData.builder().name("CI").build()),
                () -> client.team().apiTokens().delete("t1"),
                () -> client.team().members().list(),
                () -> client.team().members().iterate().forEach(item -> { }),
                () -> client.team().members().retrieve("u1"),
                () -> client.team().members().remove("u1"),
                () -> client.team().members().updateAssignment("u1", new UpdateTeamMemberAssignmentData("role1",
                        new UpdateTeamMemberAssignmentDataProjectAccess(ProjectAccessScope.of("all"), null))),
                () -> client.team().invites().list(),
                () -> client.team().invites().iterate().forEach(item -> { }),
                () -> client.team().invites().retrieve("i1"),
                () -> client.team().invites().create(new CreateTeamInviteData("a@b.c", "role1",
                        new CreateTeamInviteDataProjectAccess(ProjectAccessScope.of("all"), null))),
                () -> client.team().invites().update("i1", new UpdateTeamInviteData("a@b.c", "role1",
                        new UpdateTeamInviteDataProjectAccess(ProjectAccessScope.of("all"), null))),
                () -> client.team().invites().revoke("i1"),
                () -> client.webhooks().list(),
                () -> client.webhooks().iterate().forEach(item -> { }),
                () -> client.webhooks().create(StoreWebhookData.builder().name("Hook").url("https://acme.com/hook")
                        .events(List.of(WebhookEvent.MESSAGE_DELIVERED)).build()),
                () -> client.webhooks().retrieve("w1"),
                () -> client.webhooks().update("w1", UpdateWebhookData.builder().enabled(false).build()),
                () -> client.webhooks().delete("w1"),
                () -> client.webhooks().test("w1"),
                () -> client.webhooks().test("w1", TestWebhookData.builder().event(WebhookEvent.MESSAGE_DELIVERED).build(), null),
                () -> client.webhooks().regenerateSecret("w1"),
                () -> client.webhooks().deliveries().list("w1"),
                () -> client.webhooks().deliveries().iterate("w1").forEach(item -> { }),
                () -> client.webhooks().deliveries().retrieve("w1", "dl1"),
                () -> client.webhooks().deliveries().retry("w1", "dl1"));
        calls.forEach(Runnable::run);

        Set<String> reached = new TreeSet<>();
        for (FakeServer.Request request : server.requests()) {
            reached.add(operationKey(request));
        }
        assertEquals(new TreeSet<>(Operations.ALL.keySet()), reached);
    }

    @Test
    void teamCallsUseTheBearerToken() {
        client.domains().create(StoreDomainData.builder().domain("acme.com").build());
        assertEquals("POST", server.last().method());
        assertEquals("/v1/domains", server.last().path());
        assertEquals("Bearer " + ClientTest.TEAM, server.last().header("authorization"));
        assertNull(server.last().header("x-lettermint-token"));
        assertEquals("{\"domain\":\"acme.com\"}", server.last().body());
    }

    @Test
    void resendsAMessage() {
        server.fallback(request -> FakeServer.Response.json(202, "{\"message_id\":\"m2\",\"status\":\"pending\"}"));
        PendingSendMailResponse resent = client.messages().resend("m 1");
        assertEquals("POST", server.last().method());
        assertEquals("/v1/messages/m%201/resend", server.last().path());
        assertEquals("Bearer " + ClientTest.TEAM, server.last().header("authorization"));
        assertNull(server.last().header("x-lettermint-token"));
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertNull(server.last().header("idempotency-key"));
        assertEquals("m2", resent.messageId());
        assertEquals("pending", resent.status());

        client.messages().resend("m1", ResendMessageRequest.builder().build());
        assertEquals("{}", server.last().body());

        client.messages().resend("m1", new ResendMessageRequest(List.of("a@b.c", "d@e.f")), SendOptions.idempotencyKey("resend-1"));
        assertEquals("/v1/messages/m1/resend", server.last().path());
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"recipients\":[\"a@b.c\",\"d@e.f\"]}", server.last().body());
        assertEquals("resend-1", server.last().header("idempotency-key"));

        client.messages().resend("m1", null, SendOptions.idempotencyKey("resend-2"));
        assertEquals("", server.last().body());
        assertEquals("resend-2", server.last().header("idempotency-key"));

        int before = server.requests().size();
        assertThrows(LettermintConfigException.class, () -> client.messages().resend(""));
        assertEquals(before, server.requests().size());

        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        sending.messages().resend("m1");
        assertEquals(ClientTest.SENDING, server.last().header("x-lettermint-token"));
        assertNull(server.last().header("authorization"));
    }

    @Test
    void resendMapsGoneToAnApiException() {
        server.enqueue(FakeServer.Response.json(410, "{\"error\":{\"code\":\"MESSAGE_CONTENT_EXPIRED\",\"message\":\"The message content is no longer retained.\"}}"));
        ApiException error = assertThrows(ApiException.class, () -> client.messages().resend("m1"));
        assertEquals(ApiException.class, error.getClass());
        assertEquals(410, error.getStatus());
        assertEquals("MESSAGE_CONTENT_EXPIRED", error.getCode());
        assertEquals("The message content is no longer retained.", error.getMessage());
    }

    @Test
    void messagesExposeTheResentFromMessageId() {
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"m2\",\"resent_from_message_id\":\"m1\"}"));
        MessageData message = client.messages().retrieve("m2");
        assertEquals("m1", message.resentFromMessageId());
    }

    @Test
    void retriesAWebhookDelivery() {
        server.fallback(request -> FakeServer.Response.json(202, "{\"message\":\"Delivery retry queued.\",\"delivery_id\":\"dl 1\"}"));
        RetryWebhookDeliveryResponse retried = client.webhooks().deliveries().retry("w 1", "dl 1");
        assertEquals("POST", server.last().method());
        assertEquals("/v1/webhooks/w%201/deliveries/dl%201/retry", server.last().path());
        assertEquals("Bearer " + ClientTest.TEAM, server.last().header("authorization"));
        assertNull(server.last().header("x-lettermint-token"));
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertNull(server.last().header("idempotency-key"));
        assertEquals("Delivery retry queued.", retried.message());
        assertEquals("dl 1", retried.deliveryId());

        client.webhooks().deliveries().retry("w1", "dl1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertEquals("/v1/webhooks/w1/deliveries/dl1/retry", server.last().path());

        int before = server.requests().size();
        assertThrows(LettermintConfigException.class, () -> client.webhooks().deliveries().retry("", "dl1"));
        assertThrows(LettermintConfigException.class, () -> client.webhooks().deliveries().retry("w1", ".."));
        assertThrows(LettermintConfigException.class, () -> client.webhooks().deliveries().retry("w1", null));
        assertEquals(before, server.requests().size());

        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        assertThrows(LettermintConfigException.class, () -> sending.webhooks().deliveries().retry("w1", "dl1"));
        assertEquals(before, server.requests().size());
    }

    @Test
    void retryingADeliveryMapsErrorsToApiExceptions() {
        server.enqueue(FakeServer.Response.json(409, "{\"error\":{\"code\":\"WEBHOOK_DELIVERY_NOT_RETRYABLE\",\"message\":\"This delivery cannot be retried.\"}}"));
        ConflictException conflict = assertThrows(ConflictException.class, () -> client.webhooks().deliveries().retry("w1", "dl1"));
        assertEquals(409, conflict.getStatus());
        assertEquals("WEBHOOK_DELIVERY_NOT_RETRYABLE", conflict.getCode());
        assertEquals("This delivery cannot be retried.", conflict.getMessage());

        server.enqueue(FakeServer.Response.json(429, "{\"message\":\"Too Many Attempts.\"}").header("Retry-After", "30"));
        RateLimitException limited = assertThrows(RateLimitException.class, () -> client.webhooks().deliveries().retry("w1", "dl1"));
        assertEquals("Too Many Attempts.", limited.getMessage());
        assertNull(limited.getCode());
        assertEquals(Duration.ofSeconds(30), limited.getRetryAfter());

        server.enqueue(FakeServer.Response.json(429, "{\"error\":{\"code\":\"RATE_LIMITED\",\"message\":\"Slow down.\"}}"));
        RateLimitException coded = assertThrows(RateLimitException.class, () -> client.webhooks().deliveries().retry("w1", "dl1"));
        assertEquals("RATE_LIMITED", coded.getCode());
        assertEquals("Slow down.", coded.getMessage());

        server.enqueue(FakeServer.Response.json(401, "{\"message\":\"Unauthenticated.\"}"));
        AuthenticationException unauthenticated = assertThrows(AuthenticationException.class, () -> client.webhooks().deliveries().retry("w1", "dl1"));
        assertEquals("Unauthenticated.", unauthenticated.getMessage());

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.webhooks().deliveries().retry("w1", "dl1"));
    }

    @Test
    void webhookDeliveriesExposeTheNextRetryAt() {
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"dl1\",\"next_retry_at\":\"2026-10-18T12:00:00.000000Z\"}"));
        WebhookDeliveryData scheduled = client.webhooks().deliveries().retrieve("w1", "dl1");
        assertEquals("2026-10-18T12:00:00.000000Z", scheduled.nextRetryAt());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"dl1\",\"next_retry_at\":null}"));
        assertNull(client.webhooks().deliveries().retrieve("w1", "dl1").nextRetryAt());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":[{\"id\":\"dl1\",\"next_retry_at\":\"2026-10-18T12:00:00.000000Z\"},{\"id\":\"dl2\",\"next_retry_at\":null},{\"id\":\"dl3\"}],\"next_cursor\":null}"));
        List<WebhookDeliveryListData> deliveries = client.webhooks().deliveries().list("w1").data();
        assertEquals("2026-10-18T12:00:00.000000Z", deliveries.get(0).nextRetryAt());
        assertNull(deliveries.get(1).nextRetryAt());
        assertNull(deliveries.get(2).nextRetryAt());
    }

    private static final String INVITE = "{\"id\":\"i 1\",\"email\":\"ada@acme.com\",\"role\":{\"id\":\"role1\",\"name\":\"Developer\"},"
            + "\"project_access\":{\"scope\":\"selected\",\"projects\":[{\"id\":\"p1\",\"name\":\"Production\"}]},\"created_at\":\"2026-10-20T09:00:00.000000Z\"}";

    private void assertTeamRequest(String method, String path) {
        assertEquals(method, server.last().method());
        assertEquals(path, server.last().path());
        assertEquals("Bearer " + ClientTest.TEAM, server.last().header("authorization"));
        assertNull(server.last().header("x-lettermint-token"));
        assertNull(server.last().header("idempotency-key"));
    }

    @Test
    void createsAndUpdatesTeamInvites() {
        server.enqueue(FakeServer.Response.json(201, INVITE));
        TeamInviteData created = client.team().invites().create(new CreateTeamInviteData("ada@acme.com", "role1",
                new CreateTeamInviteDataProjectAccess(ProjectAccessScope.of("selected"), List.of("p1"))));
        assertTeamRequest("POST", "/v1/team/invites");
        assertEquals("{\"email\":\"ada@acme.com\",\"role_id\":\"role1\",\"project_access\":{\"scope\":\"selected\",\"project_ids\":[\"p1\"]}}",
                server.last().body());
        assertEquals("i 1", created.id());
        assertEquals("ada@acme.com", created.email());
        assertEquals("role1", created.role().id());
        assertEquals("Developer", created.role().name());
        assertEquals(ProjectAccessScope.of("selected"), created.projectAccess().scope());
        assertEquals("Production", created.projectAccess().projects().get(0).name());
        assertEquals("2026-10-20T09:00:00.000000Z", created.createdAt());

        server.enqueue(FakeServer.Response.json(201, INVITE));
        client.team().invites().create(CreateTeamInviteData.builder().email("ada@acme.com").roleId("role1")
                .projectAccess(CreateTeamInviteDataProjectAccess.builder().scope(ProjectAccessScope.of("all")).build()).build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertEquals("{\"email\":\"ada@acme.com\",\"role_id\":\"role1\",\"project_access\":{\"scope\":\"all\"}}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, INVITE));
        TeamInviteData updated = client.team().invites().update("i 1", new UpdateTeamInviteData("ada@acme.com", "role2",
                new UpdateTeamInviteDataProjectAccess(ProjectAccessScope.of("all"), null)));
        assertTeamRequest("PUT", "/v1/team/invites/i%201");
        assertEquals("{\"email\":\"ada@acme.com\",\"role_id\":\"role2\",\"project_access\":{\"scope\":\"all\"}}", server.last().body());
        assertEquals("i 1", updated.id());
    }

    @Test
    void listsRetrievesAndRevokesTeamInvites() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":[" + INVITE + "],\"path\":null,\"per_page\":2,\"next_cursor\":\"c2\","
                + "\"next_page_url\":null,\"prev_cursor\":null,\"prev_page_url\":null}"));
        CursorPage<TeamInviteData> page = client.team().invites().list(ListTeamInvitesQuery.builder().pageSize(2).pageCursor("c1").build());
        assertTeamRequest("GET", "/v1/team/invites");
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c1", server.last().rawQuery());
        assertEquals("ada@acme.com", page.data().get(0).email());
        assertEquals("c2", page.nextCursor());

        server.enqueue(FakeServer.Response.json(200, page("c2", "i1", "i2")));
        server.enqueue(FakeServer.Response.json(200, page(null, "i3")));
        List<String> ids = client.team().invites().iterate(ListTeamInvitesQuery.builder().pageSize(2).build()).stream().map(TeamInviteData::id).toList();
        assertEquals(List.of("i1", "i2", "i3"), ids);
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c2", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, INVITE));
        TeamInviteData invite = client.team().invites().retrieve("i 1");
        assertTeamRequest("GET", "/v1/team/invites/i%201");
        assertEquals("Developer", invite.role().name());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Invite revoked.\"}"));
        MessageResponse revoked = client.team().invites().revoke("i 1");
        assertTeamRequest("DELETE", "/v1/team/invites/i%201");
        assertEquals("", server.last().body());
        assertEquals("Invite revoked.", revoked.message());
    }

    @Test
    void teamInvitesValidateIdsAndNeedTheTeamToken() {
        UpdateTeamInviteData body = new UpdateTeamInviteData("ada@acme.com", "role1",
                new UpdateTeamInviteDataProjectAccess(ProjectAccessScope.of("all"), null));
        assertThrows(LettermintConfigException.class, () -> client.team().invites().retrieve(""));
        assertThrows(LettermintConfigException.class, () -> client.team().invites().update("..", body));
        assertThrows(LettermintConfigException.class, () -> client.team().invites().revoke(null));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        assertThrows(LettermintConfigException.class, () -> sending.team().invites().list());
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void teamInviteErrorsMapToApiExceptions() {
        CreateTeamInviteData body = new CreateTeamInviteData("ada@acme.com", "owner",
                new CreateTeamInviteDataProjectAccess(ProjectAccessScope.of("all"), null));
        server.enqueue(FakeServer.Response.json(409, "{\"error\":{\"code\":\"owner_protected\",\"message\":\"The Owner role cannot be assigned.\"}}"));
        ConflictException conflict = assertThrows(ConflictException.class, () -> client.team().invites().create(body));
        assertEquals(409, conflict.getStatus());
        assertEquals("owner_protected", conflict.getCode());
        assertEquals("The Owner role cannot be assigned.", conflict.getMessage());

        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The email has already been invited.\",\"errors\":{\"email\":[\"The email has already been invited.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class, () -> client.team().invites().create(body));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("The email has already been invited."), invalid.getErrors().get("email"));

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.team().invites().revoke("i1"));
    }

    private static final String ROLE = "{\"id\":\"role 1\",\"name\":\"Support\",\"description\":\"Answers tickets\",\"system_key\":null,"
            + "\"permissions\":[\"members:read\",\"support:manage\"],\"assignable\":true}";

    @Test
    void retrievesCreatesAndUpdatesTeamRoles() {
        server.enqueue(FakeServer.Response.json(200, ROLE));
        TeamRoleData role = client.team().retrieveRole("role 1");
        assertTeamRequest("GET", "/v1/team/roles/role%201");
        assertEquals("role 1", role.id());
        assertEquals("Support", role.name());
        assertEquals("Answers tickets", role.description());
        assertNull(role.systemKey());
        assertEquals(List.of(RbacPermission.MEMBERS_READ, RbacPermission.SUPPORT_MANAGE), role.permissions());
        assertTrue(role.assignable());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"role1\",\"name\":\"Admin\",\"description\":null,\"system_key\":\"admin\",\"permissions\":[],\"assignable\":true}"));
        assertNull(client.team().retrieveRole("role1").description());
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"role1\",\"name\":\"Admin\"}"));
        assertNull(client.team().retrieveRole("role1").description());

        server.enqueue(FakeServer.Response.json(201, ROLE));
        TeamRoleData created = client.team().createRole(CreateTeamRoleData.builder().name("Support").description("Answers tickets")
                .permissions(List.of(RbacPermission.MEMBERS_READ, RbacPermission.SUPPORT_MANAGE)).build());
        assertTeamRequest("POST", "/v1/team/roles");
        assertEquals("{\"name\":\"Support\",\"description\":\"Answers tickets\",\"permissions\":[\"members:read\",\"support:manage\"]}", server.last().body());
        assertEquals("Answers tickets", created.description());

        server.enqueue(FakeServer.Response.json(201, ROLE));
        client.team().createRole(CreateTeamRoleData.builder().name("Support").permissions(List.of(RbacPermission.MEMBERS_READ)).build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertEquals("{\"name\":\"Support\",\"permissions\":[\"members:read\"]}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, ROLE));
        TeamRoleData updated = client.team().updateRole("role 1", UpdateTeamRoleData.builder().name("Support").description(null)
                .permissions(List.of(RbacPermission.MEMBERS_READ)).build());
        assertTeamRequest("PUT", "/v1/team/roles/role%201");
        assertEquals("{\"name\":\"Support\",\"description\":null,\"permissions\":[\"members:read\"]}", server.last().body());
        assertEquals("Support", updated.name());
    }

    @Test
    void deletesAndDuplicatesTeamRoles() {
        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Role deleted.\"}"));
        MessageResponse deleted = client.team().deleteRole("role 1");
        assertTeamRequest("DELETE", "/v1/team/roles/role%201");
        assertNull(server.last().rawQuery());
        assertEquals("", server.last().body());
        assertEquals("Role deleted.", deleted.message());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Role deleted.\"}"));
        client.team().deleteRole("role1", DeleteTeamRoleQuery.builder().build());
        assertNull(server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Role deleted.\"}"));
        client.team().deleteRole("role1", new DeleteTeamRoleQuery("role2"), RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/team/roles/role1");
        assertEquals("replacement_role_id=role2", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(201, ROLE));
        TeamRoleData copy = client.team().duplicateRole("role 1", DuplicateTeamRoleData.builder().name("Support 2").build());
        assertTeamRequest("POST", "/v1/team/roles/role%201/duplicate");
        assertEquals("{\"name\":\"Support 2\"}", server.last().body());
        assertEquals("Answers tickets", copy.description());

        server.enqueue(FakeServer.Response.json(201, ROLE));
        client.team().duplicateRole("role1", DuplicateTeamRoleData.builder().name("Support 2").description("Copy").build());
        assertEquals("{\"name\":\"Support 2\",\"description\":\"Copy\"}", server.last().body());
    }

    @Test
    void teamRolesValidateIdsAndNeedTheTeamToken() {
        UpdateTeamRoleData body = UpdateTeamRoleData.builder().name("Support").permissions(List.of()).build();
        assertThrows(LettermintConfigException.class, () -> client.team().retrieveRole(""));
        assertThrows(LettermintConfigException.class, () -> client.team().updateRole("..", body));
        assertThrows(LettermintConfigException.class, () -> client.team().deleteRole(null));
        assertThrows(LettermintConfigException.class, () -> client.team().duplicateRole("", DuplicateTeamRoleData.builder().name("Copy").build()));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        assertThrows(LettermintConfigException.class, () -> sending.team().retrieveRole("role1"));
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void teamRoleErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(409, "{\"error\":{\"code\":\"built_in_role_immutable\",\"message\":\"Built-in roles cannot be changed.\"}}"));
        ConflictException conflict = assertThrows(ConflictException.class,
                () -> client.team().updateRole("admin", UpdateTeamRoleData.builder().name("Admin").permissions(List.of()).build()));
        assertEquals(409, conflict.getStatus());
        assertEquals("built_in_role_immutable", conflict.getCode());
        assertEquals("Built-in roles cannot be changed.", conflict.getMessage());

        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"Choose a replacement role.\",\"errors\":{\"replacement_role_id\":[\"Choose a replacement role.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class, () -> client.team().deleteRole("role1"));
        assertEquals(List.of("Choose a replacement role."), invalid.getErrors().get("replacement_role_id"));
    }

    @Test
    void removesATeamMember() {
        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Member removed.\"}"));
        MessageResponse removed = client.team().members().remove("u 1");
        assertTeamRequest("DELETE", "/v1/team/members/u%201");
        assertEquals("", server.last().body());
        assertEquals("Member removed.", removed.message());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Member removed.\"}"));
        client.team().members().remove("u1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/team/members/u1");

        server.enqueue(FakeServer.Response.json(409, "{\"error\":{\"code\":\"owner_protected\",\"message\":\"The Owner cannot be removed.\"}}"));
        ConflictException conflict = assertThrows(ConflictException.class, () -> client.team().members().remove("owner"));
        assertEquals(409, conflict.getStatus());
        assertEquals("owner_protected", conflict.getCode());
        assertEquals("The Owner cannot be removed.", conflict.getMessage());

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.team().members().remove("u2"));

        int before = server.requests().size();
        assertThrows(LettermintConfigException.class, () -> client.team().members().remove(""));
        assertThrows(LettermintConfigException.class, () -> client.team().members().remove(".."));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        assertThrows(LettermintConfigException.class, () -> sending.team().members().remove("u1"));
        assertEquals(before, server.requests().size());
    }

    @Test
    void filtersTeamMembersByProject() {
        server.enqueue(FakeServer.Response.json(200, page(null, "u1")));
        client.team().members().list(ListTeamMembersQuery.builder().filterProjectId("p1").build());
        assertTeamRequest("GET", "/v1/team/members");
        assertEquals("filter%5Bproject_id%5D=p1", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, page("c2", "u1")));
        server.enqueue(FakeServer.Response.json(200, page(null, "u2")));
        client.team().members().iterate(ListTeamMembersQuery.builder().pageSize(1).filterProjectId("p1").build()).forEach(item -> { });
        assertEquals("page%5Bsize%5D=1&page%5Bcursor%5D=c2&filter%5Bproject_id%5D=p1", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, page(null)));
        assertTrue(client.team().members().list().data().isEmpty());
        assertNull(server.last().rawQuery());
    }

    private static final String PROJECT_TOKEN = "{\"id\":\"t 1\",\"project_id\":\"p 1\",\"name\":\"Production\",\"short_token\":false,"
            + "\"created_via\":\"api\",\"allowed_ips\":[],\"last_used_at\":null,\"created_at\":\"2026-10-20T09:00:00.000000Z\"}";

    @Test
    void createsProjectApiTokens() {
        server.enqueue(FakeServer.Response.json(201, "{\"data\":{\"id\":\"t 1\",\"project_id\":\"p 1\",\"name\":\"Production\","
                + "\"short_token\":false,\"created_via\":\"api\",\"allowed_ips\":[],\"last_used_at\":null,\"created_at\":\"2026-10-20T09:00:00.000000Z\","
                + "\"token\":\"lm_secret\"},\"smtp\":{\"host\":\"smtp.lettermint.co\",\"ports\":[465,587],\"username\":\"lettermint\"},"
                + "\"message\":\"Token created.\"}"));
        ProjectApiTokenCreatedResponse created = client.projects().apiTokens().create("p 1", new StoreProjectApiTokenData("Production", null));
        assertTeamRequest("POST", "/v1/projects/p%201/api-tokens");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"name\":\"Production\"}", server.last().body());
        assertEquals("t 1", created.data().id());
        assertEquals("p 1", created.data().projectId());
        assertEquals("lm_secret", created.data().token());
        assertEquals(ApiTokenSource.API, created.data().createdVia());
        assertEquals("smtp.lettermint.co", created.smtp().host());
        assertEquals(List.of(465L, 587L), created.smtp().ports());
        assertEquals("lettermint", created.smtp().username());
        assertEquals("Token created.", created.message());
        assertTrue(created.data().toString().contains("token=[redacted]"));
        assertFalse(created.toString().contains("lm_secret"));

        server.enqueue(FakeServer.Response.json(201, "{\"data\":{\"id\":\"t2\",\"token\":\"lm_short\"},\"smtp\":null,\"message\":\"Token created.\"}"));
        ProjectApiTokenCreatedResponse shortToken = client.projects().apiTokens().create("p1",
                StoreProjectApiTokenData.builder().name("Printer").shortToken(true).build(), RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/projects/p1/api-tokens");
        assertEquals("{\"name\":\"Printer\",\"short_token\":true}", server.last().body());
        assertNull(shortToken.smtp());
    }

    @Test
    void listsAndDeletesProjectApiTokens() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":[" + PROJECT_TOKEN + "],\"path\":null,\"per_page\":2,\"next_cursor\":\"c2\","
                + "\"next_page_url\":null,\"prev_cursor\":null,\"prev_page_url\":null}"));
        CursorPage<ProjectApiToken> page = client.projects().apiTokens().list("p 1", ListProjectApiTokensQuery.builder().pageSize(2).pageCursor("c1")
                .sort(List.of(ListProjectApiTokensQuerySortItem.NAME)).build());
        assertTeamRequest("GET", "/v1/projects/p%201/api-tokens");
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c1&sort=name", server.last().rawQuery());
        ProjectApiToken token = page.data().get(0);
        assertEquals("t 1", token.id());
        assertEquals("Production", token.name());
        assertFalse(token.shortToken());
        assertEquals(List.of(), token.allowedIps());
        assertNull(token.lastUsedAt());
        assertEquals("c2", page.nextCursor());

        server.enqueue(FakeServer.Response.json(200, page(null)));
        assertTrue(client.projects().apiTokens().list("p1").data().isEmpty());
        assertNull(server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, page("c2", "t1", "t2")));
        server.enqueue(FakeServer.Response.json(200, page(null, "t3")));
        List<String> ids = client.projects().apiTokens().iterate("p1", ListProjectApiTokensQuery.builder().pageSize(2).build()).stream()
                .map(ProjectApiToken::id).toList();
        assertEquals(List.of("t1", "t2", "t3"), ids);
        assertTeamRequest("GET", "/v1/projects/p1/api-tokens");
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c2", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Token deleted.\"}"));
        MessageResponse deleted = client.projects().apiTokens().delete("p 1", "t 1");
        assertTeamRequest("DELETE", "/v1/projects/p%201/api-tokens/t%201");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Token deleted.", deleted.message());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Token deleted.\"}"));
        client.projects().apiTokens().delete("p1", "t1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/projects/p1/api-tokens/t1");
    }

    @Test
    void projectApiTokensValidateIdsAndNeedTheTeamToken() {
        StoreProjectApiTokenData body = new StoreProjectApiTokenData("Production", null);
        assertThrows(LettermintConfigException.class, () -> client.projects().apiTokens().list(""));
        assertThrows(LettermintConfigException.class, () -> client.projects().apiTokens().create("..", body));
        assertThrows(LettermintConfigException.class, () -> client.projects().apiTokens().delete(null, "t1"));
        assertThrows(LettermintConfigException.class, () -> client.projects().apiTokens().delete("p1", ""));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.projects().apiTokens().create("p1", body));
        assertTrue(missing.getMessage().startsWith("projects.apiTokens.create needs teamToken"), missing.getMessage());
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void projectApiTokenErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The name field is required.\",\"errors\":{\"name\":[\"The name field is required.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class,
                () -> client.projects().apiTokens().create("p1", StoreProjectApiTokenData.builder().build()));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("The name field is required."), invalid.getErrors().get("name"));

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.projects().apiTokens().delete("p1", "t1"));
    }

    private static final String TEAM_TOKEN = "{\"id\":\"t 1\",\"name\":\"Terraform\",\"abilities\":[\"read:projects\",\"write:projects\"],"
            + "\"allowed_ips\":[\"203.0.113.0/24\"],\"created_via\":\"api\",\"expires_at\":\"2027-01-01T00:00:00.000000Z\",\"last_used_at\":null,"
            + "\"created_at\":\"2026-10-20T09:00:00.000000Z\"}";

    @Test
    void createsTeamApiTokens() {
        server.enqueue(FakeServer.Response.json(201, "{\"data\":" + TEAM_TOKEN.replace("}", ",\"token\":\"lm_team_secret\"}")
                + ",\"message\":\"Token created.\"}"));
        TeamApiTokenCreatedResponse created = client.team().apiTokens().create(StoreTeamApiTokenData.builder().name("Terraform")
                .abilities(List.of("read:projects", "write:projects")).expiresAt("2027-01-01T00:00:00Z").build());
        assertTeamRequest("POST", "/v1/team/api-tokens");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"name\":\"Terraform\",\"abilities\":[\"read:projects\",\"write:projects\"],\"expires_at\":\"2027-01-01T00:00:00Z\"}",
                server.last().body());
        assertEquals("t 1", created.data().id());
        assertEquals("lm_team_secret", created.data().token());
        assertEquals(List.of("read:projects", "write:projects"), created.data().abilities());
        assertEquals(List.of("203.0.113.0/24"), created.data().allowedIps());
        assertEquals(ApiTokenSource.API, created.data().createdVia());
        assertEquals("2027-01-01T00:00:00.000000Z", created.data().expiresAt());
        assertEquals("Token created.", created.message());
        assertTrue(created.data().toString().contains("token=[redacted]"));
        assertFalse(created.toString().contains("lm_team_secret"));

        server.enqueue(FakeServer.Response.json(201, "{\"data\":{\"id\":\"t2\",\"token\":\"lm_team_x\"},\"message\":\"Token created.\"}"));
        client.team().apiTokens().create(StoreTeamApiTokenData.builder().name("CI").abilities(List.of("*")).build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertEquals("{\"name\":\"CI\",\"abilities\":[\"*\"]}", server.last().body());

        server.enqueue(FakeServer.Response.json(201, "{\"data\":{\"id\":\"t3\",\"token\":\"lm_team_y\"},\"message\":\"Token created.\"}"));
        client.team().apiTokens().create(StoreTeamApiTokenData.builder().name("CI").abilities(List.of()).expiresAt(null).build());
        assertEquals("{\"name\":\"CI\",\"abilities\":[],\"expires_at\":null}", server.last().body());
    }

    @Test
    void listsAndDeletesTeamApiTokens() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":[" + TEAM_TOKEN + "],\"path\":null,\"per_page\":2,\"next_cursor\":\"c2\","
                + "\"next_page_url\":null,\"prev_cursor\":null,\"prev_page_url\":null}"));
        CursorPage<TeamApiToken> page = client.team().apiTokens().list(ListTeamApiTokensQuery.builder().pageSize(2).pageCursor("c1")
                .sort(List.of(ListTeamApiTokensQuerySortItem.CREATED_AT_DESC)).build());
        assertTeamRequest("GET", "/v1/team/api-tokens");
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c1&sort=-created_at", server.last().rawQuery());
        TeamApiToken token = page.data().get(0);
        assertEquals("Terraform", token.name());
        assertEquals(List.of("read:projects", "write:projects"), token.abilities());
        assertEquals("2027-01-01T00:00:00.000000Z", token.expiresAt());
        assertNull(token.lastUsedAt());
        assertEquals("c2", page.nextCursor());

        server.enqueue(FakeServer.Response.json(200, page(null)));
        assertTrue(client.team().apiTokens().list().data().isEmpty());
        assertNull(server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, page("c2", "t1", "t2")));
        server.enqueue(FakeServer.Response.json(200, page(null, "t3")));
        List<String> ids = client.team().apiTokens().iterate(ListTeamApiTokensQuery.builder().pageSize(2).build()).stream()
                .map(TeamApiToken::id).toList();
        assertEquals(List.of("t1", "t2", "t3"), ids);
        assertTeamRequest("GET", "/v1/team/api-tokens");
        assertEquals("page%5Bsize%5D=2&page%5Bcursor%5D=c2", server.last().rawQuery());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Token deleted.\"}"));
        MessageResponse deleted = client.team().apiTokens().delete("t 1");
        assertTeamRequest("DELETE", "/v1/team/api-tokens/t%201");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Token deleted.", deleted.message());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Token deleted.\"}"));
        client.team().apiTokens().delete("t1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/team/api-tokens/t1");
    }

    @Test
    void teamApiTokensValidateIdsAndNeedTheTeamToken() {
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().delete(""));
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().delete(".."));
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().delete(null));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.team().apiTokens().list());
        assertTrue(missing.getMessage().startsWith("team.apiTokens.list needs teamToken"), missing.getMessage());
        assertThrows(LettermintConfigException.class,
                () -> sending.team().apiTokens().create(new StoreTeamApiTokenData("CI", List.of("read:projects"), null)));
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void teamApiTokenErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The token can't have abilities you don't have.\","
                + "\"errors\":{\"abilities\":[\"The token can't have abilities you don't have.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class,
                () -> client.team().apiTokens().create(new StoreTeamApiTokenData("CI", List.of("write:team"), null)));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("The token can't have abilities you don't have."), invalid.getErrors().get("abilities"));

        server.enqueue(FakeServer.Response.json(403, "{\"error\":{\"code\":\"forbidden\",\"message\":\"This action is unauthorized.\"}}"));
        PermissionException forbidden = assertThrows(PermissionException.class, () -> client.team().apiTokens().delete("t1"));
        assertEquals(403, forbidden.getStatus());
        assertEquals("This action is unauthorized.", forbidden.getMessage());

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.team().apiTokens().delete("t1"));
    }

    @Test
    void updatesTeamApiTokens() {
        server.enqueue(FakeServer.Response.json(200, TEAM_TOKEN));
        TeamApiToken updated = client.team().apiTokens().update("t 1", UpdateTeamApiTokenData.builder().name("Terraform")
                .abilities(List.of("read:projects", "write:projects")).build());
        assertTeamRequest("PUT", "/v1/team/api-tokens/t%201");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"name\":\"Terraform\",\"abilities\":[\"read:projects\",\"write:projects\"]}", server.last().body());
        assertEquals("t 1", updated.id());
        assertEquals("Terraform", updated.name());
        assertEquals(List.of("read:projects", "write:projects"), updated.abilities());
        assertEquals(List.of("203.0.113.0/24"), updated.allowedIps());
        assertEquals(ApiTokenSource.API, updated.createdVia());
        assertEquals("2027-01-01T00:00:00.000000Z", updated.expiresAt());

        server.enqueue(FakeServer.Response.json(200, TEAM_TOKEN));
        client.team().apiTokens().update("t1", UpdateTeamApiTokenData.builder().name("Renamed").build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("PUT", "/v1/team/api-tokens/t1");
        assertEquals("{\"name\":\"Renamed\"}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, TEAM_TOKEN));
        client.team().apiTokens().update("t1", new UpdateTeamApiTokenData(null, List.of("read:domains")));
        assertEquals("{\"abilities\":[\"read:domains\"]}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, TEAM_TOKEN));
        client.team().apiTokens().update("t1", UpdateTeamApiTokenData.builder().build());
        assertEquals("{}", server.last().body());
    }

    @Test
    void teamApiTokenUpdatesValidateIdsAndNeedTheTeamToken() {
        UpdateTeamApiTokenData body = UpdateTeamApiTokenData.builder().name("CI").build();
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().update("", body));
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().update("..", body));
        assertThrows(LettermintConfigException.class, () -> client.team().apiTokens().update(null, body));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.team().apiTokens().update("t1", body));
        assertTrue(missing.getMessage().startsWith("team.apiTokens.update needs teamToken"), missing.getMessage());
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void teamApiTokenUpdateErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The token can't have abilities you don't have.\","
                + "\"errors\":{\"abilities\":[\"The token can't have abilities you don't have.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class,
                () -> client.team().apiTokens().update("t1", new UpdateTeamApiTokenData(null, List.of("write:team"))));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("The token can't have abilities you don't have."), invalid.getErrors().get("abilities"));

        server.enqueue(FakeServer.Response.json(403, "{\"error\":{\"code\":\"TOKEN_EXCEEDS_REQUESTER\",\"message\":\"This action is unauthorized.\"}}"));
        PermissionException forbidden = assertThrows(PermissionException.class,
                () -> client.team().apiTokens().update("t1", UpdateTeamApiTokenData.builder().name("CI").build()));
        assertEquals(403, forbidden.getStatus());
        assertEquals("TOKEN_EXCEEDS_REQUESTER", forbidden.getCode());

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.team().apiTokens().update("t1", UpdateTeamApiTokenData.builder().name("CI").build()));
    }

    @Test
    void suppressesWholeDomains() {
        server.enqueue(FakeServer.Response.json(201, "{\"message\":\"Suppressed.\",\"data\":{\"created\":[\"acme.com\"],\"skipped\":[]}}"));
        SuppressionStoreResponse suppressed = client.suppressions().create(StoreSuppressionData.builder().domains(List.of("acme.com", "example.com"))
                .reason(SuppressionCreateReason.of("manual")).scope(SuppressionCreateScope.of("team")).build());
        assertTeamRequest("POST", "/v1/suppressions");
        assertEquals("{\"reason\":\"manual\",\"scope\":\"team\",\"domains\":[\"acme.com\",\"example.com\"]}", server.last().body());
        assertEquals(List.of("acme.com"), suppressed.data().created());

        server.enqueue(FakeServer.Response.json(201, "{\"message\":\"Suppressed.\",\"data\":{\"created\":[\"acme.com\"],\"skipped\":[]}}"));
        client.suppressions().create(StoreSuppressionData.builder().domain("acme.com")
                .reason(SuppressionCreateReason.of("hard_bounce")).scope(SuppressionCreateScope.of("team")).build());
        assertEquals("{\"reason\":\"hard_bounce\",\"scope\":\"team\",\"domain\":\"acme.com\"}", server.last().body());
    }

    @Test
    void domainsCanBeOpenedToEveryProject() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":{\"id\":\"d1\",\"projects\":[]},\"message\":\"Domain updated.\"}"));
        client.domains().updateProjects("d1", new UpdateDomainProjectsData(List.of()));
        assertTeamRequest("PUT", "/v1/domains/d1/projects");
        assertEquals("{\"project_ids\":[]}", server.last().body());
    }

    @Test
    void messagesAndDeliveriesExposeTheirRetention() {
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"m1\",\"retained_until\":\"2026-12-26T09:00:00.000000Z\"}"));
        assertEquals("2026-12-26T09:00:00.000000Z", client.messages().retrieve("m1").retainedUntil());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"m1\"}"));
        assertNull(client.messages().retrieve("m1").retainedUntil());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"dl1\",\"payload_retained\":false}"));
        assertEquals(Boolean.FALSE, client.webhooks().deliveries().retrieve("w1", "dl1").payloadRetained());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"dl1\"}"));
        assertNull(client.webhooks().deliveries().retrieve("w1", "dl1").payloadRetained());
    }

    private static final String INBOUND_ROUTE = "{\"data\":{\"id\":\"r1\",\"name\":\"Support\",\"route_type\":\"inbound\","
            + "\"inbound_spam_threshold\":5,\"inbound_unmatched_action\":\"reject\",\"inbound_quarantine_malware\":false},"
            + "\"message\":\"Route saved.\"}";

    @Test
    void routesSendTheMalwareQuarantineAndUnmatchedAction() {
        server.enqueue(FakeServer.Response.json(201, INBOUND_ROUTE));
        RouteMutationResponse created = client.routes().create("p1", StoreRouteData.builder().name("Support").routeType(RouteType.INBOUND)
                .inboundQuarantineMalware(false).inboundUnmatchedAction(InboundUnmatchedAction.REJECT).build());
        assertTeamRequest("POST", "/v1/projects/p1/routes");
        assertEquals("{\"name\":\"Support\",\"route_type\":\"inbound\",\"inbound_unmatched_action\":\"reject\","
                + "\"inbound_quarantine_malware\":false}", server.last().body());
        assertEquals(InboundUnmatchedAction.REJECT, created.data().inboundUnmatchedAction());
        assertEquals(Boolean.FALSE, created.data().inboundQuarantineMalware());

        server.enqueue(FakeServer.Response.json(200, INBOUND_ROUTE));
        client.routes().update("r1", UpdateRouteData.builder().inboundQuarantineMalware(true)
                .inboundUnmatchedAction(InboundUnmatchedAction.QUARANTINE).build());
        assertTeamRequest("PUT", "/v1/routes/r1");
        assertEquals("{\"inbound_unmatched_action\":\"quarantine\",\"inbound_quarantine_malware\":true}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, INBOUND_ROUTE));
        client.routes().update("r1", UpdateRouteData.builder().inboundSettings(UpdateRouteInboundSettingsData.builder()
                .inboundUnmatchedAction(InboundUnmatchedAction.SPAM_FILTER).inboundQuarantineMalware(false).build()).build());
        assertEquals("{\"inbound_settings\":{\"inbound_unmatched_action\":\"spam_filter\",\"inbound_quarantine_malware\":false}}",
                server.last().body());

        server.enqueue(FakeServer.Response.json(201, INBOUND_ROUTE));
        client.routes().create("p1", StoreRouteData.builder().name("Support").routeType(RouteType.INBOUND)
                .inboundSettings(UpdateRouteInboundSettingsData.builder().inboundQuarantineMalware(true).build()).build());
        assertEquals("{\"name\":\"Support\",\"route_type\":\"inbound\",\"inbound_settings\":{\"inbound_quarantine_malware\":true}}",
                server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"r1\",\"inbound_unmatched_action\":\"bounce\"}"));
        RouteData route = client.routes().retrieve("r1");
        assertEquals("bounce", route.inboundUnmatchedAction().value());
        assertNull(route.inboundQuarantineMalware());
    }

    @Test
    void messagesExposeTheMalwareFound() {
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"m1\",\"type\":\"inbound\",\"malware\":{"
                + "\"signatures\":[\"Win.Trojan.Agent-123\",\"Eicar-Signature\"],\"detections\":["
                + "{\"signature\":\"Win.Trojan.Agent-123\",\"kind\":\"trojan\",\"platform\":\"win\",\"family\":\"Agent\"},"
                + "{\"signature\":\"Eicar-Signature\",\"kind\":\"test\",\"platform\":null,\"family\":null}]}}"));
        MessageMalwareData malware = client.messages().retrieve("m1").malware();
        assertEquals(List.of("Win.Trojan.Agent-123", "Eicar-Signature"), malware.signatures());
        MessageMalwareDetectionData trojan = malware.detections().get(0);
        assertEquals("Win.Trojan.Agent-123", trojan.signature());
        assertEquals(InboundMalwareKind.TROJAN, trojan.kind());
        assertEquals("win", trojan.platform());
        assertEquals("Agent", trojan.family());
        assertEquals(InboundMalwareKind.TEST, malware.detections().get(1).kind());
        assertNull(malware.detections().get(1).platform());
        assertNull(malware.detections().get(1).family());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"m1\"}"));
        assertNull(client.messages().retrieve("m1").malware());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":[{\"id\":\"e1\",\"event\":\"inbound_malware_detected\"}],"
                + "\"path\":null,\"per_page\":30,\"next_cursor\":null,\"next_page_url\":null,\"prev_cursor\":null,\"prev_page_url\":null}"));
        assertEquals(MessageEventType.INBOUND_MALWARE_DETECTED, client.messages().events("m1").data().get(0).event());
    }

    @Test
    void statsExposeTheComplaintRate() {
        GetStatsQuery query = GetStatsQuery.builder().from("2026-11-01").to("2026-11-30").build();
        server.enqueue(FakeServer.Response.json(200, "{\"from\":\"2026-11-01\",\"to\":\"2026-11-30\",\"totals\":{\"sent\":1000,"
                + "\"delivered\":990,\"spam_complaints\":2,\"complaint_rate\":0.002},\"daily\":[]}"));
        assertEquals(0.002, client.stats().retrieve(query).totals().complaintRate());

        server.enqueue(FakeServer.Response.json(200, "{\"totals\":{\"sent\":0,\"complaint_rate\":null},\"daily\":[]}"));
        assertNull(client.stats().retrieve(query).totals().complaintRate());

        server.enqueue(FakeServer.Response.json(200, "{\"totals\":{\"sent\":0},\"daily\":[]}"));
        assertNull(client.stats().retrieve(query).totals().complaintRate());
    }

    private static final String INBOUND_RULE = "{\"id\":\"ir 1\",\"position\":1,\"action\":\"allow\",\"senders\":["
            + "{\"type\":\"email\",\"value\":\"billing@partner.example\"},{\"type\":\"domain\",\"value\":\"acme.com\"}],"
            + "\"last_matched_at\":null,\"created_at\":\"2026-12-01T09:00:00.000000Z\"}";

    @Test
    void createsAndListsInboundRules() {
        server.enqueue(FakeServer.Response.json(201, "{\"data\":" + INBOUND_RULE + ",\"message\":\"Inbound rule created.\"}"));
        InboundRuleMutationResponse created = client.routes().inboundRules().create("r 1", CreateInboundRuleRequest.builder()
                .action(InboundRuleAction.ALLOW).senders(List.of("billing@partner.example", "acme.com")).position(1).build());
        assertTeamRequest("POST", "/v1/routes/r%201/inbound-rules");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"action\":\"allow\",\"senders\":[\"billing@partner.example\",\"acme.com\"],\"position\":1}", server.last().body());
        assertEquals("Inbound rule created.", created.message());
        InboundRule rule = created.data();
        assertEquals("ir 1", rule.id());
        assertEquals(1L, rule.position());
        assertEquals(InboundRuleAction.ALLOW, rule.action());
        assertEquals(InboundSenderType.EMAIL, rule.senders().get(0).type());
        assertEquals("billing@partner.example", rule.senders().get(0).value());
        assertEquals(InboundSenderType.DOMAIN, rule.senders().get(1).type());
        assertNull(rule.lastMatchedAt());
        assertEquals("2026-12-01T09:00:00.000000Z", rule.createdAt());

        server.enqueue(FakeServer.Response.json(201, "{\"data\":" + INBOUND_RULE + ",\"message\":\"Inbound rule created.\"}"));
        client.routes().inboundRules().create("r1", new CreateInboundRuleRequest(InboundRuleAction.REJECT, List.of("spam.example"), null),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/routes/r1/inbound-rules");
        assertEquals("{\"action\":\"reject\",\"senders\":[\"spam.example\"]}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":[" + INBOUND_RULE + ",{\"id\":\"ir2\",\"position\":2,\"action\":\"quarantine\","
                + "\"senders\":[{\"type\":\"domain\",\"value\":\"example.net\"}],\"last_matched_at\":\"2026-12-01T10:00:00.000000Z\","
                + "\"created_at\":\"2026-12-01T09:00:00.000000Z\"}]}"));
        InboundRuleListResponse rules = client.routes().inboundRules().list("r 1");
        assertTeamRequest("GET", "/v1/routes/r%201/inbound-rules");
        assertNull(server.last().rawQuery());
        assertEquals(List.of("ir 1", "ir2"), rules.data().stream().map(InboundRule::id).toList());
        assertEquals(InboundRuleAction.QUARANTINE, rules.data().get(1).action());
        assertEquals("2026-12-01T10:00:00.000000Z", rules.data().get(1).lastMatchedAt());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":[]}"));
        assertTrue(client.routes().inboundRules().list("r1", RequestOptions.timeout(Duration.ofSeconds(5))).data().isEmpty());
        assertTeamRequest("GET", "/v1/routes/r1/inbound-rules");
    }

    @Test
    void updatesAndDeletesInboundRules() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":" + INBOUND_RULE + ",\"message\":\"Inbound rule updated.\"}"));
        InboundRuleMutationResponse updated = client.routes().inboundRules().update("r 1", "ir 1", UpdateInboundRuleRequest.builder()
                .action(InboundRuleAction.QUARANTINE).senders(List.of("example.net")).position(2).build());
        assertTeamRequest("PATCH", "/v1/routes/r%201/inbound-rules/ir%201");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"action\":\"quarantine\",\"senders\":[\"example.net\"],\"position\":2}", server.last().body());
        assertEquals("Inbound rule updated.", updated.message());
        assertEquals("ir 1", updated.data().id());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":" + INBOUND_RULE + ",\"message\":\"Inbound rule updated.\"}"));
        client.routes().inboundRules().update("r1", "ir1", UpdateInboundRuleRequest.builder().position(1).build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("PATCH", "/v1/routes/r1/inbound-rules/ir1");
        assertEquals("{\"position\":1}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":" + INBOUND_RULE + ",\"message\":\"Inbound rule updated.\"}"));
        client.routes().inboundRules().update("r1", "ir1", UpdateInboundRuleRequest.builder().build());
        assertEquals("{}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Inbound rule deleted.\"}"));
        MessageResponse deleted = client.routes().inboundRules().delete("r 1", "ir 1");
        assertTeamRequest("DELETE", "/v1/routes/r%201/inbound-rules/ir%201");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Inbound rule deleted.", deleted.message());

        server.enqueue(FakeServer.Response.json(200, "{\"message\":\"Inbound rule deleted.\"}"));
        client.routes().inboundRules().delete("r1", "ir1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/routes/r1/inbound-rules/ir1");
    }

    @Test
    void inboundRulesValidateIdsAndNeedTheTeamToken() {
        UpdateInboundRuleRequest body = UpdateInboundRuleRequest.builder().position(1).build();
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().list(""));
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().list(null));
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().update("r1", "..", body));
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().update("..", "ir1", body));
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().delete("r1", ""));
        assertThrows(LettermintConfigException.class, () -> client.routes().inboundRules().delete(null, "ir1"));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.routes().inboundRules().list("r1"));
        assertTrue(missing.getMessage().startsWith("routes.inboundRules.list needs teamToken"), missing.getMessage());
        assertThrows(LettermintConfigException.class, () -> sending.routes().inboundRules().update("r1", "ir1", body));
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void inboundRuleErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"acme.com is already in another allow rule.\","
                + "\"errors\":{\"senders.0\":[\"acme.com is already in another allow rule.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class, () -> client.routes().inboundRules().create("r1",
                new CreateInboundRuleRequest(InboundRuleAction.ALLOW, List.of("acme.com"), null)));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("acme.com is already in another allow rule."), invalid.getErrors().get("senders.0"));

        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The position field must be at least 1.\","
                + "\"errors\":{\"position\":[\"The position field must be at least 1.\"]}}"));
        assertThrows(ValidationException.class, () -> client.routes().inboundRules().update("r1", "ir1",
                UpdateInboundRuleRequest.builder().position(0).build()));

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.routes().inboundRules().delete("r1", "ir1"));

        server.enqueue(FakeServer.Response.json(403, "{\"error\":{\"code\":\"forbidden\",\"message\":\"This action is unauthorized.\"}}"));
        PermissionException forbidden = assertThrows(PermissionException.class, () -> client.routes().inboundRules().list("r1"));
        assertEquals(403, forbidden.getStatus());
    }

    private static String dkimDomain(String transition) {
        return "{\"data\":{\"id\":\"d 1\",\"domain\":\"acme.com\",\"dkim_mode\":\"legacy_txt\",\"rotation_ready\":false,"
                + "\"dkim_transition\":" + transition + ",\"status_changed_at\":null,\"dns_records\":[{\"id\":\"r1\",\"type\":\"CNAME\","
                + "\"hostname\":\"lm1._domainkey\",\"verification_scope\":\"migration\"}],\"created_at\":\"2026-11-01T09:00:00.000000Z\"},"
                + "\"message\":\"DKIM upgrade started.\"}";
    }

    @Test
    void startsAndActivatesADkimUpgrade() {
        server.enqueue(FakeServer.Response.json(202, dkimDomain("{\"type\":\"legacy_upgrade\",\"state\":\"awaiting_dns\",\"completes_after\":null}")));
        DomainMutationResponse started = client.domains().startDkimUpgrade("d 1");
        assertTeamRequest("POST", "/v1/domains/d%201/dkim/upgrade");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("DKIM upgrade started.", started.message());
        assertEquals(DkimMode.LEGACY_TXT, started.data().dkimMode());
        assertEquals(DkimTransitionType.LEGACY_UPGRADE, started.data().dkimTransition().type());
        assertEquals(DkimTransitionPhase.AWAITING_DNS, started.data().dkimTransition().state());
        assertNull(started.data().dkimTransition().completesAfter());
        assertEquals(DnsVerificationScope.MIGRATION, started.data().dnsRecords().get(0).verificationScope());

        server.enqueue(FakeServer.Response.json(200, dkimDomain("null").replace("legacy_txt", "managed_cname")));
        DomainMutationResponse already = client.domains().startDkimUpgrade("d1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/domains/d1/dkim/upgrade");
        assertEquals(DkimMode.MANAGED_CNAME, already.data().dkimMode());
        assertNull(already.data().dkimTransition());

        server.enqueue(FakeServer.Response.json(200, dkimDomain("{\"type\":\"legacy_upgrade\",\"state\":\"grace_period\","
                + "\"completes_after\":\"2026-11-08T09:00:00.000000Z\"}")));
        DomainMutationResponse activated = client.domains().activateDkimUpgrade("d 1");
        assertTeamRequest("POST", "/v1/domains/d%201/dkim/upgrade/activate");
        assertEquals("", server.last().body());
        assertEquals(DkimTransitionPhase.GRACE_PERIOD, activated.data().dkimTransition().state());
        assertEquals("2026-11-08T09:00:00.000000Z", activated.data().dkimTransition().completesAfter());

        server.enqueue(FakeServer.Response.json(200, dkimDomain("null")));
        client.domains().activateDkimUpgrade("d1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/domains/d1/dkim/upgrade/activate");
    }

    @Test
    void cancelsADkimUpgradeAndRotatesTheKey() {
        server.enqueue(FakeServer.Response.json(200, dkimDomain("null")));
        DomainMutationResponse cancelled = client.domains().cancelDkimUpgrade("d 1");
        assertTeamRequest("DELETE", "/v1/domains/d%201/dkim/upgrade");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertNull(cancelled.data().dkimTransition());

        server.enqueue(FakeServer.Response.json(200, dkimDomain("null")));
        client.domains().cancelDkimUpgrade("d1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/domains/d1/dkim/upgrade");

        server.enqueue(FakeServer.Response.json(202, dkimDomain("{\"type\":\"rotation\",\"state\":\"preparing\",\"completes_after\":null}")
                .replace("legacy_txt", "managed_cname")));
        DomainMutationResponse rotating = client.domains().rotateDkimKey("d 1");
        assertTeamRequest("POST", "/v1/domains/d%201/dkim/rotate");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals(DkimTransitionType.ROTATION, rotating.data().dkimTransition().type());
        assertEquals(DkimTransitionPhase.PREPARING, rotating.data().dkimTransition().state());

        server.enqueue(FakeServer.Response.json(202, dkimDomain("null")));
        client.domains().rotateDkimKey("d1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/domains/d1/dkim/rotate");
    }

    @Test
    void dkimMethodsValidateIdsAndNeedTheTeamToken() {
        assertThrows(LettermintConfigException.class, () -> client.domains().startDkimUpgrade(""));
        assertThrows(LettermintConfigException.class, () -> client.domains().cancelDkimUpgrade(".."));
        assertThrows(LettermintConfigException.class, () -> client.domains().activateDkimUpgrade(null));
        assertThrows(LettermintConfigException.class, () -> client.domains().rotateDkimKey(""));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.domains().rotateDkimKey("d1"));
        assertTrue(missing.getMessage().startsWith("domains.rotateDkimKey needs teamToken"), missing.getMessage());
        assertThrows(LettermintConfigException.class, () -> sending.domains().startDkimUpgrade("d1"));
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void dkimErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"error\":{\"code\":\"DKIM_UPGRADE_NOT_READY\",\"message\":\"The DKIM records are not verified yet.\"}}"));
        ValidationException notReady = assertThrows(ValidationException.class, () -> client.domains().activateDkimUpgrade("d1"));
        assertEquals(422, notReady.getStatus());
        assertEquals("DKIM_UPGRADE_NOT_READY", notReady.getCode());
        assertEquals("The DKIM records are not verified yet.", notReady.getMessage());

        server.enqueue(FakeServer.Response.json(422, "{\"error\":{\"code\":\"DKIM_UPGRADE_IN_GRACE_PERIOD\",\"message\":\"The upgrade can no longer be cancelled.\"}}"));
        ValidationException inGracePeriod = assertThrows(ValidationException.class, () -> client.domains().cancelDkimUpgrade("d1"));
        assertEquals("DKIM_UPGRADE_IN_GRACE_PERIOD", inGracePeriod.getCode());

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.domains().rotateDkimKey("d1"));
    }

    private static final String INACTIVE_DOMAIN = "{\"data\":{\"id\":\"d 1\",\"domain\":\"acme.com\",\"dkim_mode\":\"managed_cname\","
            + "\"dkim_selector_prefix\":\"acme\",\"rotation_ready\":false,\"dkim_transition\":null,\"status_changed_at\":null,"
            + "\"deactivated_at\":null,\"dns_records\":[{\"id\":\"r1\",\"type\":\"CNAME\",\"hostname\":\"acme1._domainkey\"}],"
            + "\"created_at\":\"2026-11-01T09:00:00.000000Z\"},\"message\":\"Domain reactivated.\"}";

    @Test
    void reactivatesADomain() {
        server.enqueue(FakeServer.Response.json(200, INACTIVE_DOMAIN));
        DomainMutationResponse reactivated = client.domains().reactivate("d 1");
        assertTeamRequest("POST", "/v1/domains/d%201/reactivate");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Domain reactivated.", reactivated.message());
        assertEquals("d 1", reactivated.data().id());
        assertNull(reactivated.data().deactivatedAt());
        assertEquals("acme", reactivated.data().dkimSelectorPrefix());
        assertEquals("acme1._domainkey", reactivated.data().dnsRecords().get(0).hostname());

        server.enqueue(FakeServer.Response.json(200, INACTIVE_DOMAIN));
        client.domains().reactivate("d1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/domains/d1/reactivate");
        assertEquals("", server.last().body());
    }

    @Test
    void reactivateValidatesIdsAndNeedsTheTeamToken() {
        assertThrows(LettermintConfigException.class, () -> client.domains().reactivate(""));
        assertThrows(LettermintConfigException.class, () -> client.domains().reactivate(".."));
        assertThrows(LettermintConfigException.class, () -> client.domains().reactivate(null));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.domains().reactivate("d1"));
        assertTrue(missing.getMessage().startsWith("domains.reactivate needs teamToken"), missing.getMessage());
        assertTrue(server.requests().isEmpty());
    }

    @Test
    void reactivateErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"error\":{\"code\":\"DOMAIN_REACTIVATION_UNAVAILABLE\","
                + "\"message\":\"The domain can't be reactivated.\"}}"));
        ValidationException unavailable = assertThrows(ValidationException.class, () -> client.domains().reactivate("d1"));
        assertEquals(422, unavailable.getStatus());
        assertEquals("DOMAIN_REACTIVATION_UNAVAILABLE", unavailable.getCode());
        assertEquals("The domain can't be reactivated.", unavailable.getMessage());

        server.enqueue(FakeServer.Response.json(404, "{\"error\":{\"code\":\"RESOURCE_NOT_FOUND\",\"message\":\"Not found\"}}"));
        NotFoundException missing = assertThrows(NotFoundException.class, () -> client.domains().reactivate("d1"));
        assertEquals("RESOURCE_NOT_FOUND", missing.getCode());
    }

    @Test
    void domainsExposeTheirDeactivationAndSelectorPrefix() {
        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"d1\",\"dkim_selector_prefix\":\"acme\","
                + "\"deactivated_at\":\"2026-12-01T09:00:00.000000Z\"}"));
        DomainData inactive = client.domains().retrieve("d1");
        assertEquals("2026-12-01T09:00:00.000000Z", inactive.deactivatedAt());
        assertEquals("acme", inactive.dkimSelectorPrefix());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"d1\"}"));
        DomainData older = client.domains().retrieve("d1");
        assertNull(older.deactivatedAt());
        assertNull(older.dkimSelectorPrefix());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":[{\"id\":\"d1\",\"deactivated_at\":\"2026-12-01T09:00:00.000000Z\"},"
                + "{\"id\":\"d2\",\"deactivated_at\":null},{\"id\":\"d3\"}],\"next_cursor\":null}"));
        List<DomainListData> domains = client.domains().list().data();
        assertEquals("2026-12-01T09:00:00.000000Z", domains.get(0).deactivatedAt());
        assertNull(domains.get(1).deactivatedAt());
        assertNull(domains.get(2).deactivatedAt());
    }

    @Test
    void createsADomainWithADkimSelectorPrefix() {
        server.enqueue(FakeServer.Response.json(201, "{\"id\":\"d1\",\"domain\":\"acme.com\",\"dkim_selector_prefix\":\"acme\"}"));
        DomainData created = client.domains().create(StoreDomainData.builder().domain("acme.com").dkimSelectorPrefix("acme").build());
        assertTeamRequest("POST", "/v1/domains");
        assertEquals("{\"domain\":\"acme.com\",\"dkim_selector_prefix\":\"acme\"}", server.last().body());
        assertEquals("acme", created.dkimSelectorPrefix());
    }

    @Test
    void webhooksSendTheExceptScopes() {
        server.enqueue(FakeServer.Response.json(201, "{\"data\":{\"id\":\"w1\",\"secret\":\"whsec_x\"},\"message\":\"Created.\"}"));
        client.webhooks().create(StoreWebhookData.builder().name("Hook").url("https://acme.com/hook")
                .events(List.of(WebhookEvent.MESSAGE_DELIVERED)).scope(WebhookScope.EXCEPT_PROJECTS).projectIds(List.of("p1")).build());
        assertTeamRequest("POST", "/v1/webhooks");
        assertEquals("{\"name\":\"Hook\",\"url\":\"https://acme.com/hook\",\"events\":[\"message.delivered\"],"
                + "\"scope\":\"except_projects\",\"project_ids\":[\"p1\"]}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":{\"id\":\"w1\",\"scope\":\"except_routes\",\"route_ids\":[\"r1\"]},"
                + "\"message\":\"Updated.\"}"));
        WebhookMutationResponse updated = client.webhooks().update("w1", UpdateWebhookData.builder()
                .scope(WebhookScope.EXCEPT_ROUTES).routeIds(List.of("r1")).build());
        assertTeamRequest("PUT", "/v1/webhooks/w1");
        assertEquals("{\"scope\":\"except_routes\",\"route_ids\":[\"r1\"]}", server.last().body());
        assertEquals(WebhookScope.EXCEPT_ROUTES, updated.data().scope());
        assertEquals(List.of("r1"), updated.data().routeIds());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"dl1\",\"status\":\"connection_error\"}"));
        assertEquals(WebhookDeliveryStatus.CONNECTION_ERROR, client.webhooks().deliveries().retrieve("w1", "dl1").status());
    }

    private static final String WEBHOOK_TESTED = "{\"message\":\"Test webhook dispatched.\",\"delivery_id\":\"dl1\"}";

    @Test
    void testsAWebhookWithoutABody() {
        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        TestWebhookResponse tested = client.webhooks().test("w 1");
        assertTeamRequest("POST", "/v1/webhooks/w%201/test");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Test webhook dispatched.", tested.message());
        assertEquals("dl1", tested.deliveryId());

        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/webhooks/w1/test");
        assertEquals("", server.last().body());

        // A literal null still resolves to test(String, RequestOptions).
        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", null);
        assertEquals("", server.last().body());

        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", null, null);
        assertTeamRequest("POST", "/v1/webhooks/w1/test");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
    }

    @Test
    void testsAWebhookWithASampleEvent() {
        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        TestWebhookResponse tested = client.webhooks().test("w 1", TestWebhookData.builder()
                .event(WebhookEvent.MESSAGE_DELIVERED).email("ada@acme.com").build(), null);
        assertTeamRequest("POST", "/v1/webhooks/w%201/test");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"event\":\"message.delivered\",\"email\":\"ada@acme.com\"}", server.last().body());
        assertEquals("dl1", tested.deliveryId());

        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", TestWebhookData.builder().event(WebhookEvent.MESSAGE_HARD_BOUNCED).build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/webhooks/w1/test");
        assertEquals("{\"event\":\"message.hard_bounced\"}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", TestWebhookData.builder().email("ada@acme.com").build(), null);
        assertEquals("{\"email\":\"ada@acme.com\"}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, WEBHOOK_TESTED));
        client.webhooks().test("w1", TestWebhookData.builder().build(), null);
        assertEquals("{}", server.last().body());
    }

    @Test
    void webhookTestsValidateIdsNeedTheTeamTokenAndMapErrors() {
        TestWebhookData sample = TestWebhookData.builder().event(WebhookEvent.MESSAGE_DELIVERED).build();
        assertThrows(LettermintConfigException.class, () -> client.webhooks().test(""));
        assertThrows(LettermintConfigException.class, () -> client.webhooks().test("..", sample, null));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.webhooks().test("w1", sample, null));
        assertTrue(missing.getMessage().startsWith("webhooks.test needs teamToken"), missing.getMessage());
        assertTrue(server.requests().isEmpty());

        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The selected event is invalid.\","
                + "\"errors\":{\"event\":[\"The selected event is invalid.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class, () -> client.webhooks().test("w1", sample, null));
        assertEquals(422, invalid.getStatus());
        assertEquals(List.of("The selected event is invalid."), invalid.getErrors().get("event"));

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.webhooks().test("w1"));
    }

    private static final String TRACKING_DOMAIN = "{\"domain\":\"track.acme.com\",\"verified\":true,\"active\":true,"
            + "\"verified_at\":\"2026-11-01T09:00:00.000000Z\",\"last_verification_at\":\"2026-11-02T09:00:00.000000Z\","
            + "\"cname_target\":\"track.lettermint.co\"}";

    @Test
    void retrievesAndUpdatesTheTrackingDomain() {
        server.enqueue(FakeServer.Response.json(200, TRACKING_DOMAIN));
        ProjectTrackingDomain domain = client.projects().trackingDomain().retrieve("p 1");
        assertTeamRequest("GET", "/v1/projects/p%201/tracking-domain");
        assertEquals("", server.last().body());
        assertEquals("track.acme.com", domain.domain());
        assertTrue(domain.verified());
        assertTrue(domain.active());
        assertEquals("2026-11-01T09:00:00.000000Z", domain.verifiedAt());
        assertEquals("2026-11-02T09:00:00.000000Z", domain.lastVerificationAt());
        assertEquals("track.lettermint.co", domain.cnameTarget());

        server.enqueue(FakeServer.Response.json(200, "{\"domain\":null,\"verified\":false,\"active\":false,\"verified_at\":null,"
                + "\"last_verification_at\":null,\"cname_target\":\"track.lettermint.co\"}"));
        ProjectTrackingDomain none = client.projects().trackingDomain().retrieve("p1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("GET", "/v1/projects/p1/tracking-domain");
        assertNull(none.domain());
        assertFalse(none.active());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":" + TRACKING_DOMAIN.replace("\"verified\":true,\"active\":true", "\"verified\":false,\"active\":false")
                + ",\"message\":\"Tracking domain updated.\"}"));
        ProjectTrackingDomainMutationResponse updated = client.projects().trackingDomain().update("p 1", new UpdateProjectTrackingDomainData("track.acme.com"));
        assertTeamRequest("PUT", "/v1/projects/p%201/tracking-domain");
        assertTrue(server.last().header("content-type").startsWith("application/json"));
        assertEquals("{\"domain\":\"track.acme.com\"}", server.last().body());
        assertEquals("Tracking domain updated.", updated.message());
        assertEquals("track.acme.com", updated.data().domain());
        assertFalse(updated.data().verified());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":" + TRACKING_DOMAIN + ",\"message\":\"Tracking domain updated.\"}"));
        client.projects().trackingDomain().update("p1", UpdateProjectTrackingDomainData.builder().domain("track.acme.com").build(),
                RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("PUT", "/v1/projects/p1/tracking-domain");
        assertEquals("{\"domain\":\"track.acme.com\"}", server.last().body());

        server.enqueue(FakeServer.Response.json(200, "{\"id\":\"p1\",\"tracking_domain\":" + TRACKING_DOMAIN + "}"));
        ProjectData project = client.projects().retrieve("p1");
        assertEquals("track.acme.com", project.trackingDomain().domain());
    }

    @Test
    void verifiesAndDeletesTheTrackingDomain() {
        server.enqueue(FakeServer.Response.json(200, "{\"data\":{\"domain\":\"track.acme.com\",\"verified\":true,"
                + "\"verified_at\":\"2026-11-01T09:00:00.000000Z\",\"expected_cname\":\"track.lettermint.co\","
                + "\"found_cname\":\"track.lettermint.co\",\"temporary_error\":false},\"message\":\"Domain verified.\"}"));
        ProjectTrackingDomainVerificationResponse verified = client.projects().trackingDomain().verify("p 1");
        assertTeamRequest("POST", "/v1/projects/p%201/tracking-domain/verify");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));
        assertEquals("Domain verified.", verified.message());
        assertTrue(verified.data().verified());
        assertEquals("track.lettermint.co", verified.data().expectedCname());
        assertEquals("track.lettermint.co", verified.data().foundCname());
        assertFalse(verified.data().temporaryError());

        server.enqueue(FakeServer.Response.json(200, "{\"data\":{\"domain\":\"track.acme.com\",\"verified\":true},\"message\":\"Domain verified.\"}"));
        client.projects().trackingDomain().verify("p1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("POST", "/v1/projects/p1/tracking-domain/verify");

        server.enqueue(FakeServer.Response.empty(204));
        client.projects().trackingDomain().delete("p 1");
        assertTeamRequest("DELETE", "/v1/projects/p%201/tracking-domain");
        assertEquals("", server.last().body());
        assertNull(server.last().header("content-type"));

        server.enqueue(FakeServer.Response.empty(204));
        client.projects().trackingDomain().delete("p1", RequestOptions.timeout(Duration.ofSeconds(5)));
        assertTeamRequest("DELETE", "/v1/projects/p1/tracking-domain");
    }

    @Test
    void trackingDomainMethodsValidateIdsAndNeedTheTeamToken() {
        assertThrows(LettermintConfigException.class, () -> client.projects().trackingDomain().retrieve(""));
        assertThrows(LettermintConfigException.class, () -> client.projects().trackingDomain().update("..", new UpdateProjectTrackingDomainData("track.acme.com")));
        assertThrows(LettermintConfigException.class, () -> client.projects().trackingDomain().delete(null));
        assertThrows(LettermintConfigException.class, () -> client.projects().trackingDomain().verify(""));
        Lettermint sending = Lettermint.builder().sendingToken(ClientTest.SENDING).baseUrl(server.baseUrl()).build();
        LettermintConfigException missing = assertThrows(LettermintConfigException.class, () -> sending.projects().trackingDomain().retrieve("p1"));
        assertTrue(missing.getMessage().startsWith("projects.trackingDomain.retrieve needs teamToken"), missing.getMessage());
        assertThrows(LettermintConfigException.class, () -> sending.projects().trackingDomain().delete("p1"));
        assertTrue(server.requests().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void trackingDomainErrorsMapToApiExceptions() {
        server.enqueue(FakeServer.Response.json(422, "{\"data\":{\"domain\":\"track.acme.com\",\"verified\":false,\"verified_at\":null,"
                + "\"expected_cname\":\"track.lettermint.co\",\"found_cname\":\"other.example.com\",\"temporary_error\":false},"
                + "\"message\":\"The CNAME record points to other.example.com.\"}"));
        ValidationException failed = assertThrows(ValidationException.class, () -> client.projects().trackingDomain().verify("p1"));
        assertEquals(422, failed.getStatus());
        assertEquals("The CNAME record points to other.example.com.", failed.getMessage());
        Map<String, Object> data = (Map<String, Object>) ((Map<String, Object>) failed.getBody()).get("data");
        assertEquals("other.example.com", data.get("found_cname"));
        assertEquals(false, data.get("temporary_error"));

        server.enqueue(FakeServer.Response.json(422, "{\"message\":\"The domain is already in use.\",\"errors\":{\"domain\":[\"The domain is already in use.\"]}}"));
        ValidationException invalid = assertThrows(ValidationException.class,
                () -> client.projects().trackingDomain().update("p1", new UpdateProjectTrackingDomainData("track.acme.com")));
        assertEquals(List.of("The domain is already in use."), invalid.getErrors().get("domain"));

        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.projects().trackingDomain().delete("p1"));
    }

    @Test
    void updatesSendExplicitNulls() {
        client.routes().update("r1", UpdateRouteData.builder().inboundDomain(null).name("Main").build());
        assertEquals("PUT", server.last().method());
        assertEquals("{\"name\":\"Main\",\"inbound_domain\":null}", server.last().body());
    }

    @Test
    void listsReturnTypedPages() {
        server.enqueue(FakeServer.Response.json(200, page("c2", "d1", "d2")));
        CursorPage<DomainListData> first = client.domains().list(ListDomainsQuery.builder().pageSize(2).build());
        assertEquals(List.of("d1", "d2"), first.data().stream().map(DomainListData::id).toList());
        assertEquals("c2", first.nextCursor());
        assertTrue(first.hasNextPage());
        assertEquals(2L, first.perPage());
    }

    @Test
    void iterateFollowsTheCursor() {
        server.enqueue(FakeServer.Response.json(200, page("c2", "d1", "d2")));
        server.enqueue(FakeServer.Response.json(200, page("c3", "d3")));
        server.enqueue(FakeServer.Response.json(200, page(null, "d4")));
        CursorIterable<DomainListData> domains = client.domains().iterate(ListDomainsQuery.builder().pageSize(2).build());
        assertTrue(server.requests().isEmpty(), "iterate() is lazy");
        List<String> ids = new ArrayList<>();
        for (DomainListData domain : domains) {
            ids.add(domain.id());
        }
        assertEquals(List.of("d1", "d2", "d3", "d4"), ids);
        List<String> queries = server.requests().stream().map(FakeServer.Request::rawQuery).toList();
        assertEquals(List.of("page%5Bsize%5D=2", "page%5Bsize%5D=2&page%5Bcursor%5D=c2", "page%5Bsize%5D=2&page%5Bcursor%5D=c3"), queries);
    }

    @Test
    void iterateUsesTheOperationsCursorParameterAndStopsOnARepeatedCursor() {
        server.enqueue(FakeServer.Response.json(200, page("same", "w1")));
        server.enqueue(FakeServer.Response.json(200, page("same", "w2")));
        server.enqueue(FakeServer.Response.json(200, page("never", "w3")));
        List<String> ids = client.webhooks().iterate().stream().map(WebhookListData::id).toList();
        assertEquals(List.of("w1", "w2"), ids);
        assertEquals("cursor=same", server.requests().get(1).rawQuery());
        assertEquals(2, server.requests().size());

        server.enqueue(FakeServer.Response.json(200, page("c2", "dl1")));
        server.enqueue(FakeServer.Response.json(200, page(null, "dl2")));
        client.webhooks().deliveries().iterate("w1", ListWebhookDeliveriesQuery.builder().filterEventType("message.delivered").build())
                .forEach(item -> { });
        assertEquals("filter%5Bevent_type%5D=message.delivered&cursor=c2", server.last().rawQuery());
    }

    @Test
    void streamsStopEarly() {
        server.enqueue(FakeServer.Response.json(200, page("c2", "d1", "d2")));
        server.enqueue(FakeServer.Response.json(200, page(null, "d3")));
        assertEquals(List.of("d1"), client.domains().iterate().stream().limit(1).map(DomainListData::id).toList());
        assertEquals(1, server.requests().size());
    }

    @Test
    void iterateReportsBadPagesAndErrors() {
        server.enqueue(FakeServer.Response.json(200, "{\"next_cursor\":null}"));
        UnexpectedResponseException bad = assertThrows(UnexpectedResponseException.class, () -> client.domains().iterate().iterator().hasNext());
        assertTrue(bad.getMessage().startsWith("domains.iterate: the API returned a page without a data array."));
        server.enqueue(FakeServer.Response.json(404, "{\"message\":\"Not found\"}"));
        assertThrows(NotFoundException.class, () -> client.routes().iterate("p1").iterator().next());
    }
}
