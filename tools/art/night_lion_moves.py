"""How the night lion moves: idle, walk, sit and attack, for both forms. The clip names are the same for both, like the mod's other pets."""

from creature_motion import Pose, clip, cos, keys, sin, step

ENDS = (("front", -1), ("back", 1))
SIDES = (("left", 1), ("right", -1))
NAME = "animation.night_lion."


def tail(p, count, t, wave, raise_=0):
    """A wave that runs down the tail, so the tip follows late."""
    for i in range(1, count + 1): p.set(f"tail_{i}", (raise_ * (i == 1), wave * (.6 + .15 * i) * sin(t - i * .11), 0))


def ears(p, t, at):
    """A quick twitch, one ear after the other."""
    for (side, s), late in zip(SIDES, (0, .06), strict=True):
        k = keys(t, (0, 0), (at + late, 0), (at + late + .03, 1), (at + late + .06, .1), (at + late + .09, .8), (at + late + .14, 0), (1, 0))
        p.set(f"{side}_ear", (0, 0, -16 * s * k))


# ---- the evolved lion: heavy, low and quiet

def stand(m, p, feet, seeds=None):
    """Put each paw where it belongs, flat on the ground. feet maps a paw to (up, back, toe tilt)."""
    for side, _ in SIDES:
        for end, _ in ENDS:
            paw = f"{side}_{end}_paw"
            leg, shin = paw.replace("paw", "leg"), paw.replace("paw", "shin")
            up, back, tilt = feet.get(paw, (0, 0, 0))
            rest = Pose(m).where(paw, m.feet[paw])
            a, b = (seeds or {}).get(end, (-8, 14) if end == "front" else (9, -15))
            p.plant(paw, m.feet[paw], rest + (0, up, back), [(leg, "rot", 0, a), (shin, "rot", 0, b), (leg, "rot", 2, 0)])
            p.set(paw, (-sum(p.rot.get(k, (0, 0, 0))[0] for k in ("body", leg, shin)) + tilt, 0, -p.rot.get("body", (0, 0, 0))[2] - p.rot[leg][2]))


