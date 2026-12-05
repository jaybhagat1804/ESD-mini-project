"""
Builds docs/Database_Design.pdf from db-design.template.html.

- draws the UML class diagram as inline SVG
- embeds the real SQL scripts from database/ so the document never drifts from the code
- prints to PDF with headless Chrome / Edge

Usage (from the project root):  python docs/build_pdf.py
"""
import html
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
DB = ROOT / "database"

BROWSERS = [
    r"C:\Program Files\Google\Chrome\Application\chrome.exe",
    r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    "chrome", "msedge", "google-chrome", "chromium",
]

# ---------------------------------------------------------------- class diagram
# (name, x, y, width, attributes)
CLASSES = [
    ("Department", 20, 20, 210, ["- departmentId : Integer", "- name : String {unique}", "- capacity : Integer"]),
    ("Employee", 20, 200, 210, ["- employeeId : Integer", "- firstName : String", "- lastName : String [0..1]",
                                "- email : String {unique}", "- title : String [0..1]", "- photographPath : String [0..1]"]),
    ("Organisation", 290, 20, 210, ["- id : Integer", "- name : String {unique}", "- address : String [0..1]"]),
    ("Placement", 290, 200, 210, ["- id : Integer", "- profile : String", "- description : String [0..1]",
                                  "- intake : Integer", "- minimumGrade : BigDecimal [0..1]"]),
    ("PlacementFilter", 565, 245, 150, ["- id : Integer"]),
    ("Domain", 790, 20, 200, ["- domainId : Integer", "- program : String", "- batch : Integer",
                              "- capacity : Integer", "- qualification : String [0..1]"]),
    ("Specialisation", 790, 370, 200, ["- specialisationId : Integer", "- code : String {unique}", "- name : String",
                                       "- description : String [0..1]", "- year : Integer [0..1]",
                                       "- creditsRequired : Integer [0..1]"]),
]
HEADER_H, LINE_H, PAD = 24, 16, 8


def class_box(name, x, y, w, attrs):
    h = HEADER_H + PAD + LINE_H * len(attrs)
    out = [
        f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="#fff" stroke="#1f2937"/>',
        f'<rect x="{x}" y="{y}" width="{w}" height="{HEADER_H}" fill="#dbeafe" stroke="#1f2937"/>',
        f'<text x="{x + w / 2}" y="{y + 16}" text-anchor="middle" font-weight="bold">{name}</text>',
    ]
    for i, a in enumerate(attrs):
        out.append(f'<text x="{x + 6}" y="{y + HEADER_H + 14 + i * LINE_H}" font-size="10.5">{html.escape(a)}</text>')
    return "\n".join(out)


def label(x, y, text, anchor="start", size=11, italic=False):
    style = ' font-style="italic"' if italic else ""
    return f'<text x="{x}" y="{y}" text-anchor="{anchor}" font-size="{size}"{style}>{html.escape(text)}</text>'


def class_diagram():
    parts = [class_box(*c) for c in CLASSES]
    line = 'stroke="#1f2937" fill="none"'
    parts += [
        # Employee * -- 1 Department
        f'<line x1="125" y1="100" x2="125" y2="200" {line}/>',
        label(131, 116, "1"), label(131, 194, "*"), label(131, 150, "worksIn", italic=True, size=10),
        # Placement * -- 1 Organisation
        f'<line x1="395" y1="100" x2="395" y2="200" {line}/>',
        label(401, 116, "1"), label(401, 194, "*"), label(401, 150, "offeredBy", italic=True, size=10),
        # Placement <>-- PlacementFilter (composition, filled diamond at Placement)
        '<polygon points="500,270 512,264 524,270 512,276" fill="#1f2937"/>',
        f'<line x1="524" y1="270" x2="565" y2="270" {line}/>',
        label(528, 262, "1"), label(548, 262, "0..*"),
        # PlacementFilter * -- 0..1 Domain
        f'<polyline points="690,245 690,90 790,90" {line}/>',
        label(696, 238, "*"), label(752, 84, "0..1"),
        # PlacementFilter * -- 0..1 Specialisation
        f'<polyline points="690,293 690,440 790,440" {line}/>',
        label(696, 308, "*"), label(752, 434, "0..1"),
        # {xor}
        '<path d="M 690 200 Q 740 270 690 340" stroke="#6b7280" stroke-dasharray="4 3" fill="none"/>',
        label(722, 274, "{xor}", size=11, italic=True),
        # legend
        label(20, 470, "Filled diamond = composition (filters are deleted with their offer).", size=10),
        label(20, 486, "{xor}: each PlacementFilter refers to exactly one Domain or one Specialisation.", size=10),
        label(20, 502, "No Domain filters = open to all domains; no Specialisation filters = open to all specialisations.", size=10),
        label(20, 518, "Role (ADMIN / USER) is not stored: derived from the employee's department at login.", size=10),
    ]
    body = "\n".join(parts)
    return (f'<svg viewBox="0 0 1000 530" width="100%" xmlns="http://www.w3.org/2000/svg" '
            f'font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#1f2937">{body}</svg>')


# ---------------------------------------------------------------- build
def find_browser():
    for b in BROWSERS:
        if Path(b).exists() or shutil.which(b):
            return b
    sys.exit("Chrome / Edge not found - open docs/db-design.html in a browser and print it to PDF instead.")


def main():
    template = (DOCS / "db-design.template.html").read_text(encoding="utf-8")
    page = (template
            .replace("{{CLASS_DIAGRAM}}", class_diagram())
            .replace("{{CREATE_TABLES}}", html.escape((DB / "create_tables.sql").read_text(encoding="utf-8")))
            .replace("{{ALTER_TABLES}}", html.escape((DB / "alter_tables.sql").read_text(encoding="utf-8")))
            .replace("{{INSERT_DATA}}", html.escape((DB / "insert_data.sql").read_text(encoding="utf-8"))))

    out_html = DOCS / "db-design.html"
    out_pdf = DOCS / "Database_Design.pdf"
    out_html.write_text(page, encoding="utf-8")

    subprocess.run([find_browser(), "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                    f"--print-to-pdf={out_pdf}", out_html.as_uri()], check=True, capture_output=True)
    print(f"Written {out_pdf}")


if __name__ == "__main__":
    main()
