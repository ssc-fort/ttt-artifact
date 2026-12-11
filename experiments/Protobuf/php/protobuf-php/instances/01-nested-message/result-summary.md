# 01-nested-message — nested_message (protobuf-php/protobuf 0.1.3)

> PHP PoV ported from `laughter-scanner/php/harness/drivers/protobuf-php` (case `nested_message`).
> Run `composer install && php instances/01-nested-message/pov/main.php`.

## 1. Is this a DoS vulnerability?
Observed: **stack overflow (StackOverflow analog)**. The input-reachable recursion cycle in the TTT analysis
(`results/ttt-analysis.txt`) has no depth guard on this path; at the default `memory_limit`
(128 MB) the escalating payload exhausts memory before the C stack.

## 2. The instance
- **Amplifier:** n nested embedded-message fields: tag 0x0a (field #1, wire 2) + length 0x00 per level; one new Nest() frame each.
- **Trigger:** protobuf-php/protobuf 0.1.3 (`consume` calls the public entry point).
- **Smallest confirmed trigger in the study:** ~262,144 bytes.

## 3. The generated input `g(n)`
`generate($n)` scales the nesting/size with `$n`. Committed samples under `input/` are depths 1..10.

## 4. Output format
Per level: `input at level N is M bytes, generated in Xms and consumed in Yms`.
Terminal: an uncatchable fatal (OOM / stack overflow) or `timeout reached` (watchdog).
