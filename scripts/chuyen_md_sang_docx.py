# Script chuyển đổi các file giáo án Markdown (.md) sang Microsoft Word (.docx) bằng thư viện chuẩn Python.
from pathlib import Path
import re
import zipfile
from xml.sax.saxutils import escape

# Thư mục gốc dự án (chứa file Word) và thư mục nguồn chứa toàn bộ file Markdown.
THU_MUC_GOC = Path(__file__).resolve().parent.parent
THU_MUC_MD = THU_MUC_GOC / "nguon-md"

# Mẫu XML khai báo kiểu nội dung cho gói tài liệu Word (.docx).
CONTENT_TYPES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>
"""

# Mẫu XML liên kết gốc của gói .docx tới tài liệu chính.
RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>
"""

# Mẫu XML liên kết từ document.xml tới styles.xml.
DOCUMENT_RELS_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>
"""

# Mẫu XML định nghĩa font chữ và style tiêu đề tiếng Việt cho tài liệu Word.
STYLES_XML = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:docDefaults>
    <w:rPrDefault>
      <w:rPr>
        <w:rFonts w:ascii="Segoe UI" w:hAnsi="Segoe UI" w:cs="Segoe UI"/>
        <w:sz w:val="22"/>
        <w:szCs w:val="22"/>
        <w:color w:val="1F2937"/>
      </w:rPr>
    </w:rPrDefault>
    <w:pPrDefault>
      <w:pPr>
        <w:spacing w:after="120" w:line="276" w:lineRule="auto"/>
      </w:pPr>
    </w:pPrDefault>
  </w:docDefaults>
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal">
    <w:name w:val="Normal"/>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading1">
    <w:name w:val="heading 1"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:spacing w:before="240" w:after="140"/></w:pPr>
    <w:rPr><w:b/><w:color w:val="1E3A8A"/><w:sz w:val="36"/><w:szCs w:val="36"/></w:rPr>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading2">
    <w:name w:val="heading 2"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:spacing w:before="220" w:after="100"/></w:pPr>
    <w:rPr><w:b/><w:color w:val="1D4ED8"/><w:sz w:val="28"/><w:szCs w:val="28"/></w:rPr>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading3">
    <w:name w:val="heading 3"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:spacing w:before="180" w:after="80"/></w:pPr>
    <w:rPr><w:b/><w:color w:val="0F766E"/><w:sz w:val="24"/><w:szCs w:val="24"/></w:rPr>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading4">
    <w:name w:val="heading 4"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:spacing w:before="140" w:after="60"/></w:pPr>
    <w:rPr><w:b/><w:color w:val="334155"/><w:sz w:val="22"/><w:szCs w:val="22"/></w:rPr>
  </w:style>
</w:styles>
"""


# Tạo một phần tử văn bản (<w:r>) có định dạng in đậm, in nghiêng hoặc code nội tuyến.
def tao_run_xml(van_ban: str, in_dam: bool = False, in_nghieng: bool = False, la_code: bool = False) -> str:
    if not van_ban:
        return ""

    thuoc_tinh = []
    if in_dam:
        thuoc_tinh.append("<w:b/>")
    if in_nghieng:
        thuoc_tinh.append("<w:i/>")
    if la_code:
        thuoc_tinh.append('<w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/>')
        thuoc_tinh.append('<w:sz w:val="20"/><w:szCs w:val="20"/>')
        thuoc_tinh.append('<w:shd w:val="clear" w:color="auto" w:fill="EEF2F7"/>')
        thuoc_tinh.append('<w:color w:val="B91C1C"/>')

    rpr_xml = f"<w:rPr>{''.join(thuoc_tinh)}</w:rPr>" if thuoc_tinh else ""
    van_ban_an_toan = escape(van_ban)
    return f'<w:r>{rpr_xml}<w:t xml:space="preserve">{van_ban_an_toan}</w:t></w:r>'


