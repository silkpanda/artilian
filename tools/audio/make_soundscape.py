#!/usr/bin/env python3
"""Deterministic OGG Vorbis soundscape synthesizer for Adventures in Artilian (Phase 9 Stage 4)."""

from __future__ import annotations

import pathlib
import subprocess
import tempfile
import wave
import numpy as np
from scipy import signal

SAMPLE_RATE = 44100
PEAK_LIMIT = 0.85
ROOT = pathlib.Path(__file__).resolve().parents[2]
SOUNDS_DIR = ROOT / "src" / "main" / "resources" / "assets" / "artilian" / "sounds"


def _time_axis(duration: float) -> np.ndarray:
    return np.linspace(0.0, duration, int(SAMPLE_RATE * duration), endpoint=False, dtype=np.float64)


def _adsr(n: int, attack_s: float = 0.01, release_s: float = 0.06) -> np.ndarray:
    env = np.ones(n, dtype=np.float64)
    att = min(int(attack_s * SAMPLE_RATE), n // 2)
    rel = min(int(release_s * SAMPLE_RATE), n // 2)
    if att > 0:
        env[:att] = np.linspace(0.0, 1.0, att, endpoint=False)
    if rel > 0:
        env[-rel:] = np.linspace(1.0, 0.0, rel, endpoint=True)
    return env


def _bell_tone(t: np.ndarray, freq: float, decay: float = 6.5) -> np.ndarray:
    env = np.exp(-decay * t) * _adsr(len(t), attack_s=0.004, release_s=0.04)
    wave_sig = (
        1.00 * np.sin(2.0 * np.pi * freq * t)
        + 0.42 * np.sin(2.0 * np.pi * (freq * 2.0) * t) * np.exp(-decay * 1.4 * t)
        + 0.22 * np.sin(2.0 * np.pi * (freq * 2.76) * t) * np.exp(-decay * 2.0 * t)
    )
    return wave_sig * env


def _place_note(buf: np.ndarray, start_s: float, tone: np.ndarray, gain: float = 1.0) -> None:
    idx = int(start_s * SAMPLE_RATE)
    if idx >= len(buf):
        return
    end = min(len(buf), idx + len(tone))
    buf[idx:end] += gain * tone[: end - idx]


def _normalize(buf: np.ndarray) -> np.ndarray:
    buf = buf * _adsr(len(buf), attack_s=0.004, release_s=0.03)
    peak = float(np.max(np.abs(buf)))
    if peak > 1e-8:
        buf = buf * (PEAK_LIMIT / peak)
    return np.clip(buf, -PEAK_LIMIT, PEAK_LIMIT)


def _synth_mana_crystal_chime() -> np.ndarray:
    dur = 0.75
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    freqs = [1046.50, 1318.51, 1567.98, 1975.53, 2093.00]  # C6 E6 G6 B6 C7
    for i, f in enumerate(freqs):
        t = _time_axis(dur - i * 0.085)
        tone = _bell_tone(t, f, decay=6.0)
        _place_note(buf, i * 0.085, tone, gain=0.75 + 0.05 * i)
    return _normalize(buf)


def _synth_frost_blossom(rng: np.random.Generator) -> np.ndarray:
    dur = 0.80
    n = int(SAMPLE_RATE * dur)
    buf = np.zeros(n, dtype=np.float64)
    for i, f in enumerate([1396.91, 1760.00, 2093.00, 2637.02]):  # F6 A6 C7 E7
        t = _time_axis(dur - i * 0.07)
        _place_note(buf, i * 0.07, _bell_tone(t, f, decay=5.5), gain=0.65)
    # Soft band-passed icy wind whoosh
    noise = rng.standard_normal(n)
    sos = signal.butter(3, [1600, 4800], btype="bandpass", fs=SAMPLE_RATE, output="sos")
    whoosh = signal.sosfilt(sos, noise)
    t_full = _time_axis(dur)
    whoosh_env = np.sin(np.pi * (t_full / dur)) ** 1.4
    buf += 0.25 * whoosh * whoosh_env
    return _normalize(buf)


def _synth_bubble_bounce() -> np.ndarray:
    dur = 0.55
    t = _time_axis(dur)
    # Upward pitch-swept bubble pop 240 -> 780 Hz
    t_pop = t[: int(0.22 * SAMPLE_RATE)]
    freq_sweep = 240.0 + (780.0 - 240.0) * (1.0 - np.exp(-16.0 * t_pop))
    phase = 2.0 * np.pi * np.cumsum(freq_sweep) / SAMPLE_RATE
    pop = np.sin(phase) * np.exp(-11.0 * t_pop) * _adsr(len(t_pop), 0.004, 0.03)
    buf = np.zeros_like(t)
    _place_note(buf, 0.0, pop, gain=1.0)
    # Airy sparkle overtone
    t_sp = _time_axis(dur - 0.10)
    _place_note(buf, 0.10, _bell_tone(t_sp, 1567.98, decay=8.5), gain=0.45)
    _place_note(buf, 0.18, _bell_tone(_time_axis(dur - 0.18), 2093.00, decay=9.0), gain=0.35)
    return _normalize(buf)


def _synth_starfall_lantern() -> np.ndarray:
    dur = 0.85
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    freqs = [2093.00, 1760.00, 1567.98, 1318.51, 1046.50]  # Cascading starlight
    for i, f in enumerate(freqs):
        t = _time_axis(dur - i * 0.10)
        tone = np.sin(2.0 * np.pi * f * t) * np.exp(-5.0 * t) + 0.3 * np.sin(4.0 * np.pi * f * t) * np.exp(-8.0 * t)
        tone *= _adsr(len(t), 0.005, 0.05)
        _place_note(buf, i * 0.10, tone, gain=0.65)
    return _normalize(buf)


def _synth_starlight_vortex() -> np.ndarray:
    dur = 0.90
    t = _time_axis(dur)
    lfo = 0.65 + 0.35 * np.sin(2.0 * np.pi * 7.5 * t)
    chord = (
        0.50 * np.sin(2.0 * np.pi * 392.00 * t)
        + 0.45 * np.sin(2.0 * np.pi * 587.33 * t)
        + 0.40 * np.sin(2.0 * np.pi * 783.99 * t)
        + 0.25 * np.sin(2.0 * np.pi * 1174.66 * t)
    )
    env = np.sin(np.pi * (t / dur)) ** 0.8 * _adsr(len(t), 0.02, 0.12)
    buf = chord * lfo * env
    _place_note(buf, 0.18, _bell_tone(_time_axis(dur - 0.18), 1567.98, decay=5.0), gain=0.45)
    return _normalize(buf)


def _synth_pet_capture() -> np.ndarray:
    dur = 0.70
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    freqs = [783.99, 987.77, 1174.66, 1567.98]  # G5 B5 D6 G6
    for i, f in enumerate(freqs):
        t = _time_axis(dur - i * 0.09)
        _place_note(buf, i * 0.09, _bell_tone(t, f, decay=7.0), gain=0.75)
    return _normalize(buf)


def _synth_pet_evolve() -> np.ndarray:
    dur = 1.25
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    freqs = [523.25, 659.25, 783.99, 987.77, 1046.50, 1567.98]  # C5 E5 G5 B5 C6 G6
    times = [0.0, 0.11, 0.22, 0.33, 0.45, 0.60]
    for start, f in zip(times, freqs):
        t = _time_axis(dur - start)
        _place_note(buf, start, _bell_tone(t, f, decay=4.2), gain=0.75)
    return _normalize(buf)


def _synth_pet_spar_bell() -> np.ndarray:
    dur = 0.75
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    _place_note(buf, 0.0, _bell_tone(_time_axis(dur), 1174.66, decay=6.5), gain=0.85)  # D6
    _place_note(buf, 0.16, _bell_tone(_time_axis(dur - 0.16), 1760.00, decay=5.0), gain=0.90)  # A6
    return _normalize(buf)


def _synth_boss_telegraph_bell() -> np.ndarray:
    dur = 0.55
    t = _time_axis(dur)
    tone = _bell_tone(t, 880.0, decay=7.2)
    return _normalize(tone)


def _synth_boss_impact_boom(rng: np.random.Generator) -> np.ndarray:
    dur = 0.70
    t = _time_axis(dur)
    # Warm low-end thump 140 Hz -> 48 Hz
    freq = 48.0 + (140.0 - 48.0) * np.exp(-12.0 * t)
    phase = 2.0 * np.pi * np.cumsum(freq) / SAMPLE_RATE
    thump = np.sin(phase) * np.exp(-5.5 * t) * _adsr(len(t), 0.003, 0.08)
    # Low-passed impact burst
    noise = rng.standard_normal(len(t))
    sos = signal.butter(3, 650, btype="lowpass", fs=SAMPLE_RATE, output="sos")
    burst = signal.sosfilt(sos, noise) * np.exp(-9.0 * t)
    buf = 0.85 * thump + 0.35 * burst
    _place_note(buf, 0.04, _bell_tone(_time_axis(dur - 0.04), 523.25, decay=8.0), gain=0.25)
    return _normalize(buf)


def _synth_chester_upgrade() -> np.ndarray:
    dur = 0.60
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    # Woody marimba pop + happy chime
    t1 = _time_axis(0.25)
    marimba = (np.sin(2.0 * np.pi * 440.0 * t1) + 0.2 * np.sin(2.0 * np.pi * 1760.0 * t1)) * np.exp(-14.0 * t1)
    _place_note(buf, 0.0, marimba * _adsr(len(t1), 0.003, 0.03), gain=0.9)
    _place_note(buf, 0.12, _bell_tone(_time_axis(dur - 0.12), 1318.51, decay=6.5), gain=0.8)
    return _normalize(buf)


def _synth_trophy_chime() -> np.ndarray:
    dur = 0.80
    buf = np.zeros(int(SAMPLE_RATE * dur), dtype=np.float64)
    for i, f in enumerate([880.00, 1108.73, 1318.51]):  # A5 C#6 E6
        t = _time_axis(dur - i * 0.07)
        _place_note(buf, i * 0.07, _bell_tone(t, f, decay=4.5), gain=0.70)
    return _normalize(buf)


def _write_ogg(samples: np.ndarray, out_path: pathlib.Path, tmp_dir: pathlib.Path) -> None:
    out_path.parent.mkdir(parents=True, exist_ok=True)
    pcm16 = (samples * 32767.0).astype(np.int16)
    wav_path = tmp_dir / (out_path.stem + ".wav")
    with wave.open(str(wav_path), "wb") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(SAMPLE_RATE)
        wf.writeframes(pcm16.tobytes())
    subprocess.run(
        [
            "ffmpeg",
            "-y",
            "-loglevel",
            "error",
            "-i",
            str(wav_path),
            "-c:a",
            "libvorbis",
            "-q:a",
            "5",
            "-ac",
            "1",
            "-ar",
            str(SAMPLE_RATE),
            str(out_path),
        ],
        check=True,
    )


def main() -> int:
    rng = np.random.default_rng(42)
    tracks = {
        "spell/mana_crystal_chime.ogg": _synth_mana_crystal_chime(),
        "spell/frost_blossom.ogg": _synth_frost_blossom(rng),
        "spell/bubble_bounce.ogg": _synth_bubble_bounce(),
        "spell/starfall_lantern.ogg": _synth_starfall_lantern(),
        "spell/starlight_vortex.ogg": _synth_starlight_vortex(),
        "pet/pet_capture.ogg": _synth_pet_capture(),
        "pet/pet_evolve.ogg": _synth_pet_evolve(),
        "pet/pet_spar_bell.ogg": _synth_pet_spar_bell(),
        "boss/telegraph_bell.ogg": _synth_boss_telegraph_bell(),
        "boss/impact_boom.ogg": _synth_boss_impact_boom(rng),
        "chester/chester_upgrade.ogg": _synth_chester_upgrade(),
        "decor/trophy_chime.ogg": _synth_trophy_chime(),
    }
    with tempfile.TemporaryDirectory() as tmp:
        tmp_dir = pathlib.Path(tmp)
        for rel_path, samples in tracks.items():
            out_path = SOUNDS_DIR / rel_path
            _write_ogg(samples, out_path, tmp_dir)
            header = out_path.read_bytes()[:4]
            assert header == b"OggS", f"Invalid OGG header for {out_path}: {header!r}"
            print(f"Generated {rel_path} ({out_path.stat().st_size} bytes)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
