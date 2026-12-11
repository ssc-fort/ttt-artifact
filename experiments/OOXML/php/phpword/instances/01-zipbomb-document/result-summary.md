# 01-zipbomb-document — zipbomb_document (phpoffice/phpword 1.4.0)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/phpword` (case `zipbomb_document`).
> Run `composer install && php instances/01-zipbomb-document/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **out-of-memory**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** a small .docx whose word/document.xml member inflates to n bytes (deflate bomb); getFromName decompresses it whole with no size cap.
- **Trigger:** phpoffice/phpword 1.4.0 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~131,531 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
