# 01 — nested-groups  (mvn PoV)

> **kind = manual** — hand-crafted for the net-new SVG format.
> Java PoV on `batik` (org.apache.xmlgraphics:batik-anim:1.17) via the standard escalating generate/consume harness + watchdog.
> Build+run with `./run-all-povs-mvn.sh batik` (needs Maven Central).

## 1. What it does
Deeply nested `<g>` groups drive Batik's recursive SVG DOM construction.

## 2. The instance
- **Kind:** amplifier.
- **Trigger:** batik (`consume`).

## 3. Outcome
Classified by the runner as stackoverflow (StackOverflowError) / out-of-memory / timeout / other error / other. Verdict recorded in `outputs/mvn/batik--01-nested-groups.md` after running.
