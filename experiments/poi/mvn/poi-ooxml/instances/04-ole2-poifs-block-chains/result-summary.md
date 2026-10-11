# 04 — OLE2 / POIFS directory + FAT block chains

> **Status: input GENERATED ✅; DoS verdict PREDICTED (confirm on a run).** A crafted binary is now
> produced automatically (`Ole2Generators`), so this instance is exercised by the bench (workload
> `ole2-cycle`). Run `experiments/poi/mvn/poi-ooxml/run.sh`; the result lands in `analysis/verdict.txt`.

## 1. Is this a DoS vulnerability?

**Predicted: NO on POI 5.5.1 (guarded), but the payload is real.** Crafted OLE2 files with cyclic
block chains historically caused non-terminating reads; modern POI has a `ChainLoopDetector` that
should detect the revisit and throw quickly (a controlled rejection, not a hang). The independent
`olefile` reader also opens the crafted file without looping — evidence that mature readers guard
this. If POI loops instead, the harness will mark the trial **censored** (blow-up). This is the one
genuinely **non-XML, binary-container** attack surface in the catalogue.

## 2. The TTT instance

- **Topology (composite):** `org.apache.poi.poifs.filesystem.DirectoryNode` (a `DirectoryEntry`
  containing `Entry`s incl. directories) — a tree; underneath, the FAT/mini-stream **block chains**
  are linked lists that a crafted file turns into a **cycle**.
- **Traversal:** directory-chain following at open (block reader).
- **Trigger:** `org.apache.poi.poifs.filesystem.POIFSFileSystem.<init>(InputStream)`.

## 3. The generated input `g(n)`  ✅ GENERATED

Raw Compound File Binary (CFB) written directly (`Ole2Generators.cyclicDirectoryChain`), where the
**directory-sector FAT chain forms a cycle** `1 → 2 → … → n → 1` (n = cycle length; n=1 is a
self-loop). Here "depth" is the cycle length, not a growth knob — the signal is binary (the reader
loops, or detects the cycle).

**Present in this folder:** `input/ole2-cycle-1.xls`, `-4`, `-8`, `-16`, `-20.xls`. Each was
validated: a correct CFB header (`D0CF11E0A1B11AE1`, v3, DIFAT[0]=0), the directory-chain cycle is
present in the FAT (e.g. `1→2→3→4→1`), and `olefile` recognises and opens them as OLE2.

## 4. Test-harness results

`analysis/harness.csv` + `analysis/verdict.txt` from the bench workload `ole2-cycle` (trigger:
`POIFSFileSystem`). **Predicted:** POI detects the cycle and throws quickly → not super-linear;
a hang would show as censored/BLOWUP.

## 5. PoV project structure (this folder)

`pov/` is a self-contained Maven project:

```
pov/
  pom.xml                                pins org.apache.poi:poi:5.5.1 + JUnit 5
  src/test/resources/ole2-cycle-4.xls    the crafted cyclic-chain payload
  src/test/java/.../PoiFsCyclePoVTest.java
                                         opens the payload with POIFSFileSystem under a runtime
                                         cap; passes IFF the open does not terminate (censored)
```

`cd pov && mvn -q test` — expected to **FAIL** on POI 5.5.1 (the loop detector rejects the file
quickly, so it is not a DoS). See also `pov/README.md` for how the payload is crafted.
