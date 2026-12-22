#!/usr/bin/env python3
"""Convert RUNBOOK.md to a Word .docx (stdlib only)."""
import re
import sys
import zipfile
from pathlib import Path
from typing import Optional
from xml.sax.saxutils import escape


W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"


def inline_md_to_runs(text: str) -> str:
    """Return w:r elements for bold (**), code (`), and plain text."""
    parts: list[tuple[str, str]] = []
    i = 0
    while i < len(text):
        if text.startswith("**", i):
            j = text.find("**", i + 2)
            if j != -1:
                parts.append(("bold", text[i + 2 : j]))
                i = j + 2
                continue
        if text[i] == "`":
            j = text.find("`", i + 1)
            if j != -1:
                parts.append(("code", text[i + 1 : j]))
                i = j + 1
                continue
        if text[i] == "*":
            j = text.find("*", i + 1)
            if j != -1:
                parts.append(("italic", text[i + 1 : j]))
                i = j + 1
                continue
        j = i + 1
        while j < len(text):
            if text.startswith("**", j) or text[j] == "`" or text[j] == "*":
                break
            j += 1
        parts.append(("plain", text[i:j]))
        i = j

    runs = []
    for kind, segment in parts:
        if not segment:
            continue
        t = escape(segment)
        if kind == "bold":
            runs.append(
                f'<w:r><w:rPr><w:b/></w:rPr><w:t xml:space="preserve">{t}</w:t></w:r>'
            )
        elif kind == "italic":
            runs.append(
                f'<w:r><w:rPr><w:i/></w:rPr><w:t xml:space="preserve">{t}</w:t></w:r>'
            )
        elif kind == "code":
            runs.append(
                f'<w:r><w:rPr><w:rFonts w:ascii="Courier New" w:hAnsi="Courier New"/>'
                f'<w:sz w:val="20"/></w:rPr><w:t xml:space="preserve">{t}</w:t></w:r>'
            )
        else:
            runs.append(f'<w:r><w:t xml:space="preserve">{t}</w:t></w:r>')
    return "".join(runs) if runs else '<w:r><w:t xml:space="preserve"></w:t></w:r>'


def paragraph(text: str, style: Optional[str] = None) -> str:
    ppr = f"<w:pPr><w:pStyle w:val=\"{style}\"/></w:pPr>" if style else ""
    return f"<w:p>{ppr}{inline_md_to_runs(text)}</w:p>"


def heading(text: str, level: int) -> str:
    style = {1: "Heading1", 2: "Heading2", 3: "Heading3"}.get(level, "Heading3")
    return paragraph(text, style)


def code_block(lines: list[str]) -> str:
    text = escape("\n".join(lines))
    return (
        "<w:p><w:pPr><w:spacing w:before=\"120\" w:after=\"120\"/></w:pPr>"
        f'<w:r><w:rPr><w:rFonts w:ascii="Courier New" w:hAnsi="Courier New"/>'
        f'<w:sz w:val="18"/></w:rPr><w:t xml:space="preserve">{text}</w:t></w:r></w:p>'
    )


def is_table_row(line: str) -> bool:
    s = line.strip()
    return s.startswith("|") and s.endswith("|")


def parse_table_row(line: str) -> list[str]:
    return [c.strip() for c in line.strip().strip("|").split("|")]


def is_separator_row(cells: list[str]) -> bool:
    return all(re.fullmatch(r":?-{3,}:?", c.replace(" ", "")) or c == "" for c in cells)


def table(rows: list[list[str]]) -> str:
    xml = ['<w:tbl><w:tblPr><w:tblW w:w="5000" w:type="pct"/></w:tblPr>']
    for ri, row in enumerate(rows):
        xml.append("<w:tr>")
        for cell in row:
            if ri == 0:
                inner = f"<w:p>{inline_md_to_runs('**' + cell + '**')}</w:p>"
            else:
                inner = f"<w:p>{inline_md_to_runs(cell)}</w:p>"
            xml.append(
                f'<w:tc><w:tcPr><w:tcW w:w="0" w:type="auto"/></w:tcPr>{inner}</w:tc>'
            )
        xml.append("</w:tr>")
    xml.append("</w:tbl>")
    return "".join(xml)


