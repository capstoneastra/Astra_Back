package kr.astra.llm.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import kr.astra.global.response.ApiResponse;
import kr.astra.global.security.CurrentUser;
import kr.astra.llm.dto.SpecExtractionResponse;
import kr.astra.llm.service.EquipmentSpecExtractionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "장비 관리")
@RestController
@RequiredArgsConstructor
public class EquipmentSpecExtractionController {
    private final EquipmentSpecExtractionService service;

    @Operation(summary = "사양서로 장비 등록 칸 채우기 (AI)",
            description = "PDF·HWPX·DOCX 사양서에서 장비명·모델·제조사·사양·가능 시험유형 초안을 뽑습니다. 저장하지 않으며 "
                    + "확인 후 POST /equipment 로 등록합니다. 파일은 서버에 남기지 않습니다. 응답까지 최대 90초")
    @PostMapping(value = "/equipment/spec-extractions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<SpecExtractionResponse> extract(@AuthenticationPrincipal CurrentUser user,
                                                       @RequestParam("file") MultipartFile file) {
        return ApiResponse.ok(service.extract(user, file));
    }
}
