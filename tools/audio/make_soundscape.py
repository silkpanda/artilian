#!/usr/bin/env python3
"""Deterministic OGG Vorbis soundscape synthesizer for Adventures in Artilian.

    python tools/audio/make_soundscape.py               # every track
    python tools/audio/make_soundscape.py --only mech   # one folder
"""

from __future__ import annotations

import argparse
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


def _sweep(t: np.ndarray, start_hz: float, end_hz: float, rate: float) -> np.ndarray:
    """Sine that glides from start_hz to end_hz; a higher rate gets there sooner."""
    freq = end_hz + (start_hz - end_hz) * np.exp(-rate * t)
    return np.sin(2.0 * np.pi * np.cumsum(freq) / SAMPLE_RATE)


def _band_noise(rng: np.random.Generator, n: int, low: float, high: float) -> np.ndarray:
    sos = signal.butter(3, [low, high], btype="bandpass", fs=SAMPLE_RATE, output="sos")
    out = signal.sosfilt(sos, rng.standard_normal(n))
    return out / max(1e-8, float(np.max(np.abs(out))))


def _synth_mech_step(rng: np.random.Generator) -> np.ndarray:
    t = _time_axis(0.35)
    buf = _sweep(t, 90.0, 45.0, 14.0) * np.exp(-13.0 * t)
    # Harmonic above the sub so the footfall still reads on laptop speakers
    buf += 0.35 * _sweep(t, 210.0, 120.0, 18.0) * np.exp(-20.0 * t)
    buf += 0.18 * _band_noise(rng, len(t), 120.0, 700.0) * np.exp(-24.0 * t)
    servo = _time_axis(0.09)
    _place_note(buf, 0.17, _sweep(servo, 420.0, 760.0, 22.0) * _adsr(len(servo), 0.01, 0.05), gain=0.10)
    return _normalize(buf)


def _synth_mech_stomp(rng: np.random.Generator) -> np.ndarray:
    t = _time_axis(0.90)
    buf = _sweep(t, 120.0, 36.0, 9.0) * np.exp(-4.2 * t)
    buf += 0.45 * _sweep(t, 260.0, 90.0, 13.0) * np.exp(-9.0 * t)
    buf += 0.40 * _band_noise(rng, len(t), 60.0, 520.0) * np.exp(-5.5 * t)
    # A few loose stones settling after the hit
    for start in (0.26, 0.37, 0.51, 0.62):
        pebble = _time_axis(0.07)
        _place_note(buf, start, _band_noise(rng, len(pebble), 300.0, 1100.0) * np.exp(-50.0 * pebble), gain=0.16)
    _place_note(buf, 0.02, _bell_tone(_time_axis(0.80), 196.0, decay=5.0), gain=0.16)
    return _normalize(buf)


def _synth_mech_jet_ignite(rng: np.random.Generator) -> np.ndarray:
    dur = 0.70
    t = _time_axis(dur)
    rise = (t / dur) ** 0.7
    # Crossfade three noise bands so the whoosh opens upward
    low = _band_noise(rng, len(t), 120.0, 420.0) * (1.0 - rise)
    mid = _band_noise(rng, len(t), 350.0, 1100.0) * np.sin(np.pi * rise)
    high = _band_noise(rng, len(t), 900.0, 2600.0) * rise * 0.6
    phase = 2.0 * np.pi * np.cumsum(110.0 + 220.0 * rise) / SAMPLE_RATE
    env = np.minimum(1.0, t / 0.08) * (1.0 - 0.55 * rise)
    return _normalize((0.6 * low + 0.7 * mid + 0.5 * high + 0.55 * np.sin(phase)) * env * _adsr(len(t), 0.01, 0.16))


def _synth_mech_jet_hover(rng: np.random.Generator) -> np.ndarray:
    dur = 1.0
    t = _time_axis(dur)
    # Whole-number frequencies complete full cycles in 1s, so repeats line up
    hum = np.sin(2.0 * np.pi * 110.0 * t) + 0.5 * np.sin(2.0 * np.pi * 165.0 * t) + 0.22 * np.sin(2.0 * np.pi * 330.0 * t)
    wobble = 1.0 + 0.10 * np.sin(2.0 * np.pi * 6.0 * t)
    air = _band_noise(rng, len(t), 260.0, 1200.0)
    # 0.1s fades: played every 0.9s, each hum crossfades into the next
    return _normalize((0.55 * hum * wobble + 0.40 * air) * _adsr(len(t), 0.10, 0.10))


