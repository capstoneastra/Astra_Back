package kr.astra.llm.document;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import kr.astra.global.exception.BusinessException;
import kr.astra.global.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 장비 사양서 파일을 AI 가 읽을 형태로 바꿉니다. 파일은 디스크에 저장하지 않고 메모리에서만 다룹니다.
 * <ul>
 *   <li>PDF: 그대로 AI 에 보냄 (표·스캔본도 AI 가 직접 읽음)</li>
 *   <li>HWPX(한글 2014+)·DOCX: zip 안의 본문 XML 에서 글자만 뽑음 (그림·도형 속 글자는 빠질 수 있음)</li>
 *   <li>구형 HWP·DOC(바이너리)·그 외: 400 + "PDF 로 저장해 올려 달라" 안내</li>
 * </ul>
 * 형식은 확장자가 아니라 파일 앞부분(매직 바이트)과 zip 안 구성으로 판단합니다.
 */
@Component
public class SpecDocumentReader {
    public enum Kind { PDF, HWPX, DOCX }

    /** @param pdf PDF 원본 (PDF 일 때만) @param text 뽑은 본문 (HWPX·DOCX 일 때만) @param truncated 본문이 길어 앞부분만 썼는지 */
    public record SpecDocument(Kind kind, String fileName, byte[] pdf, String text, boolean truncated) {}

