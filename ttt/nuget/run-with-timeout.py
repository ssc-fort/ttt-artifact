#!/usr/bin/env python3
"""Run a command with a wall-clock deadline, including its child processes."""

import os
import signal
import subprocess
import sys
import time


def stop_group(process):
    def send(sig):
        try:
            os.killpg(process.pid, sig)
        except ProcessLookupError:
            pass
        except PermissionError:
            # macOS can return EPERM for a group containing only zombie descendants.
            # Still signal the command directly if it has not exited.
            if process.poll() is None:
                process.send_signal(sig)

    send(signal.SIGTERM)
    try:
        process.wait(timeout=1)
    except subprocess.TimeoutExpired:
        pass
    # The shell may have exited while a child ignored SIGTERM.
    send(signal.SIGKILL)
    process.wait()


def run(seconds, command):
    process = subprocess.Popen(command, start_new_session=True)
    started = time.monotonic()
    try:
        while True:
            remaining = seconds - (time.monotonic() - started)
            if remaining <= 0:
                raise subprocess.TimeoutExpired(command, seconds)
            try:
                status = process.wait(timeout=min(10, remaining))
                return status if status >= 0 else 128 - status
            except subprocess.TimeoutExpired:
                if time.monotonic() - started < seconds:
                    print(f"still running ({time.monotonic() - started:.0f}s elapsed; "
                          f"limit {seconds}s)", file=sys.stderr, flush=True)
    except subprocess.TimeoutExpired:
        print(f"TIMEOUT after {seconds}s: {' '.join(command)}", file=sys.stderr, flush=True)
        stop_group(process)
        return 124
    except KeyboardInterrupt:
        stop_group(process)
        return 130
    except SystemExit:
        stop_group(process)
        raise


def interrupted(signum, frame):
    raise SystemExit(128 + signum)


if __name__ == "__main__":
    signal.signal(signal.SIGTERM, interrupted)
    raise SystemExit(run(int(sys.argv[1]), sys.argv[2:]))