def _synth_mech_latch(rng: np.random.Generator) -> np.ndarray:
    buf = np.zeros(int(SAMPLE_RATE * 0.45), dtype=np.float64)
    clunk = _time_axis(0.14)
    _place_note(buf, 0.0, _sweep(clunk, 240.0, 130.0, 30.0) * np.exp(-26.0 * clunk)
                + 0.30 * _band_noise(rng, len(clunk), 300.0, 1500.0) * np.exp(-45.0 * clunk), gain=1.0)
    click = _time_axis(0.08)
    _place_note(buf, 0.13, _sweep(click, 620.0, 380.0, 40.0) * np.exp(-48.0 * click)
                + 0.35 * _band_noise(rng, len(click), 900.0, 2800.0) * np.exp(-80.0 * click), gain=0.75)
    _place_note(buf, 0.17, _bell_tone(_time_axis(0.28), 1318.51, decay=11.0), gain=0.30)
    return _normalize(buf)


def _synth_mech_power_down(rng: np.random.Generator) -> np.ndarray:
    dur = 0.90
    t = _time_axis(dur)
    fade = np.exp(-2.6 * t) * np.clip((0.72 - t) / 0.12, 0.0, 1.0)
    buf = (_sweep(t, 330.0, 82.0, 3.6) + 0.35 * _sweep(t, 660.0, 164.0, 3.6)) * fade
    buf += 0.10 * _band_noise(rng, len(t), 200.0, 900.0) * fade
    clunk = _time_axis(0.18)
    _place_note(buf, 0.70, _sweep(clunk, 180.0, 90.0, 26.0) * np.exp(-20.0 * clunk), gain=0.65)
    return _normalize(buf)


def _seamless(buf: np.ndarray, overlap_s: float) -> np.ndarray:
    """Fold the tail over the start, so the end runs into the beginning with no gap. No fades: this one loops."""
    n = int(overlap_s * SAMPLE_RATE)
    ramp = np.linspace(0.0, 1.0, n, endpoint=False)
    out = buf[:-n].copy()
    out[:n] = out[:n] * np.sqrt(ramp) + buf[-n:] * np.sqrt(1.0 - ramp)
    return out * (PEAK_LIMIT / max(1e-8, float(np.max(np.abs(out)))))


def _drops(rng: np.random.Generator, buf: np.ndarray, count: int, low: float, high: float, length: float, gain: float) -> None:
    for _ in range(count):
        t = _time_axis(length)
        pitch = rng.uniform(low, high)
        drop = _sweep(t, pitch * 1.5, pitch, 60.0) * np.exp(-t * 5.0 / length)
        _place_note(buf, rng.uniform(0.0, len(buf) / SAMPLE_RATE - length), drop, gain * rng.uniform(0.3, 1.0))


def _synth_storm_rain(rng: np.random.Generator) -> np.ndarray:
    t = _time_axis(9.0)
    gust = 1.0 + 0.18 * np.sin(2.0 * np.pi * t / 4.0) + 0.08 * np.sin(2.0 * np.pi * t / 1.6)
    buf = (0.55 * _band_noise(rng, len(t), 900.0, 5200.0) + 0.45 * _band_noise(rng, len(t), 180.0, 900.0)) * gust
    _drops(rng, buf, 260, 700.0, 2200.0, 0.03, 0.16)
    return _seamless(buf, 1.0)


def _synth_storm_red_rain(rng: np.random.Generator) -> np.ndarray:
    """Lower and thicker than the rain, over a slow drone that never settles on a note."""
    t = _time_axis(9.0)
    buf = 0.50 * _band_noise(rng, len(t), 140.0, 760.0)
    _drops(rng, buf, 150, 130.0, 340.0, 0.09, 0.30)
    swell = 0.6 + 0.4 * np.sin(2.0 * np.pi * t / 8.0 - 0.5 * np.pi)
    buf += 0.20 * swell * (np.sin(2.0 * np.pi * 55.0 * t) + 0.7 * np.sin(2.0 * np.pi * 58.25 * t) + 0.3 * np.sin(2.0 * np.pi * 116.5 * t))
    return _seamless(buf, 1.0)


