package kr.astra;

import static org.assertj.core.api.Assertions.*;

import jakarta.persistence.EntityManager;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kr.astra.chat.dto.ChatSessionSummary;
import kr.astra.chat.repository.ChatSessionRepository;
import kr.astra.chat.service.ChatPersistence;
import kr.astra.chat.service.ChatSessionQuery;
import kr.astra.dashboard.dto.DashboardResponses.CompanySummary;
import kr.astra.dashboard.service.DashboardService;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.service.ConditionExtractionService.Extraction;
import kr.astra.user.entity.UserRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;

/** 실제 PostgreSQL에서 요약 projection, 활동 시각 저장, 대시보드 최대 5개 연결을 검증합니다. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ChatSessionQueryIntegrationTest {
    @Autowired ChatSessionQuery query;
    @Autowired ChatPersistence chats;
    @Autowired ChatSessionRepository sessions;
    @Autowired DashboardService dashboard;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager entityManager;
    private CurrentUser owner;
    private final OffsetDateTime past = OffsetDateTime.parse("2020-01-01T00:00:00Z");

    @BeforeEach void login() {
        Long id = jdbc.queryForObject("select id from users where email = 'company@astra.kr'", Long.class);
        owner = new CurrentUser(id, UserRole.COMPANY_USER, null);
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(owner, null, List.of()));
    }

    @AfterEach void logout() { SecurityContextHolder.clearContext(); }

    @Test void recentChatsAreOwnerScopedLimitedAndOrderedByActivityThenId() {
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            Long id = chats.create(owner, "상담 " + i).id();
            ids.add(id);
            backdate(id);
        }
        // 생성은 가장 오래된 상담이지만 활동은 가장 최근이어야 합니다.
        sessions.recordActivity(ids.getFirst(), past.plusDays(1));
        Long otherId = jdbc.queryForObject("select id from users where email = 'admin@astra.kr'", Long.class);
        chats.create(new CurrentUser(otherId, UserRole.ADMIN, null), "다른 사용자 상담");
        entityManager.clear();

        var summary = (CompanySummary) dashboard.summary(owner, null);
        assertThat(summary.dataAvailable().chats()).isTrue();
        assertThat(summary.recentChats()).extracting(ChatSessionSummary::id)
                .containsExactly(ids.get(0), ids.get(6), ids.get(5), ids.get(4), ids.get(3));
        assertThat(summary.recentChats().getFirst().updatedAt()).isEqualTo(past.plusDays(1));
        assertThat(query.findRecent(owner.userId(), 2)).hasSize(2);
    }

    @Test void messagesAndRequirementSavePersistActivityWhileFailureDoesNot() {
        Long id = chats.create(owner, "진동시험").id();
        backdate(id);
        var turn = chats.begin(owner, id, "진동시험 조건을 정리해 주세요");
        assertThat(activity(id)).isAfter(past);

        backdate(id);
        chats.complete(owner, turn, "시료 질량을 알려 주세요", Map.of());
        assertThat(activity(id)).isAfter(past);

        backdate(id);
        chats.saveRequirement(owner, id, chats.transcript(owner, id),
                new Extraction("VIBRATION", List.of(), Map.of()));
        assertThat(activity(id)).isAfter(past);

        backdate(id);
        chats.fail(owner, turn);
        assertThat(activity(id)).isEqualTo(past);
    }

    @Test void deleteRemovesSessionAndMessagesButKeepsRequirementAndFinishedRuns() {
        Long id = chats.create(owner, "삭제할 상담").id();
        var turn = chats.begin(owner, id, "진동시험 조건을 정리해 주세요");
        chats.complete(owner, turn, "시료 질량을 알려 주세요", Map.of());
        Long requirementId = chats.saveRequirement(owner, id, chats.transcript(owner, id),
                new Extraction("VIBRATION", List.of(), Map.of())).id();
        Long runId = pipelineRun(id, "SUCCEEDED");
        entityManager.flush();
        entityManager.clear();

        chats.delete(owner, id);
        entityManager.clear();

        assertThat(sessions.findById(id)).isEmpty();
        assertThat(count("select count(*) from chat_messages where session_id = ?", id)).isZero();
        assertThat(jdbc.queryForObject("select chat_session_id from test_requirements where id = ?", Long.class, requirementId)).isNull();
        assertThat(jdbc.queryForObject("select chat_session_id from ai_pipeline_runs where id = ?", Long.class, runId)).isNull();
    }

    @Test void deleteRejectsOtherUsersGeneratingAnswerAndActivePipeline() {
        Long id = chats.create(owner, "보호되는 상담").id();
        Long otherId = jdbc.queryForObject("select id from users where email = 'company2@astra.kr'", Long.class);
        assertThatThrownBy(() -> chats.delete(new CurrentUser(otherId, UserRole.COMPANY_USER, null), id))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.FORBIDDEN));

        chats.begin(owner, id, "응답을 기다리는 질문");
        assertThatThrownBy(() -> chats.delete(owner, id))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VERSION_CONFLICT));

        Long other = chats.create(owner, "자동 추진 중 상담").id();
        pipelineRun(other, "WAITING_USER");
        assertThatThrownBy(() -> chats.delete(owner, other))
                .isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getErrorCode()).isEqualTo(ErrorCode.REQUEST_INVALID_STATUS));
        assertThat(sessions.findById(id)).isPresent();
        assertThat(sessions.findById(other)).isPresent();
    }

    private Long pipelineRun(Long sessionId, String status) {
        return jdbc.queryForObject("insert into ai_pipeline_runs(user_id, chat_session_id, status, current_step) "
                + "values (?, ?, ?, 'ANALYZE') returning id", Long.class, owner.userId(), sessionId, status);
    }

    private long count(String sql, Object... args) { return jdbc.queryForObject(sql, Long.class, args); }

    private void backdate(Long id) {
        sessions.recordActivity(id, past);
        entityManager.clear();
    }

    private OffsetDateTime activity(Long id) {
        entityManager.flush();
        entityManager.clear();
        return sessions.findById(id).orElseThrow().getUpdatedAt();
    }
}
