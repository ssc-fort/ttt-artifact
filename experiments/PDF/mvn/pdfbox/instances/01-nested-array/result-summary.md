# 01 — nested-array  (mvn PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Java PoV on `pdfbox` (org.apache.pdfbox:pdfbox:3.0.3) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh pdfbox` (needs Maven Central).

## 1. What it does
A PDF object holding a deeply nested array `[[[...]]]` drives PDFBox's recursive COS object parser.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** pdfbox (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/pdfbox--01-nested-array.md` after running.
