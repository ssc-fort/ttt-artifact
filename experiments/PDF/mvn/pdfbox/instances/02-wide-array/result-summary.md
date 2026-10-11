# 02 — wide-array  (mvn PoV)

> **kind = manual** — hand-crafted for the net-new PDF format.
> Java PoV on `pdfbox` (org.apache.pdfbox:pdfbox:3.0.3) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh pdfbox` (needs Maven Central).

## 1. What it does
A PDF object holding one flat array of N zeros (wide) -> bounded.

## 2. The instance
- **Kind:** discriminator.
- **Trigger:** pdfbox (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/pdfbox--02-wide-array.md` after running.