def lion_moves(m):
    def idle(t, p):
        breath = sin(2 * t - .2)
        p.set("body", (.5 * breath, 0, 0), (0, -1 + .35 * breath, 0))
        look = keys(t, (0, 0), (.12, 0), (.24, 13), (.42, 13), (.56, -11), (.76, -11), (.9, 0), (1, 0))
        p.set("neck", (-3 + breath, look * .6, 0)); p.set("head", (1 - .8 * breath, look * .7, look * .25))
        p.set("jaw", (-3 - 2.5 * breath, 0, 0)); p.set("spikes", (.8 * sin(2 * t - .35), 0, 0))
        for side, s in SIDES: p.set(f"{side}_brow", (0, 0, 4 * s * keys(t, (0, 0), (.4, 0), (.5, 1), (.75, 1), (.85, 0), (1, 0))))
        ears(p, t, .3); tail(p, 5, t, 9)
        stand(m, p, {})

    def walk(t, p):
        p.set("body", (.8 * sin(2 * t), 1.8 * sin(t), 2.2 * sin(t + .1)), (0, -2.2 + .5 * cos(2 * t), 0))
        p.set("neck", (-9 + 1.8 * sin(2 * t + .2), -2.4 * sin(t), -1.6 * sin(t + .1))); p.set("head", (8 - 1.6 * sin(2 * t + .1), 1.2 * sin(t - .1), 0))
        p.set("jaw", (-2 + 1.5 * sin(2 * t), 0, 0)); p.set("mane", (1.4 * sin(2 * t - .15), 0, 1.6 * sin(t - .15))); p.set("spikes", (0, 0, -1.2 * sin(t)))
        tail(p, 5, t, 8, -4)
        feet = {}
        for paw, late in (("left_back_paw", 0), ("left_front_paw", .25), ("right_back_paw", .5), ("right_front_paw", .75)):      # one paw at a time, like a cat
            up, back = step(t - late, 11, 4, .64)
            feet[paw] = (up, back, -7 * up)
        stand(m, p, feet)

    def sit(t, p):
        breath = sin(t)
        p.set("body", (32 + .5 * breath, 0, 0), (0, -5 + .15 * breath, 0))
        look = keys(t, (0, 0), (.15, 0), (.3, 12), (.6, 12), (.75, 0), (1, 0))
        p.set("neck", (-17 - .6 * breath, look * .5, 0)); p.set("head", (-13 - .5 * breath, look * .5, look * .3)); p.set("jaw", (5 - 1.5 * breath, 0, 0))
        for i, a in enumerate((-24, -32, 16, 22, 6), 1): p.set(f"tail_{i}", (a, -11 - i, 0))
        for i in (4, 5): p.set(f"tail_{i}", (-7 * max(0, sin(2 * t - .1 * i)), 0, 0))                                                 # the tip taps
        ears(p, t, .62)
        feet = {f"{side}_{end}_paw": ((0, 1.5, 0) if end == "front" else (0, -6, 0)) for side, _ in SIDES for end, _ in ENDS}
        stand(m, p, feet, seeds={"front": (-36, 8), "back": (50, -125)})

    def attack(t, p):
        """Drop back, spring forward, right paw first, jaws wide."""
        p.set("body", (keys(t, (0, 0), (.28, -5), (.52, 7), (.7, 4), (1, 0)), keys(t, (0, 0), (.28, -5), (.52, 7), (1, 0)), 0),
              (0, keys(t, (0, 0), (.28, -4.5), (.5, -2.2), (.7, -2.6), (1, 0)), keys(t, (0, 0), (.28, 3.5), (.5, -6), (.68, -5), (1, 0))))
        p.set("neck", (keys(t, (0, 0), (.28, 9), (.52, -9), (.7, -7), (1, 0)), 0, 0)); p.set("head", (keys(t, (0, 0), (.28, 4), (.5, 5), (1, 0)), 0, 0))
        p.set("jaw", (keys(t, (0, 0), (.25, -6), (.46, -24), (.6, 14), (.75, 8), (1, 0)), 0, 0)); p.set("mane", (keys(t, (0, 0), (.3, -5), (.55, 7), (1, 0)), 0, 0))
        for side, s in SIDES: p.set(f"{side}_ear", (keys(t, (0, 0), (.25, 22), (.75, 22), (1, 0)), 0, 0)); p.set(f"{side}_brow", (0, 0, 6 * s * keys(t, (0, 0), (.25, 1), (.75, 1), (1, 0))))
        for i in range(1, 6): p.set(f"tail_{i}", (keys(t, (0, 0), (.28, 5), (.55, -9), (1, 0)), keys(t, (0, 0), (.3, 5), (.6, -5), (1, 0)), 0))
        up = keys(t, (0, 0), (.14, 1.5), (.4, 13), (.58, 0), (1, 0))                                                                 # the right paw goes up, over and down
        reach = keys(t, (0, 0), (.2, 1), (.42, -13), (.58, -12), (.76, -11), (1, 0))
        stand(m, p, {"right_front_paw": (up, reach, 3.2 * up)})

    clip(m, NAME + "idle", 5.0, idle, 10); clip(m, NAME + "walk", 1.1, walk, 40)
    clip(m, NAME + "sit", 4.0, sit, 10); clip(m, NAME + "attack", .65, attack, 40, loop=False)


# ---- the cub: short legs, big head, everything bounces