# Phân tích định dạng nội tuyến Markdown (**đậm**, *nghiêng*, `code`, [link](url)) thành chuỗi <w:r>.
def phan_tich_noi_tuyen(dong: str) -> str:
    # Chuẩn hóa link Markdown [nhãn](đích) thành văn bản dễ đọc trong Word.
    def thay_the_link(khop: re.Match) -> str:
        nhan = khop.group(1)
        dich = khop.group(2)
        if dich.startswith("http://") or dich.startswith("https://"):
            return f"{nhan} ({dich})"
        return nhan

    dong_sach = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", thay_the_link, dong)

    # Tách lần lượt theo mẫu code nội tuyến, in đậm và in nghiêng.
    mau_token = re.compile(r"(`[^`]+`|\*\*[^*]+\*\*|\*[^*]+\*)")
    cac_phan = []
    vi_tri_cuoi = 0

    for khop in mau_token.finditer(dong_sach):
        if khop.start() > vi_tri_cuoi:
            cac_phan.append(tao_run_xml(dong_sach[vi_tri_cuoi:khop.start()]))

        chuoi_khop = khop.group(0)
        if chuoi_khop.startswith("`") and chuoi_khop.endswith("`"):
            cac_phan.append(tao_run_xml(chuoi_khop[1:-1], la_code=True))
        elif chuoi_khop.startswith("**") and chuoi_khop.endswith("**"):
            cac_phan.append(tao_run_xml(chuoi_khop[2:-2], in_dam=True))
        elif chuoi_khop.startswith("*") and chuoi_khop.endswith("*"):
            cac_phan.append(tao_run_xml(chuoi_khop[1:-1], in_nghieng=True))

        vi_tri_cuoi = khop.end()

    if vi_tri_cuoi < len(dong_sach):
        cac_phan.append(tao_run_xml(dong_sach[vi_tri_cuoi:]))

    return "".join(cac_phan)


# Tạo đoạn văn Word (<w:p>) thông thường, tiêu đề, danh sách hoặc trích dẫn.
def tao_doan_van_xml(noi_dung_md: str, style_id: str = "", thut_trai: int = 0, la_trich_dan: bool = False) -> str:
    cac_ppr = []
    if style_id:
        cac_ppr.append(f'<w:pStyle w:val="{style_id}"/>')
    if thut_trai > 0:
        cac_ppr.append(f'<w:ind w:left="{thut_trai}"/>')
    if la_trich_dan:
        cac_ppr.append('<w:ind w:left="360"/>')
        cac_ppr.append(
            '<w:pBdr><w:left w:val="single" w:sz="18" w:space="8" w:color="2563EB"/></w:pBdr>'
        )
        cac_ppr.append('<w:shd w:val="clear" w:color="auto" w:fill="EFF6FF"/>')

    ppr_xml = f"<w:pPr>{''.join(cac_ppr)}</w:pPr>" if cac_ppr else ""
    runs_xml = phan_tich_noi_tuyen(noi_dung_md)
    return f"<w:p>{ppr_xml}{runs_xml}</w:p>"


# Tạo khung khối code (<w:p>) dùng font Consolas và nền xám nhạt.
def tao_khoi_code_xml(cac_dong_code: list[str]) -> str:
    cac_doan = []
    tong_dong = len(cac_dong_code)

    for chi_so, dong_code in enumerate(cac_dong_code):
        # Giữ khoảng cách sát nhau giữa các dòng trong cùng một khối code.
        khoang_truoc = "100" if chi_so == 0 else "0"
        khoang_sau = "120" if chi_so == tong_dong - 1 else "0"
        van_ban_an_toan = escape(dong_code if dong_code else " ")

        doan = (
            "<w:p>"
            "<w:pPr>"
            f'<w:spacing w:before="{khoang_truoc}" w:after="{khoang_sau}" w:line="240" w:lineRule="auto"/>'
            '<w:ind w:left="240" w:right="240"/>'
            '<w:shd w:val="clear" w:color="auto" w:fill="F3F4F6"/>'
            '<w:pBdr><w:left w:val="single" w:sz="8" w:space="6" w:color="9CA3AF"/></w:pBdr>'
            "</w:pPr>"
            "<w:r>"
            "<w:rPr>"
            '<w:rFonts w:ascii="Consolas" w:hAnsi="Consolas" w:cs="Consolas"/>'
            '<w:sz w:val="19"/><w:szCs w:val="19"/>'
            '<w:color w:val="111827"/>'
            "</w:rPr>"
            f'<w:t xml:space="preserve">{van_ban_an_toan}</w:t>'
            "</w:r>"
            "</w:p>"
        )
        cac_doan.append(doan)

    return "".join(cac_doan)


# Tạo đường kẻ ngang phân tách các mục lớn trong tài liệu Word.
def tao_duong_ke_ngang_xml() -> str:
    return (
        "<w:p>"
        "<w:pPr>"
        '<w:pBdr><w:bottom w:val="single" w:sz="6" w:space="4" w:color="CBD5E1"/></w:pBdr>'
        '<w:spacing w:before="80" w:after="140"/>'
        "</w:pPr>"
        "</w:p>"
    )


# Kiểm tra xem một dòng Markdown có phải dòng phân tách tiêu đề bảng (| :--- | :---: |) hay không.
def la_dong_phan_cach_bang(dong: str) -> bool:
    sach = dong.strip().strip("|").replace(" ", "")
    if not sach:
        return False
    cac_cot = sach.split("|")
    return all(re.fullmatch(r":?-{2,}:?", cot) is not None for cot in cac_cot)


