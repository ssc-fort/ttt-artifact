<?php
declare(strict_types=1);
/* PoV: protobuf-php / nested_message — n nested embedded-message fields: tag 0x0a (field #1, wire 2) + length 0x00 per level; one new Nest() frame each
 * Amplifier: n nested embedded-message fields: tag 0x0a (field #1, wire 2) + length 0x00 per level; one new Nest() frame each
 * Expected terminal signal: stack overflow (StackOverflow analog).
 *   composer install && php instances/01-nested-message/pov/main.php
 */
require __DIR__ . '/../../../vendor/autoload.php';

function generate(int $n): string {
    return str_repeat("\x0a\x00", $n);
}

function consume(string $data): void {
    if (!class_exists('Nest')) {
    class Nest extends \Protobuf\AbstractMessage {
        protected $child = null;

        public function readFrom(\Protobuf\ReadContext $context) {
            $stream = $context->getStream();
            $reader = $context->getReader();
            $size   = $stream->getSize();

            while ($stream->tell() < $size) {
                $tag  = $reader->readVarint($stream);
                $wire = $tag & \Protobuf\WireFormat::TAG_TYPE_MASK;

                if ($wire === \Protobuf\WireFormat::WIRE_LENGTH) {
                    $reader->readVarint($stream);          // declared child length
                    $this->child = new self($stream);      // recursion (no bound)
                } else {
                    $reader->readUnknown($stream, $wire);
                }
            }

            return $this;
        }

        public static function fromStream($stream, \Protobuf\Configuration $configuration = null) {
            return new self($stream, $configuration);
        }
        public function toStream(\Protobuf\Configuration $configuration = null) {
            throw new \BadMethodCallException('not needed');
        }
        public function serializedSize(\Protobuf\ComputeSizeContext $context) {
            throw new \BadMethodCallException('not needed');
        }
        public function writeTo(\Protobuf\WriteContext $context) {
            throw new \BadMethodCallException('not needed');
        }
        public function merge(\Protobuf\Message $message) {
            throw new \BadMethodCallException('not needed');
        }
        public function unknownFieldSet() { return null; }
        public function extensions() { return null; }
        public function clear() { $this->child = null; }
    }
}
(new \Protobuf\MessageSerializer())->unserialize(Nest::class, $data);
}

/* --- self-contained escalation runtime (matches the ttt2.0 PoV output protocol) --- */
function pov_bounded(\Throwable $e): string {
    $lines = explode("\n", $e->getMessage() . "\n" . $e->getTraceAsString());
    if (count($lines) > 40) { $lines = array_slice($lines, 0, 40); }
    return implode("\n", $lines);
}
function pov_escalate(callable $generate, callable $consume): void {
    // 60s watchdog via pcntl if available; a hard fatal (OOM / stack) aborts uncaught.
    if (function_exists('pcntl_async_signals') && function_exists('pcntl_alarm')) {
        pcntl_async_signals(true);
        pcntl_signal(SIGALRM, function () {
            echo "timeout reached\n";
            flush();
            exit(3);
        });
        pcntl_alarm(60);
    }
    $level = 1;
    while (true) {
        echo "input at level {$level} started\n"; flush();
        $t0 = hrtime(true);
        $data = $generate($level);
        $genUs = intdiv(hrtime(true) - $t0, 1000);
        $t1 = hrtime(true);
        try {
            $consume($data);
            $loadUs = intdiv(hrtime(true) - $t1, 1000);
            $bytes = strlen($data);
            echo "input at level {$level} is {$bytes} bytes, generated in {$genUs}ms and consumed in {$loadUs}ms\n";
        } catch (\Throwable $e) {
            // benign per-level domain error (a guard): report and continue
            echo "--- other exception stacktrace started here --- \n";
            echo "at input level {$level} (consumption)\n";
            echo pov_bounded($e) . "\n";
            echo "--- other exception stacktrace ends here --- \n";
        }
        flush();
        $level *= 2;
    }
}

pov_escalate('generate', 'consume');