    /** AI 에 보낼 본문 글자 수 상한 (약 3만 토큰) */
    static final int MAX_TEXT_CHARS = 60_000;
    /** zip 을 풀었을 때 전체 크기·항목 수 상한 (압축 폭탄 방지) */
    static final long MAX_UNZIPPED_BYTES = 50L * 1024 * 1024;
    static final int MAX_ZIP_ENTRIES = 5_000;
    private static final byte[] ZIP = {'P', 'K', 3, 4};
    private static final byte[] OLE = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0, (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
    private static final Pattern HWPX_SECTION = Pattern.compile("Contents/section(\\d+)\\.xml");
    private static final String DOCX_BODY = "word/document.xml";
    /** 페이지 객체 (/Type /Pages 는 제외). 압축된 객체 스트림 안의 페이지는 세지 못하므로 확인될 때만 검사 */
    private static final Pattern PDF_PAGE = Pattern.compile("/Type\\s*/Page(?![A-Za-z])");

    private final long maxBytes;
    private final int maxPdfPages;

    @Autowired
    public SpecDocumentReader(@Value("${astra.ai.spec-extraction.max-file-mb:10}") long maxFileMb,
            @Value("${astra.ai.spec-extraction.max-pdf-pages:100}") int maxPdfPages) {
        this.maxBytes = maxFileMb * 1024 * 1024;
        this.maxPdfPages = maxPdfPages;
    }

    public SpecDocument read(MultipartFile file) {
        if (file == null || file.isEmpty()) throw invalid("사양서 파일을 선택해 주세요.");
        if (file.getSize() > maxBytes) throw invalid("사양서 파일은 " + (maxBytes / 1024 / 1024) + "MB 이하만 올릴 수 있습니다.");
        byte[] bytes;
        try { bytes = file.getBytes(); }
        catch (IOException e) { throw invalid("파일을 읽을 수 없습니다. 다시 올려 주세요."); }
        return read(file.getOriginalFilename(), bytes);
    }

    SpecDocument read(String originalName, byte[] bytes) {
        String name = cleanName(originalName);
        if (bytes.length > maxBytes) throw invalid("사양서 파일은 " + (maxBytes / 1024 / 1024) + "MB 이하만 올릴 수 있습니다.");
        if (isPdf(bytes)) return pdf(name, bytes);
        if (startsWith(bytes, ZIP)) return zipped(name, bytes);
        if (startsWith(bytes, OLE)) throw invalid("구형 한글(HWP)·워드(DOC) 파일은 읽을 수 없습니다. "
                + "한글·워드에서 PDF(또는 HWPX·DOCX)로 저장한 뒤 올려 주세요.");
        throw unsupported();
    }

    // ------------------------------------------------------------ PDF

    private SpecDocument pdf(String name, byte[] bytes) {
        String raw = new String(bytes, StandardCharsets.ISO_8859_1);
        if (raw.contains("/Encrypt")) throw invalid("암호가 걸린 PDF는 읽을 수 없습니다. 암호를 해제한 뒤 올려 주세요.");
        Matcher pages = PDF_PAGE.matcher(raw);
        int count = 0;
        while (pages.find()) {
            if (++count > maxPdfPages) throw invalid("PDF는 " + maxPdfPages + "쪽 이하만 읽을 수 있습니다. 사양이 있는 쪽만 저장해 올려 주세요.");
        }
        return new SpecDocument(Kind.PDF, name, bytes, null, false);
    }

    /** PDF 규격상 머리글(%PDF-)은 앞 1024바이트 안에 있으면 됨 */
    private static boolean isPdf(byte[] bytes) {
        int limit = Math.min(bytes.length, 1024) - 5;
        for (int i = 0; i <= limit; i++) {
            if (bytes[i] == '%' && bytes[i + 1] == 'P' && bytes[i + 2] == 'D' && bytes[i + 3] == 'F' && bytes[i + 4] == '-') return true;
        }
        return false;
    }

    // ------------------------------------------------------------ HWPX · DOCX

    private SpecDocument zipped(String name, byte[] bytes) {
        byte[] docx = null;
        SortedMap<Integer, byte[]> sections = new TreeMap<>();
        long total = 0;
        int entries = 0;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (++entries > MAX_ZIP_ENTRIES) throw damaged();
                // 필요 없는 항목도 끝까지 읽어 풀린 크기를 셈 (압축 폭탄이면 여기서 멈춤)
                byte[] data = readLimited(zip, MAX_UNZIPPED_BYTES - total);
                total += data.length;
                String entryName = entry.getName();
                Matcher section = HWPX_SECTION.matcher(entryName);
                if (DOCX_BODY.equals(entryName)) docx = data;
                else if (section.matches()) sections.put(Integer.parseInt(section.group(1)), data);
            }
        } catch (IOException | IllegalArgumentException e) {
            throw damaged();
        }
        Kind kind;
        StringBuilder text = new StringBuilder();
        boolean truncated;
        if (docx != null) {
            kind = Kind.DOCX;
            truncated = extract(docx, text);
        } else if (!sections.isEmpty()) {
            kind = Kind.HWPX;
            truncated = false;
            for (byte[] section : sections.values()) {
                if (extract(section, text)) { truncated = true; break; }
                text.append('\n');
            }
        } else throw unsupported();
        String clean = tidy(text);
        if (clean.isBlank()) throw invalid("문서에서 글자를 찾지 못했습니다. 그림으로 된 사양서라면 PDF로 저장해 올려 주세요.");
        if (clean.length() > MAX_TEXT_CHARS) { clean = clean.substring(0, MAX_TEXT_CHARS); truncated = true; }
        return new SpecDocument(kind, name, null, clean, truncated);
    }

    private static byte[] readLimited(InputStream in, long remaining) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int n;
        while ((n = in.read(buffer)) != -1) {
            remaining -= n;
            if (remaining < 0) throw new IOException("zip too large");
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    /**
     * 본문 XML 에서 글자 요소(t: DOCX w:t, HWPX hp:t)만 모음. 문단(p) 끝은 줄바꿈,
     * 표 칸(tc)은 " | " 로 이어 한 행(tr)을 한 줄로 만듦 (사양표의 "항목 | 값" 이 한 줄에 남게).
     * DTD·외부 엔티티는 읽지 않음 (XXE 방지).
     * @return 글자 수 상한을 넘어 중간에 멈췄으면 true
     */
    private static boolean extract(byte[] xml, StringBuilder out) {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        XMLStreamReader reader = null;
        try {
            reader = factory.createXMLStreamReader(new ByteArrayInputStream(xml));
            int textDepth = 0, cellDepth = 0;
            while (reader.hasNext()) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    switch (reader.getLocalName()) {
                        case "t" -> textDepth++;
                        case "tc" -> cellDepth++;
                        case "tab" -> out.append(' ');
                        case "br", "lineBreak" -> out.append(cellDepth > 0 ? ' ' : '\n');
                        default -> { }
                    }
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    switch (reader.getLocalName()) {
                        case "t" -> textDepth = Math.max(0, textDepth - 1);
                        case "p" -> out.append(cellDepth > 0 ? ' ' : '\n');
                        case "tc" -> { cellDepth = Math.max(0, cellDepth - 1); out.append(" | "); }
                        case "tr" -> out.append('\n');
                        default -> { }
                    }
                } else if ((event == XMLStreamConstants.CHARACTERS || event == XMLStreamConstants.CDATA) && textDepth > 0) {
                    out.append(reader.getText());
                }
                if (out.length() > MAX_TEXT_CHARS * 2) return true; // 정리(공백 줄이기) 전 기준이라 넉넉히
            }
            return false;
        } catch (XMLStreamException e) {
            throw damaged();
        } finally {
            if (reader != null) try { reader.close(); } catch (XMLStreamException ignored) { }
        }
    }

    /** 줄마다 공백을 하나로 줄이고, 빈 줄·행 끝의 빈 칸 구분자를 정리 */
    private static String tidy(CharSequence raw) {
        StringBuilder out = new StringBuilder();
        for (String line : raw.toString().replace(' ', ' ').split("\n")) {
            String clean = line.replaceAll("[ \\t\\x0B\\f\\r]+", " ").replaceAll("( ?\\| ?)+$", "").strip();
            if (clean.isEmpty() || clean.equals("|")) continue;
            out.append(clean).append('\n');
        }
        return out.toString().strip();
    }

    // ------------------------------------------------------------ 공통

    private static boolean startsWith(byte[] bytes, byte[] magic) {
        if (bytes.length < magic.length) return false;
        for (int i = 0; i < magic.length; i++) if (bytes[i] != magic[i]) return false;
        return true;
    }

    /** 경로·제어문자를 뺀 파일 이름 (응답에 그대로 돌려줌) */
    private static String cleanName(String original) {
        if (original == null || original.isBlank()) return "사양서";
        String name = original.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).replaceAll("\\p{Cntrl}", "").strip();
        if (name.isEmpty()) return "사양서";
        return name.length() > 200 ? name.substring(0, 200) : name;
    }

    private static BusinessException unsupported() {
        return invalid("PDF, HWPX(한글), DOCX(워드) 사양서만 읽을 수 있습니다. 다른 형식은 PDF로 저장해 올려 주세요.");
    }

    private static BusinessException damaged() {
        return invalid("파일이 손상되었거나 읽을 수 없는 형식입니다. PDF로 저장해 올려 주세요.");
    }

    private static BusinessException invalid(String message) {
        return new BusinessException(ErrorCode.VALIDATION_FAILED, message, Map.of("field", "file"));
    }
}
