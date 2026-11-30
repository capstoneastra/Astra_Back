package kr.astra.llm.dto;

import java.math.BigDecimal;
import java.util.List;
import kr.astra.equipment.entity.EquipmentType;

/**
 * POST /equipment/spec-extractions 응답. AI 가 사양서에서 뽑은 장비 등록 초안이며 DB 에는 아무것도 저장하지 않습니다.
 * 프론트는 이 값으로 등록 폼을 채우고, 사용자가 확인·수정한 뒤 기존 POST /equipment 로 등록합니다.
 *
 * @param fileType PDF · HWPX · DOCX
 * @param equipment POST /equipment 의 기본 정보 칸 (문서에 없으면 null)
 * @param specs POST /equipment 의 specs 에 그대로 넣을 수 있는 모양 (key·label·value·min·max·valueText·unit) + 근거
 * @param testTypes 문서로 확인되는 가능 시험유형 (POST /equipment 의 testTypes[].code)
 * @param warnings 사용자에게 보여 줄 안내 (제외한 항목, 확인이 필요한 칸 등)
 */
public record SpecExtractionResponse(String fileName, String fileType, EquipmentDraft equipment,
        List<SpecDraft> specs, List<TestTypeDraft> testTypes, List<String> warnings) {

    public record EquipmentDraft(String name, String model, String manufacturer, String category,
            EquipmentType equipmentType, String description) {}

    /**
     * 값·단위는 문서에 적힌 그대로 (저장할 때 서버가 기준 단위로 환산). label 은 사양 사전의 이름
     *
     * @param evidence 근거가 된 문서 구절
     * @param needsReview true 면 근거·확신도가 부족하거나 단위를 가정한 값 → 화면에서 강조해 확인 받기
     * @param note needsReview 인 이유 (없으면 null)
     */
    public record SpecDraft(String key, String label, BigDecimal value, BigDecimal min, BigDecimal max,
            String valueText, String unit, String evidence, BigDecimal confidence, boolean needsReview, String note) {}

    public record TestTypeDraft(String code, String nameKo, String evidence) {}
}
