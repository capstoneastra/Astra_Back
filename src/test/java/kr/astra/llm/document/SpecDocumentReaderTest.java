package kr.astra.llm.document;

import static org.assertj.core.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import kr.astra.llm.document.SpecDocumentReader.Kind;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

/** 실제 한글·워드가 저장하는 zip+XML 구조를 작게 만들어 검증합니다. */
class SpecDocumentReaderTest {
    final SpecDocumentReader reader = new SpecDocumentReader(1, 3);

    static byte[] zip(Map<String, byte[]> entries) throws Exception {
        var out = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(out)) {
            for (var e : entries.entrySet()) {
                zip.putNextEntry(new ZipEntry(e.getKey()));
                zip.write(e.getValue());
                zip.closeEntry();
            }
        }
        return out.toByteArray();
    }

    static byte[] utf8(String s) { return s.getBytes(StandardCharsets.UTF_8); }

    /** 표 한 행(항목 | 값)과 문단 두 개가 있는 워드 본문 */
    static byte[] docx(String extraParagraph) throws Exception {
        String body = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>
                <w:p><w:r><w:t>진동시험기 EDS-5000</w:t></w:r></w:p>
                <w:p><w:r><w:t xml:space="preserve">제조사: </w:t></w:r><w:r><w:t>(주)팜테크</w:t></w:r></w:p>
                <w:tbl><w:tr><w:tc><w:p><w:r><w:t>주파수 범위</w:t></w:r></w:p></w:tc><w:tc><w:p><w:r><w:t>5~2,000 Hz</w:t></w:r></w:p></w:tc></w:tr></w:tbl>
                <w:p><w:r><w:delText>지운 글자</w:delText></w:r></w:p>
                %s
                </w:body></w:document>""".formatted(extraParagraph);
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("[Content_Types].xml", utf8("<Types/>"));
        entries.put("word/document.xml", utf8(body));
        return zip(entries);
    }

    @Test void pdfIsPassedThroughForTheModelToRead() {
        byte[] pdf = utf8("%PDF-1.7\n1 0 obj << /Type /Page >> endobj\n2 0 obj << /Type /Pages >> endobj");
        var doc = reader.read(new MockMultipartFile("file", "C:\\docs\\사양서.pdf", "application/pdf", pdf));
        assertThat(doc.kind()).isEqualTo(Kind.PDF);
        assertThat(doc.pdf()).isEqualTo(pdf);
        assertThat(doc.text()).isNull();
        assertThat(doc.fileName()).isEqualTo("사양서.pdf"); // 경로는 빼고 이름만
    }

    @Test void encryptedOrTooLongPdfIsRejectedBeforeAnyAiCall() {
        assertInvalid(utf8("%PDF-1.4\ntrailer << /Encrypt 5 0 R >>"), "암호");
        String fourPages = "%PDF-1.4\n" + "<< /Type /Page >>\n".repeat(4);
        assertInvalid(utf8(fourPages), "3쪽 이하");
    }

    @Test void docxTextKeepsTableRowsOnOneLineAndSkipsDeletedText() throws Exception {
        var doc = reader.read("spec.docx", docx(""));
        assertThat(doc.kind()).isEqualTo(Kind.DOCX);
        assertThat(doc.text()).contains("진동시험기 EDS-5000", "제조사: (주)팜테크", "주파수 범위 | 5~2,000 Hz")
                .doesNotContain("지운 글자");
        assertThat(doc.pdf()).isNull();
        assertThat(doc.truncated()).isFalse();
    }

    @Test void hwpxSectionsAreReadInOrder() throws Exception {
        String ns = "xmlns:hp=\"http://www.hancom.co.kr/hwpml/2011/paragraph\" xmlns:hs=\"http://www.hancom.co.kr/hwpml/2011/section\"";
        Map<String, byte[]> entries = new LinkedHashMap<>();
        entries.put("mimetype", utf8("application/hwp+zip"));
        // zip 안 순서가 뒤바뀌어도 section 번호 순서로 읽음
        entries.put("Contents/section1.xml", utf8("<hs:sec " + ns + "><hp:p><hp:run><hp:t>최대 가진력 44.5 kN</hp:t></hp:run></hp:p></hs:sec>"));
        entries.put("Contents/section0.xml", utf8("<hs:sec " + ns + "><hp:p><hp:run><hp:t>환경시험 챔버</hp:t></hp:run></hp:p>"
                + "<hp:p><hp:run><hp:tbl><hp:tr><hp:tc><hp:subList><hp:p><hp:run><hp:t>온도</hp:t></hp:run></hp:p></hp:subList></hp:tc>"
                + "<hp:tc><hp:subList><hp:p><hp:run><hp:t>-70 ~ 180 ℃</hp:t></hp:run></hp:p></hp:subList></hp:tc></hp:tr></hp:tbl></hp:run></hp:p></hs:sec>"));
        var doc = reader.read("spec.hwpx", zip(entries));
        assertThat(doc.kind()).isEqualTo(Kind.HWPX);
        assertThat(doc.text()).contains("환경시험 챔버", "온도 | -70 ~ 180 ℃", "최대 가진력 44.5 kN");
        assertThat(doc.text().indexOf("환경시험 챔버")).isLessThan(doc.text().indexOf("최대 가진력"));
    }

    @Test void legacyBinaryHwpAndUnknownFormatsGetAGuidingMessage() throws Exception {
        byte[] ole = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1, 0, 0};
        assertInvalid(ole, "구형 한글(HWP)");
        assertInvalid(utf8("그냥 글자 파일"), "PDF, HWPX(한글), DOCX(워드)");
        // 엑셀(xlsx)처럼 본문이 없는 zip
        assertInvalid(zip(Map.of("xl/workbook.xml", utf8("<workbook/>"))), "PDF, HWPX(한글), DOCX(워드)");
        assertInvalid(utf8("PK\u0003\u0004 망가진 zip"), "PDF로 저장해 올려 주세요");
    }

    @Test void emptyMissingOrOversizedFilesAreRejected() {
        assertThatThrownBy(() -> reader.read(null)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> reader.read(new MockMultipartFile("file", "a.pdf", "application/pdf", new byte[0])))
                .hasMessageContaining("선택");
        byte[] big = new byte[1024 * 1024 + 1];
        System.arraycopy(utf8("%PDF-1.4"), 0, big, 0, 8);
        assertThatThrownBy(() -> reader.read(new MockMultipartFile("file", "a.pdf", "application/pdf", big)))
                .hasMessageContaining("1MB 이하");
    }

    @Test void documentWithoutTextAsksForPdf() throws Exception {
        assertInvalid(zip(Map.of("word/document.xml", utf8("<w:document xmlns:w=\"w\"><w:body/></w:document>"))), "글자를 찾지 못했습니다");
    }

    @Test void zipBombIsStoppedWhileUnzipping() throws Exception {
        // 0 으로 채운 51MB 는 수십 KB 로 압축됨. 풀린 크기 상한(50MB)에서 멈춰야 함
        var out = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry("word/media/padding.bin"));
            byte[] zeros = new byte[1024 * 1024];
            for (int i = 0; i < 51; i++) zip.write(zeros);
            zip.closeEntry();
        }
        assertThat(out.size()).isLessThan(1024 * 1024);
        assertInvalid(out.toByteArray(), "손상");
    }

    @Test void externalEntitiesAreNeverResolved() throws Exception {
        var secret = java.nio.file.Files.createTempFile("astra-xxe", ".txt");
        java.nio.file.Files.writeString(secret, "SECRET-CONTENT");
        try {
            String xml = "<?xml version=\"1.0\"?><!DOCTYPE d [<!ENTITY x SYSTEM \"" + secret.toUri() + "\">]>"
                    + "<w:document xmlns:w=\"w\"><w:body><w:p><w:r><w:t>사양 &x;</w:t></w:r></w:p></w:body></w:document>";
            byte[] file = zip(Map.of("word/document.xml", utf8(xml)));
            try {
                assertThat(reader.read("x.docx", file).text()).doesNotContain("SECRET-CONTENT");
            } catch (BusinessException e) {
                assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED); // 엔티티를 거부해도 됨
            }
        } finally {
            java.nio.file.Files.deleteIfExists(secret);
        }
    }

    @Test void veryLongTextIsCutAndFlagged() throws Exception {
        String paragraph = "<w:p><w:r><w:t>" + "가".repeat(1000) + "</w:t></w:r></w:p>";
        var doc = reader.read("long.docx", docx(paragraph.repeat(70)));
        assertThat(doc.truncated()).isTrue();
        assertThat(doc.text().length()).isLessThanOrEqualTo(SpecDocumentReader.MAX_TEXT_CHARS);
    }

    private void assertInvalid(byte[] bytes, String message) {
        assertThatThrownBy(() -> reader.read("file", bytes)).isInstanceOfSatisfying(BusinessException.class, e -> {
            assertThat(e.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_FAILED);
            assertThat(e.getMessage()).contains(message);
            assertThat(e.getDetails()).isEqualTo(Map.of("field", "file"));
        });
    }
}
