<?php
declare(strict_types=1);

/**
 * Sweep driver for protobuf-php/protobuf (Google Protocol Buffers, pure PHP).
 *
 * Reuses the EXISTING driver's load + vendor:
 *   php/harness/drivers/protobuf-php/driver.php  (vendor already installed there).
 * The Nest message class below is copied verbatim from that driver — a faithful
 * minimal self-referential message `Nest { Nest child = 1; }` whose readFrom
 * decodes an embedded-message field by `new self($stream)` (the generated-code
 * pattern) with NO depth counter anywhere in the library.
 *
 * Shapes:
 *   nested-message (depth) — n nested embedded-message fields; each level is
 *     tag 0x0a (field #1, wire type 2 = length-delimited) + length varint 0x00,
 *     and decoding recurses one `new Nest($stream)` per level.
 *   wide-fields (width) — one message with n scalar varint fields; each field is
 *     tag 0x08 (field #1, wire type 0 = varint) + value 0x00. readFrom's while
 *     loop iterates n times (readUnknown per field), flat, no recursion — a valid
 *     large single message that the library actually processes.
 */

require __DIR__ . '/../../drivers/protobuf-php/vendor/autoload.php';
require __DIR__ . '/../../harness_rt.php';

use Protobuf\AbstractMessage;
use Protobuf\ReadContext;
use Protobuf\WriteContext;
use Protobuf\ComputeSizeContext;
use Protobuf\Configuration;
use Protobuf\WireFormat;
use Protobuf\Message;
use Protobuf\MessageSerializer;

final class Nest extends AbstractMessage
{
    /** @var Nest|null */
    protected $child = null;

    public function readFrom(ReadContext $context)
    {
        $stream = $context->getStream();
        $reader = $context->getReader();
        $size   = $stream->getSize();

        while ($stream->tell() < $size) {
            $tag  = $reader->readVarint($stream);
            $wire = $tag & WireFormat::TAG_TYPE_MASK;

            if ($wire === WireFormat::WIRE_LENGTH) {
                $reader->readVarint($stream);          // declared child length
                $this->child = new self($stream);      // <-- recursion (no bound)
            } else {
                $reader->readUnknown($stream, $wire);  // scalar / unknown field
            }
        }

        return $this;
    }

    public static function fromStream($stream, Configuration $configuration = null)
    {
        return new self($stream, $configuration);
    }
    public function toStream(Configuration $configuration = null)
    {
        throw new \BadMethodCallException('not needed');
    }
    public function serializedSize(ComputeSizeContext $context)
    {
        throw new \BadMethodCallException('not needed');
    }
    public function writeTo(WriteContext $context)
    {
        throw new \BadMethodCallException('not needed');
    }
    public function merge(Message $message)
    {
        throw new \BadMethodCallException('not needed');
    }
    public function unknownFieldSet()
    {
        return null;
    }
    public function extensions()
    {
        return null;
    }
    public function clear()
    {
        $this->child = null;
    }
}

$serializer = new MessageSerializer();
$load = function (string $s) use ($serializer): void {
    $serializer->unserialize(Nest::class, $s);
};

Harness::run([
    // depth: n nested embedded-message fields -> one `new Nest($stream)` per level.
    'nested-message' => [
        'gen'  => fn(int $n) => str_repeat("\x0a\x00", $n),
        'load' => $load,
    ],
    // width: one message of n scalar varint fields (tag 0x08 wire-0 + value 0x00).
    'wide-fields' => [
        'gen'  => fn(int $n) => str_repeat("\x08\x00", $n),
        'load' => $load,
    ],
]);