def _synth_storm_thunder(rng: np.random.Generator) -> np.ndarray:
    dur = 5.5
    t = _time_axis(dur)
    buf = np.zeros(len(t), dtype=np.float64)
    for start, gain in ((0.0, 0.6), (0.35, 1.0), (1.1, 0.7), (1.9, 0.5), (2.8, 0.3)):
        roll = _time_axis(dur - start)
        body = _band_noise(rng, len(roll), 32.0, 170.0) + 0.35 * _band_noise(rng, len(roll), 150.0, 480.0) * np.exp(-2.0 * roll)
        _place_note(buf, start, body * np.minimum(1.0, roll / 0.12) * np.exp(-1.3 * roll), gain)
    return _normalize(buf * _adsr(len(t), 0.05, 1.2))


def _synth_storm_creak(rng: np.random.Generator) -> np.ndarray:
    """Wood sticking and slipping: a run of tiny clicks that speeds up and slows down again."""
    dur = 1.6
    t = _time_axis(dur)
    rate = 26.0 + 42.0 * np.sin(np.pi * t / dur) ** 2 + 5.0 * np.sin(2.0 * np.pi * 3.1 * t)
    ticks = np.flatnonzero(np.diff(np.floor(np.cumsum(rate) / SAMPLE_RATE)) > 0)
    buf = np.zeros(len(t), dtype=np.float64)
    for at in ticks:
        tick = _time_axis(0.05)
        tone = np.sin(2.0 * np.pi * 410.0 * tick) + 0.6 * np.sin(2.0 * np.pi * 935.0 * tick) + 0.3 * np.sin(2.0 * np.pi * 1610.0 * tick)
        _place_note(buf, at / SAMPLE_RATE, tone * np.exp(-85.0 * tick), rng.uniform(0.5, 1.0))
    return _normalize(buf * np.sin(np.pi * t / dur) ** 0.5)


def _synth_storm_whisper(rng: np.random.Generator) -> np.ndarray:
    """Breath shaped like speech with no words in it."""
    dur = 2.4
    t = _time_axis(dur)
    buf = np.zeros(len(t), dtype=np.float64)
    start = 0.08
    while start < dur - 0.4:
        length = rng.uniform(0.12, 0.30)
        part = _time_axis(length)
        first, second = rng.uniform(380.0, 850.0), rng.uniform(1100.0, 2300.0)
        breath = 0.7 * _band_noise(rng, len(part), first * 0.8, first * 1.25) + _band_noise(rng, len(part), second * 0.85, second * 1.2)
        if rng.random() < 0.4:
            breath = 0.5 * breath + 0.5 * _band_noise(rng, len(part), 3800.0, 7000.0)
        _place_note(buf, start, breath * np.sin(np.pi * part / length) ** 1.3, rng.uniform(0.5, 1.0))
        start += length * rng.uniform(0.75, 1.3)
    return _normalize(buf * _adsr(len(t), 0.2, 0.7))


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
    parser = argparse.ArgumentParser(description="Synthesize the custom soundscape.")
    parser.add_argument("--only", help="Write only tracks in this folder, e.g. mech")
    args = parser.parse_args()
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
        # Own seeds: these never shift the noise in the tracks above
        "mech/step.ogg": _synth_mech_step(np.random.default_rng(1001)),
        "mech/stomp.ogg": _synth_mech_stomp(np.random.default_rng(1002)),
        "mech/jet_ignite.ogg": _synth_mech_jet_ignite(np.random.default_rng(1003)),
        "mech/jet_hover.ogg": _synth_mech_jet_hover(np.random.default_rng(1004)),
        "mech/latch.ogg": _synth_mech_latch(np.random.default_rng(1005)),
        "mech/power_down.ogg": _synth_mech_power_down(np.random.default_rng(1006)),
        "storm/rain.ogg": _synth_storm_rain(np.random.default_rng(1101)),
        "storm/red_rain.ogg": _synth_storm_red_rain(np.random.default_rng(1102)),
        "storm/thunder.ogg": _synth_storm_thunder(np.random.default_rng(1103)),
        "storm/creak.ogg": _synth_storm_creak(np.random.default_rng(1104)),
        "storm/whisper.ogg": _synth_storm_whisper(np.random.default_rng(1105)),
    }
    if args.only:
        tracks = {path: samples for path, samples in tracks.items() if path.startswith(args.only + "/")}
        if not tracks:
            parser.error(f"No tracks in folder {args.only!r}")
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