# Tạo bảng Word (<w:tbl>) hoàn chỉnh từ danh sách các dòng bảng Markdown.
def tao_bang_xml(cac_dong_bang: list[str]) -> str:
    hang_hop_le = []
    for dong in cac_dong_bang:
        if la_dong_phan_cach_bang(dong):
            continue
        cac_o = [o.strip() for o in dong.strip().strip("|").split("|")]
        hang_hop_le.append(cac_o)

    if not hang_hop_le:
        return ""

    so_cot = max(len(hang) for hang in hang_hop_le)
    cac_hang_xml = []

    for chi_so_hang, hang in enumerate(hang_hop_le):
        la_tieu_de = chi_so_hang == 0
        cac_o_xml = []

        for chi_so_cot in range(so_cot):
            gia_tri = hang[chi_so_cot] if chi_so_cot < len(hang) else ""
            nen_o = '<w:shd w:val="clear" w:color="auto" w:fill="E2E8F0"/>' if la_tieu_de else ""
            noi_dung_o = f"**{gia_tri}**" if (la_tieu_de and not gia_tri.startswith("**")) else gia_tri
            runs = phan_tich_noi_tuyen(noi_dung_o)

            o_xml = (
                "<w:tc>"
                "<w:tcPr>"
                f"{nen_o}"
                '<w:tcMar><w:top w:w="80" w:type="dxa"/><w:bottom w:w="80" w:type="dxa"/>'
                '<w:left w:w="120" w:type="dxa"/><w:right w:w="120" w:type="dxa"/></w:tcMar>'
                "</w:tcPr>"
                f'<w:p><w:pPr><w:spacing w:before="20" w:after="20"/></w:pPr>{runs}</w:p>'
                "</w:tc>"
            )
            cac_o_xml.append(o_xml)

        cac_hang_xml.append(f"<w:tr>{''.join(cac_o_xml)}</w:tr>")

    return (
        "<w:tbl>"
        "<w:tblPr>"
        '<w:tblW w:w="5000" w:type="pct"/>'
        "<w:tblBorders>"
        '<w:top w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:bottom w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:left w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:right w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:insideH w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        '<w:insideV w:val="single" w:sz="4" w:space="0" w:color="CBD5E1"/>'
        "</w:tblBorders>"
        "</w:tblPr>"
        f"{''.join(cac_hang_xml)}"
        "</w:tbl>"
        '<w:p><w:pPr><w:spacing w:after="100"/></w:pPr></w:p>'
    )


