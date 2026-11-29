package kr.astra.chat.repository;
import java.util.Optional;
import java.util.List;
import java.time.OffsetDateTime;
import jakarta.persistence.LockModeType;
import kr.astra.chat.dto.ChatSessionSummary;
import kr.astra.chat.entity.ChatSession;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
public interface ChatSessionRepository extends JpaRepository<ChatSession,Long> {
    Page<ChatSession> findByUserId(Long userId, Pageable pageable);
    @Query("select new kr.astra.chat.dto.ChatSessionSummary(s.id, s.title, s.updatedAt) from ChatSession s where s.userId = :userId")
    List<ChatSessionSummary> findRecentSummaries(@Param("userId") Long userId, Pageable pageable);
    /** 세션 잠금을 획득한 쓰기 트랜잭션 안에서만 호출합니다. 공용 BaseTimeEntity는 변경하지 않습니다. */
    @Modifying(flushAutomatically = true)
    @Query("update ChatSession s set s.updatedAt = :activityAt where s.id = :id")
    void recordActivity(@Param("id") Long id, @Param("activityAt") OffsetDateTime activityAt);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from ChatSession s where s.id = :id")
    Optional<ChatSession> lockById(@Param("id") Long id);

    // ---- 상담 삭제용 (세션 잠금을 획득한 쓰기 트랜잭션 안에서만 호출) ----
    /** 이 상담을 쓰는 AI 자동 추진 중 끝나지 않은 것(PENDING·RUNNING·WAITING_USER)이 있는지 */
    @Query("select count(r) > 0 from PipelineRun r where r.chatSessionId = :id and r.status in :statuses")
    boolean hasPipelineRunIn(@Param("id") Long id,
            @Param("statuses") java.util.Collection<kr.astra.aipipeline.entity.PipelineStatus> statuses);
    /** 시험조건은 매칭·의뢰의 입력이라 남기고 상담 연결만 끊음 (test_requirements.chat_session_id 는 ON DELETE CASCADE 아님) */
    @Modifying(flushAutomatically = true)
    @Query("update TestRequirement r set r.chatSessionId = null where r.chatSessionId = :id")
    int detachRequirements(@Param("id") Long id);
    /** 끝난 자동 추진 기록은 남기고 상담 연결만 끊음 (ai_pipeline_runs.chat_session_id 는 ON DELETE CASCADE 아님) */
    @Modifying(flushAutomatically = true)
    @Query("update PipelineRun r set r.chatSessionId = null where r.chatSessionId = :id")
    int detachPipelineRuns(@Param("id") Long id);
}
