"""
Builds docs/Project_Report.pdf from report.template.html.

- reuses the class diagram from build_pdf.py and draws the architecture diagram
- lists the git commit history

Usage (from the project root):  python docs/build_report.py
"""
import datetime
import html
import subprocess
from pathlib import Path

from build_pdf import class_diagram, find_browser

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"

# ---------------------------------------------------------------- edit these
STUDENT_NAME = "Jay Bhagat"
ROLL_NO = "MT2026039"
REPO_URL = "https://github.com/jaybhagat1804/ESD-mini-project"


# ---------------------------------------------------------------- architecture diagram
def architecture_diagram():
    layers = [
        ("Browser – React (Vite)", "OffersPage, OfferFormPage, LoginPage · AuthContext · api/client.js", "#dbeafe"),
        ("Vite dev proxy  /api → :8080", "single origin: session + XSRF-TOKEN cookies", "#f3f4f6"),
        ("Spring Security filter chain", "OAuth2 login · RBAC URL rules · CSRF · JSON 401 / 403", "#fee2e2"),
        ("Controllers", "PlacementController · LookupController · AuthController  (@Valid, @PreAuthorize)", "#e0e7ff"),
        ("Services", "PlacementService · LookupService  (business rules, @Transactional)", "#dcfce7"),
        ("Repositories + JPA entities", "Spring Data JPA · Hibernate · PlacementMapper → DTOs", "#fef9c3"),
        ("MariaDB  academic_erp", "PK · UNIQUE · CHECK · FK constraints", "#ede9fe"),
    ]
    x, w, h, gap, y0 = 20, 560, 46, 18, 10
    parts = []
    for i, (title, detail, colour) in enumerate(layers):
        y = y0 + i * (h + gap)
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="6" fill="{colour}" stroke="#374151"/>')
        parts.append(f'<text x="{x + w / 2}" y="{y + 19}" text-anchor="middle" font-weight="bold">{html.escape(title)}</text>')
        parts.append(f'<text x="{x + w / 2}" y="{y + 36}" text-anchor="middle" font-size="10.5">{html.escape(detail)}</text>')
        if i < len(layers) - 1:
            ay = y + h
            parts.append(f'<line x1="{x + w / 2}" y1="{ay}" x2="{x + w / 2}" y2="{ay + gap - 3}" stroke="#374151" marker-end="url(#arrow)"/>')

    # Google OAuth on the side, linked to the security layer
    gy = y0 + 2 * (h + gap)
    parts.append(f'<rect x="640" y="{gy}" width="200" height="{h}" rx="6" fill="#fff7ed" stroke="#374151"/>')
    parts.append(f'<text x="740" y="{gy + 19}" text-anchor="middle" font-weight="bold">Google OAuth 2.0</text>')
    parts.append(f'<text x="740" y="{gy + 36}" text-anchor="middle" font-size="10.5">OpenID Connect login</text>')
    parts.append(f'<line x1="583" y1="{gy + h / 2}" x2="637" y2="{gy + h / 2}" stroke="#374151" '
                 f'marker-start="url(#arrow)" marker-end="url(#arrow)"/>')

    ey = y0 + 3 * (h + gap)
    parts.append(f'<rect x="640" y="{ey}" width="200" height="{h + 40}" rx="6" fill="#f9fafb" stroke="#9ca3af" stroke-dasharray="4 3"/>')
    parts.append(f'<text x="740" y="{ey + 19}" text-anchor="middle" font-weight="bold">GlobalExceptionHandler</text>')
    parts.append(f'<text x="740" y="{ey + 36}" text-anchor="middle" font-size="10.5">exceptions → 4xx JSON</text>')
    parts.append(f'<text x="740" y="{ey + 52}" text-anchor="middle" font-size="10.5">ErrorResponse</text>')
    parts.append(f'<line x1="583" y1="{ey + h / 2}" x2="637" y2="{ey + h / 2}" stroke="#9ca3af" stroke-dasharray="4 3"/>')

    total_h = y0 + len(layers) * (h + gap)
    defs = ('<defs><marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" '
            'orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#374151"/></marker></defs>')
    return (f'<svg viewBox="0 0 860 {total_h}" width="100%" xmlns="http://www.w3.org/2000/svg" '
            f'font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#1f2937">{defs}{"".join(parts)}</svg>')


# ---------------------------------------------------------------- dynamic sections
def commits_table():
    log = subprocess.run(["git", "log", "--reverse", "--date=short", "--format=%h|%ad|%s"],
                         cwd=ROOT, capture_output=True, text=True, check=True).stdout.strip().splitlines()
    rows = "".join(
        f"<tr><td>{i}</td><td><code>{h}</code></td><td>{d}</td><td>{html.escape(s)}</td></tr>"
        for i, (h, d, s) in enumerate((line.split("|", 2) for line in log), start=1))
    return f"<table><tr><th>#</th><th>Commit</th><th>Date</th><th>Message</th></tr>{rows}</table>"


def main():
    page = (DOCS / "report.template.html").read_text(encoding="utf-8")
    replacements = {
        "{{STUDENT_NAME}}": html.escape(STUDENT_NAME),
        "{{ROLL_NO}}": html.escape(ROLL_NO),
        "{{REPO_URL}}": REPO_URL,
        "{{DATE}}": datetime.date.today().strftime("%d %B %Y"),
        "{{ARCH_DIAGRAM}}": architecture_diagram(),
        "{{CLASS_DIAGRAM}}": class_diagram(),
        "{{COMMITS}}": commits_table(),
    }
    for key, value in replacements.items():
        page = page.replace(key, value)

    out_html = DOCS / "report.html"
    out_pdf = DOCS / "Project_Report.pdf"
    out_html.write_text(page, encoding="utf-8")
    subprocess.run([find_browser(), "--headless=new", "--disable-gpu", "--no-pdf-header-footer",
                    f"--print-to-pdf={out_pdf}", out_html.as_uri()], check=True, capture_output=True)
    print(f"Written {out_pdf}")


if __name__ == "__main__":
    main()