def md_to_document_body(md_path: Path) -> str:
    lines = md_path.read_text(encoding="utf-8").splitlines()
    blocks: list[str] = []
    i = 0
    in_code = False
    code_lines: list[str] = []
    list_items: list[tuple[str, str]] = []  # ('ol'|'ul', text)

    def flush_list():
        nonlocal list_items
        if not list_items:
            return
        for kind, item in list_items:
            num = "1" if kind == "ol" else ""
            ilvl = '<w:numPr><w:ilvl w:val="0"/>'
            if kind == "ol":
                ilvl += '<w:numId w:val="1"/>'
            else:
                ilvl += '<w:numId w:val="2"/>'
            ilvl += "</w:numPr>"
            blocks.append(
                f"<w:p><w:pPr>{ilvl}</w:pPr>{inline_md_to_runs(item)}</w:p>"
            )
        list_items = []

    while i < len(lines):
        raw = lines[i].rstrip()

        if raw.startswith("```"):
            if not in_code:
                flush_list()
                in_code = True
                code_lines = []
            else:
                in_code = False
                blocks.append(code_block(code_lines))
            i += 1
            continue

        if in_code:
            code_lines.append(raw)
            i += 1
            continue

        if raw.strip() == "---":
            flush_list()
            blocks.append("<w:p/>")
            i += 1
            continue

        if is_table_row(raw):
            flush_list()
            table_rows: list[list[str]] = []
            while i < len(lines) and is_table_row(lines[i]):
                table_rows.append(parse_table_row(lines[i]))
                i += 1
            if len(table_rows) > 1 and is_separator_row(table_rows[1]):
                table_rows.pop(1)
            blocks.append(table(table_rows))
            continue

        m = re.match(r"^(#{1,3})\s+(.*)$", raw)
        if m:
            flush_list()
            blocks.append(heading(m.group(2), len(m.group(1))))
            i += 1
            continue

        m = re.match(r"^(\d+)\.\s+(.*)$", raw.strip())
        if m:
            list_items.append(("ol", m.group(2)))
            i += 1
            continue

        m = re.match(r"^-\s+(.*)$", raw.strip())
        if m:
            list_items.append(("ul", m.group(1)))
            i += 1
            continue

        if not raw.strip():
            flush_list()
            i += 1
            continue

        flush_list()
        blocks.append(paragraph(raw.strip()))
        i += 1

    flush_list()
    return "".join(blocks)


def build_docx(body: str, out_path: Path) -> None:
    document_xml = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="{W_NS}"
 xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <w:body>
    {body}
    <w:sectPr>
      <w:pgSz w:w="12240" w:h="15840"/>
      <w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/>
    </w:sectPr>
  </w:body>
</w:document>"""

    content_types = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
  <Override PartName="/word/numbering.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.numbering+xml"/>
</Types>"""

    rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

    doc_rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/numbering" Target="numbering.xml"/>
</Relationships>"""

    styles = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="{W_NS}">
  <w:style w:type="paragraph" w:default="1" w:styleId="Normal">
    <w:name w:val="Normal"/>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading1">
    <w:name w:val="heading 1"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:outlineLvl w:val="0"/></w:pPr>
    <w:rPr><w:b/><w:sz w:val="32"/></w:rPr>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading2">
    <w:name w:val="heading 2"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:outlineLvl w:val="1"/></w:pPr>
    <w:rPr><w:b/><w:sz w:val="28"/></w:rPr>
  </w:style>
  <w:style w:type="paragraph" w:styleId="Heading3">
    <w:name w:val="heading 3"/>
    <w:basedOn w:val="Normal"/>
    <w:pPr><w:outlineLvl w:val="2"/></w:pPr>
    <w:rPr><w:b/><w:sz w:val="24"/></w:rPr>
  </w:style>
</w:styles>"""

    numbering = f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:numbering xmlns:w="{W_NS}">
  <w:abstractNum w:abstractNumId="0">
    <w:lvl w:ilvl="0"><w:start w:val="1"/><w:numFmt w:val="decimal"/><w:lvlText w:val="%1."/><w:lvlJc w:val="left"/></w:lvl>
  </w:abstractNum>
  <w:abstractNum w:abstractNumId="1">
    <w:lvl w:ilvl="0"><w:start w:val="1"/><w:numFmt w:val="bullet"/><w:lvlText w:val="•"/><w:lvlJc w:val="left"/></w:lvl>
  </w:abstractNum>
  <w:num w:numId="1"><w:abstractNumId w:val="0"/></w:num>
  <w:num w:numId="2"><w:abstractNumId w:val="1"/></w:num>
</w:numbering>"""

    with zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("[Content_Types].xml", content_types)
        zf.writestr("_rels/.rels", rels)
        zf.writestr("word/_rels/document.xml.rels", doc_rels)
        zf.writestr("word/document.xml", document_xml)
        zf.writestr("word/styles.xml", styles)
        zf.writestr("word/numbering.xml", numbering)


def main() -> int:
    root = Path(__file__).resolve().parents[1]
    md_path = root / "RUNBOOK.md"
    docx_path = root / "RUNBOOK.docx"
    if len(sys.argv) > 1:
        md_path = Path(sys.argv[1]).resolve()
        docx_path = md_path.with_suffix(".docx")

    body = md_to_document_body(md_path)
    build_docx(body, docx_path)
    print(f"Created: {docx_path}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
