package kr.astra.equipment;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import kr.astra.equipment.entity.*;
import org.junit.jupiter.api.Test;

/** 시연 서버의 '열진공' 장비처럼 이용료를 안 적고 등록해도 화면에 '협의'가 나와야 함 (V17 규칙) */
class EquipmentFeeDefaultTest {
    static EquipmentFields fields(Integer amount, FeeUnit unit) {
        return new EquipmentFields("열진공", null, null, null, EquipmentType.TEST, "사천", null, null,
                AccessScope.EXTERNAL_ALLOWED, null, amount, unit, null, null, null);
    }

    @Test void registeringWithoutAnyFeeBecomesNegotiable() {
        var e = Equipment.registerByInstitution(1L, 1L, "TMP", fields(null, null), OffsetDateTime.now());
        assertThat(e.getFeeText()).isEqualTo("협의");
        assertThat(e.getFeeUnit()).isEqualTo(FeeUnit.NEGOTIABLE);
        assertThat(e.getFeeVatIncluded()).isNull();
    }

    @Test void registeringWithAmountStillFormatsPrice() {
        var e = Equipment.registerByInstitution(1L, 1L, "TMP", fields(12000, FeeUnit.HOUR), OffsetDateTime.now());
        assertThat(e.getFeeText()).startsWith("12,000원/시간");
    }

    /** 이름만 바꾸는 PATCH 가 이미 정해 둔 이용료 단위·부가세를 '협의'로 바꾸면 안 됨 */
    @Test void patchWithoutFeeKeepsExistingUnit() {
        var e = Equipment.registerByInstitution(1L, 1L, "TMP", fields(12000, FeeUnit.HOUR), OffsetDateTime.now());
        org.springframework.test.util.ReflectionTestUtils.setField(e, "feeText", null);
        org.springframework.test.util.ReflectionTestUtils.setField(e, "feeAmount", null);
        e.apply(new EquipmentFields("새 이름", null, null, null, null, null, null, null,
                null, null, null, null, null, null, null));
        assertThat(e.getName()).isEqualTo("새 이름");
        assertThat(e.getFeeUnit()).isEqualTo(FeeUnit.HOUR);
    }

    /** 상태만 바꾸고 메모를 안 보내면 기존 메모 유지 */
    @Test void changingAvailabilityKeepsNoteWhenNoteOmitted() {
        var e = Equipment.registerByInstitution(1L, 1L, "TMP", fields(null, null), OffsetDateTime.now());
        e.updateUsage(new kr.astra.equipment.dto.EquipmentInputs.UsageInput(null, null, null, null, null, null,
                Availability.MAINTENANCE, "3월 점검 예정", null, null, null), 1L, OffsetDateTime.now());
        e.updateUsage(new kr.astra.equipment.dto.EquipmentInputs.UsageInput(null, null, null, null, null, null,
                Availability.AVAILABLE), 1L, OffsetDateTime.now());
        assertThat(e.getAvailability()).isEqualTo(Availability.AVAILABLE);
        assertThat(e.getAvailabilityNote()).isEqualTo("3월 점검 예정");
    }
}