# Chuyển toàn bộ nội dung một file Markdown sang phần thân XML của word/document.xml.
def chuyen_markdown_sang_body_xml(noi_dung_md: str) -> str:
    cac_dong = noi_dung_md.splitlines()
    ket_qua = []
    chi_so = 0
    tong_dong = len(cac_dong)

    # Duyệt từng dòng để gom khối code, bảng, tiêu đề, danh sách và đoạn văn.
    while chi_so < tong_dong:
        dong = cac_dong[chi_so]
        dong_cat = dong.strip()

        # Bỏ qua các thẻ HTML details/summary thuần cấu trúc, giữ tiêu đề summary để đọc trong Word.
        if dong_cat in ("<details>", "</details>"):
            chi_so += 1
            continue
        khop_summary = re.fullmatch(r"<summary>(.*)</summary>", dong_cat)
        if khop_summary:
            ket_qua.append(tao_doan_van_xml(f"**{khop_summary.group(1)}**"))
            chi_so += 1
            continue

        # Xử lý khối code được bao bởi ```.
        if dong_cat.startswith("```"):
            cac_dong_code = []
            chi_so += 1
            while chi_so < tong_dong and not cac_dong[chi_so].strip().startswith("```"):
                cac_dong_code.append(cac_dong[chi_so])
                chi_so += 1
            ket_qua.append(tao_khoi_code_xml(cac_dong_code))
            chi_so += 1
            continue

        # Xử lý bảng Markdown.
        if dong_cat.startswith("|") and dong_cat.endswith("|"):
            cac_dong_bang = []
            while chi_so < tong_dong and cac_dong[chi_so].strip().startswith("|"):
                cac_dong_bang.append(cac_dong[chi_so])
                chi_so += 1
            ket_qua.append(tao_bang_xml(cac_dong_bang))
            continue

        # Bỏ qua dòng trống liên tiếp.
        if not dong_cat:
            chi_so += 1
            continue

        # Xử lý đường kẻ ngang ---.
        if re.fullmatch(r"-{3,}", dong_cat):
            ket_qua.append(tao_duong_ke_ngang_xml())
            chi_so += 1
            continue

        # Xử lý tiêu đề Heading 1 đến Heading 4.
        khop_heading = re.match(r"^(#{1,4})\s+(.*)$", dong_cat)
        if khop_heading:
            cap_do = len(khop_heading.group(1))
            tieu_de = khop_heading.group(2).strip()
            ket_qua.append(tao_doan_van_xml(tieu_de, style_id=f"Heading{cap_do}"))
            chi_so += 1
            continue

        # Xử lý khối trích dẫn (> ...).
        if dong_cat.startswith(">"):
            noi_dung_trich_dan = dong_cat.lstrip(">").strip()
            ket_qua.append(tao_doan_van_xml(noi_dung_trich_dan, la_trich_dan=True))
            chi_so += 1
            continue

        # Xử lý checklist và danh sách gạch đầu dòng.
        so_khoang_trang_dau = len(dong) - len(dong.lstrip(" "))
        thut_le = 360 + (so_khoang_trang_dau // 2) * 240

        if dong_cat.startswith("- [ ] "):
            ket_qua.append(tao_doan_van_xml("☐ " + dong_cat[6:], thut_trai=thut_le))
            chi_so += 1
            continue
        if dong_cat.startswith("- [x] ") or dong_cat.startswith("- [X] "):
            ket_qua.append(tao_doan_van_xml("☑ " + dong_cat[6:], thut_trai=thut_le))
            chi_so += 1
            continue
        if dong_cat.startswith("- ") or dong_cat.startswith("* "):
            ket_qua.append(tao_doan_van_xml("• " + dong_cat[2:], thut_trai=thut_le))
            chi_so += 1
            continue

        # Xử lý danh sách đánh số (1. , 2. ...).
        if re.match(r"^\d+\.\s+", dong_cat):
            ket_qua.append(tao_doan_van_xml(dong_cat, thut_trai=thut_le))
            chi_so += 1
            continue

        # Xử lý đoạn văn thông thường.
        ket_qua.append(tao_doan_van_xml(dong_cat))
        chi_so += 1

    return "".join(ket_qua)


# Đóng gói nội dung XML thành file Microsoft Word (.docx) hoàn chỉnh.
def ghi_file_docx(duong_dan_md: Path, duong_dan_docx: Path) -> None:
    noi_dung_md = duong_dan_md.read_text(encoding="utf-8")
    than_tai_lieu = chuyen_markdown_sang_body_xml(noi_dung_md)

    document_xml = (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">'
        "<w:body>"
        f"{than_tai_lieu}"
        '<w:sectPr><w:pgSz w:w="11906" w:h="16838"/>'
        '<w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134"/></w:sectPr>'
        "</w:body>"
        "</w:document>"
    )

    duong_dan_docx.parent.mkdir(parents=True, exist_ok=True)

    # Ghi các thành phần OpenXML vào file nén chuẩn .docx.
    with zipfile.ZipFile(duong_dan_docx, "w", compression=zipfile.ZIP_DEFLATED) as tep_zip:
        tep_zip.writestr("[Content_Types].xml", CONTENT_TYPES_XML)
        tep_zip.writestr("_rels/.rels", RELS_XML)
        tep_zip.writestr("word/_rels/document.xml.rels", DOCUMENT_RELS_XML)
        tep_zip.writestr("word/styles.xml", STYLES_XML)
        tep_zip.writestr("word/document.xml", document_xml)


# Tìm toàn bộ file Markdown trong nguon-md/ và xuất thẳng file .docx ra thư mục gốc và từng thư mục level.
def chuyen_toan_bo_giao_an() -> list[Path]:
    danh_sach_cap = [
        (THU_MUC_MD / "README.md", THU_MUC_GOC / "00-Lo-Trinh-Tong-The.docx"),
        (THU_MUC_MD / "NGUON_THAM_KHAO.md", THU_MUC_GOC / "00-Nguon-Tham-Khao.docx"),
    ]

    # Quét tự động tất cả thư mục level-XX-* bên trong nguon-md/.
    for thu_muc_level in sorted(THU_MUC_MD.glob("level-*")):
        if not thu_muc_level.is_dir():
            continue
        for file_md in sorted(thu_muc_level.glob("*.md")):
            file_docx = THU_MUC_GOC / thu_muc_level.name / f"{file_md.stem}.docx"
            danh_sach_cap.append((file_md, file_docx))

    cac_file_da_tao = []
    for file_md, file_docx in danh_sach_cap:
        if file_md.exists():
            try:
                ghi_file_docx(file_md, file_docx)
                cac_file_da_tao.append(file_docx)
                print(f"Da xuat: {file_docx.relative_to(THU_MUC_GOC)}")
            except PermissionError:
                # Bỏ qua file đang mở trong Word để tiếp tục xuất các file còn lại.
                print(f"[BO QUA - DANG MO] {file_docx.relative_to(THU_MUC_GOC)}")

    return cac_file_da_tao


if __name__ == "__main__":
    chuyen_toan_bo_giao_an()