def cub_moves(m):
    def paws(p, feet):
        for side, _ in SIDES:
            for end, _ in ENDS:
                paw = f"{side}_{end}_paw"; leg = paw.replace("paw", "leg")
                up, back = feet.get(paw, (0, 0))
                p.plant(paw, m.feet[paw], Pose(m).where(paw, m.feet[paw]) + (0, up, back), [(leg, "rot", 0, 0), (leg, "pos", 1, 0)], (1, 2))
                p.set(paw, (-p.rot.get("body", (0, 0, 0))[0] - p.rot[leg][0] - 9 * up, 0, -p.rot.get("body", (0, 0, 0))[2]))

    def idle(t, p):
        breath = sin(2 * t)
        p.set("body", (.8 * breath, 0, 0), (0, -.2 + .2 * breath, 0))
        lean = keys(t, (0, 0), (.15, 0), (.24, 1), (.5, 1), (.6, -1), (.82, -1), (.92, 0), (1, 0))                                   # head tilts one way, then the other
        p.set("neck", (breath, 5 * lean, 0)); p.set("head", (-1.2 * breath, 4 * lean, 12 * lean)); p.set("jaw", (-3 - 3 * sin(4 * t), 0, 0))
        ears(p, t, .32)
        for i in range(1, 5): p.set(f"tail_{i}", (0, 13 * sin(4 * t - i * .1), 0))                                                           # wagging
        paws(p, {})

    def walk(t, p):
        p.set("body", (2.5 * sin(2 * t), 0, 3 * sin(t)), (0, .15 + .45 * cos(2 * t + .1), 0))
        p.set("neck", (-3 * sin(2 * t - .1), 0, -2 * sin(t))); p.set("head", (3 * sin(2 * t - .2), 0, 5 * sin(t - .12)))
        for side, s in SIDES: p.set(f"{side}_ear", (9 * sin(2 * t - .25), 0, 5 * s * sin(2 * t - .25)))                                    # ears flap a beat behind
        p.set("spikes", (0, 0, -2 * sin(t))); tail(p, 4, t, 13, -8)
        paws(p, {paw: step(t - late, 3.6, 1.5, .55) for paw, late in (("left_front_paw", 0), ("right_back_paw", 0), ("right_front_paw", .5), ("left_back_paw", .5))})

    def sit(t, p):
        breath = sin(t)
        p.set("body", (26 + .8 * breath, 0, 0), (0, -2.2 + .1 * breath, 0))
        lean = keys(t, (0, 0), (.3, 0), (.42, 1), (.7, 1), (.82, 0), (1, 0))
        p.set("neck", (-14 - breath, 0, 0)); p.set("head", (-9, 5 * lean, 11 * lean)); p.set("jaw", (-2 - 2 * breath, 0, 0))
        for i, a in enumerate((-17, 0, 9, 3), 1): p.set(f"tail_{i}", (a, 14 * sin(2 * t - i * .1), 0))
        ears(p, t, .5)
        paws(p, {})
        for side, s in SIDES:                                                                                                             # back legs stick straight out
            p.rot[f"{side}_back_leg"], p.pos[f"{side}_back_leg"] = [56, -9 * s, 0], [0, -.3, 0]
            p.rot[f"{side}_back_paw"] = [-4 + 7 * sin(2 * t + .2 * s), 0, 0]

    def attack(t, p):
        """A hop and a chomp."""
        air = keys(t, (0, 0), (.25, 0), (.48, 1), (.72, 0), (1, 0))
        p.set("body", (keys(t, (0, 0), (.22, -7), (.42, 15), (.7, -8), (1, 0)), 0, 0), (0, keys(t, (0, 0), (.22, -.9), (.3, -.4), (.48, 3), (.72, -.5), (1, 0)), keys(t, (0, 0), (.22, 1.5), (.55, -5), (.72, -4.5), (1, 0))))
        p.set("neck", (keys(t, (0, 0), (.22, 5), (.45, 4), (.68, -4), (1, 0)), 0, 0)); p.set("jaw", (keys(t, (0, 0), (.2, -4), (.45, -32), (.64, 5), (1, 0)), 0, 0))
        paws(p, {paw: (0, p.pos["body"][2]) for paw in m.feet})
        for side, s in SIDES:
            p.set(f"{side}_ear", (28 * air, 0, 0))
            for end, _ in ENDS:                                                                                                            # legs tuck as it leaves the ground
                leg, paw = f"{side}_{end}_leg", f"{side}_{end}_paw"
                away = ((48, 0, 8 * s), (10, 0, 0)) if end == "front" else ((-42, 0, 0), (14, 0, 0))
                p.rot[leg], p.rot[paw] = ([a * (1 - air) + b * air for a, b in zip(p.rot[k], v, strict=True)] for k, v in zip((leg, paw), away, strict=True))
                p.pos[leg] = [v * (1 - air) for v in p.pos[leg]]
        for i in range(1, 5): p.set(f"tail_{i}", (keys(t, (0, 0), (.22, -8), (.5, 11), (1, 0)), 0, 0))

    clip(m, NAME + "idle", 4.0, idle, 10); clip(m, NAME + "walk", .6, walk, 40)
    clip(m, NAME + "sit", 3.2, sit, 10); clip(m, NAME + "attack", .5, attack, 40, loop=False)
