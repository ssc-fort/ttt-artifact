"""Time a PoV's own generate/consume per level, counting a raised exception as a completed consume."""
import importlib.util, sys, time
pov, label = sys.argv[1], sys.argv[2]
spec = importlib.util.spec_from_file_location("pov", pov)
m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m)
LEVEL_CAP, TOTAL_CAP = 10.0, 60.0
start = time.perf_counter(); n = 0; exc = None
while True:
    n += 1
    data = m.generate(n)
    t0 = time.perf_counter()
    try:
        m.consume(data); outcome = "ok"
    except RecursionError as e:
        outcome = "RecursionError"
    except Exception as e:
        outcome = type(e).__name__
    dt = time.perf_counter() - t0
    print(f"{label}\t{n}\t{len(data)}\t{dt*1000:.2f}\t{outcome}", flush=True)
    if outcome == "RecursionError" or dt > LEVEL_CAP or time.perf_counter() - start > TOTAL_CAP:
        break
