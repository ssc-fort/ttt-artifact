// PoV: tinytemplate / nested — `{{ if x }} … {{ endif }}` nesting rendered (x=true) — flat instruction list, super-linear
// Amplifier: `{{ if x }} … {{ endif }}` nesting rendered (x=true) — flat instruction list, super-linear
// Expected terminal signal: time blowout (super-linear).
//
//   cargo run --release --bin pov-02-nested        # escalate

fn generate(n: u64) -> Vec<u8> {
    let n = n as usize;
    let mut s = String::new();
    for _ in 0..n {
        s.push_str("{{ if x }}");
    }
    s.push('z');
    for _ in 0..n {
        s.push_str("{{ endif }}");
    }
    s.into_bytes()
}

fn consume(data: &[u8]) -> Result<(), String> {
    let Ok(text) = std::str::from_utf8(data) else {
        return Err("not utf-8".to_string());
    };
    let trimmed = text.trim();
    if !trimmed.is_empty() && trimmed.bytes().all(|b| b.is_ascii_digit()) {
        // deepdata: payload carries nesting depth n; template is fixed.
        let n: usize = trimmed.parse().unwrap_or(0);
        let mut v = serde_json::Value::from(0i64);
        for _ in 0..n {
            let mut m = serde_json::Map::with_capacity(1);
            m.insert("a".to_string(), v);
            v = serde_json::Value::Object(m);
        }
        let mut tt = tinytemplate::TinyTemplate::new();
        if let Err(e) = tt.add_template("t", "{{ call t with a }}") {
            return Err(format!("{e:?}"));
        }
        return match tt.render("t", &v) {
            Ok(_s) => Ok(()),
            Err(e) => Err(format!("{e:?}")),
        };
    }
    // nested: payload is the template text; render with x=true.
    let mut tt = tinytemplate::TinyTemplate::new();
    if let Err(e) = tt.add_template("t", text) {
        return Err(format!("{e:?}"));
    }
    let mut ctx: std::collections::HashMap<String, bool> = std::collections::HashMap::new();
    ctx.insert("x".to_string(), true);
    match tt.render("t", &ctx) {
        Ok(_s) => Ok(()),
        Err(e) => Err(format!("{e:?}")),
    }
}

// --- self-contained escalation runtime (matches the ttt2.0 PoV output protocol) ---
use std::io::Write;
use std::time::Instant;

fn bounded(msg: &str) -> String {
    let lines: Vec<&str> = msg.lines().take(40).collect();
    lines.join("\n")
}

fn escalate<G, C>(generate: G, consume: C)
where
    G: Fn(u64) -> Vec<u8>,
    C: Fn(&[u8]) -> Result<(), String>,
{
    // 60s watchdog: a background thread prints the terminal lines and exits.
    std::thread::spawn(|| {
        std::thread::sleep(std::time::Duration::from_secs(60));
        println!("timeout reached");
        let _ = std::io::stdout().flush();
        std::process::exit(3);
    });
    let mut level: u64 = 1;
    loop {
        println!("input at level {} started", level);
        let _ = std::io::stdout().flush();
        let t0 = Instant::now();
        let data = generate(level);
        let gen_us = t0.elapsed().as_micros();
        let t1 = Instant::now();
        // A recoverable Err is a benign per-level domain error (a guard): report and continue.
        // A stack overflow / allocation failure aborts the process uncaught (the real finding).
        match consume(&data) {
            Ok(()) => {
                let load_us = t1.elapsed().as_micros();
                println!(
                    "input at level {} is {} bytes, generated in {}ms and consumed in {}ms",
                    level, data.len(), gen_us, load_us
                );
            }
            Err(e) => {
                println!("--- other exception stacktrace started here --- ");
                println!("at input level {} (consumption)", level);
                println!("{}", bounded(&e));
                println!("--- other exception stacktrace ends here --- ");
            }
        }
        let _ = std::io::stdout().flush();
        level = level.saturating_mul(2);
    }
}

fn main() {
    escalate(generate, consume);
}
