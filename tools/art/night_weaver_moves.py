"""How the night weaver moves: idle, walk, sit and attack, for both forms. The clip names are the same for both, like the mod's other pets."""

from creature_motion import clip, cos, keys, sin, step

SIDES = (("left", 1), ("right", -1))
NAME = "animation.night_weaver."


def stand(m, p, feet=None, pull=1.0):
    """Keep all eight feet where they belong. feet maps a foot to (up, back). pull below 1 draws them in toward the body."""
    for foot, at in m.feet.items():
        leg = foot.replace("shin", "leg")
        up, back = (feet or {}).get(foot, (0, 0))
        p.plant(foot, at, (at[0] * pull, at[1] + up, at[2] * pull + back), [(leg, "rot", 0, 0), (leg, "rot", 1, 0), (leg, "rot", 2, 0), (foot, "rot", 0, 0), (foot, "rot", 2, 0)])


def gait(t, stride, lift):
    """Four feet down while four swing, with a ripple from back to front."""
    feet = {}
    for side, s in SIDES:
        for i in range(1, 5): feet[f"{side}_shin_{i}"] = step(t + (.5 if (i % 2 == 0) == (s > 0) else 0) + .04 * i, stride, lift, .56)
    return feet


def jerk(t, *points):
    """Hold still, then snap to the next value: spiders do not ease."""
    row = [points[0]]
    for (_, a), (t1, b) in zip(points, points[1:], strict=False): row += [(t1 - .03, a), (t1, b)]
    return keys(t, *row, (1.001, points[-1][1]))


def weaver_moves(m):
    def idle(t, p):
        breath = sin(2 * t)
        p.set("root", (0, 0, .5 * sin(t)), (0, -.5 + .35 * breath, 0))
        p.set("torso", (1.3 * breath, 3 * sin(t), 0)); p.set("spikes", (-1.5 * sin(2 * t - .15), 0, 0))
        tilt = jerk(t, (0, 0), (.18, 13), (.4, 13), (.46, -4), (.62, -15), (.88, 0))
        p.set("neck", (0, tilt * .4, 0)); p.set("head", (-.8 * breath, tilt * .5, tilt))
        p.set("jaws", (4 * sin(4 * t) - 3, 0, 0))
        for side, s in SIDES:
            p.set(f"{side}_arm", (3 * sin(2 * t - .1), 0, 2 * s * breath)); p.set(f"{side}_forearm", (6 * sin(2 * t - .25 - .05 * s), 4 * s * sin(t), 0))
        tap = max(0, sin(4 * t)) if .5 < t < 1 else 0                                                                                     # one front foot taps the ground
        stand(m, p, {"left_shin_1": (3.5 * tap, -1.2 * tap)})

    def walk(t, p):
        p.set("root", (0, 1.5 * sin(t), 1.2 * sin(t)), (0, -1 + .45 * cos(2 * t), 0))
        p.set("torso", (-6 + 1.5 * sin(2 * t), -3 * sin(t), -1.5 * sin(t))); p.set("neck", (3, 1.5 * sin(t), 0)); p.set("head", (3 - 1.5 * sin(2 * t - .1), 0, 0))
        p.set("jaws", (3 * sin(2 * t), 0, 0)); p.set("spikes", (1.5 * sin(2 * t - .2), 0, 0))
        for side, s in SIDES: p.set(f"{side}_arm", (7 * s * sin(t), 0, 2 * s)); p.set(f"{side}_forearm", (5 * s * sin(t - .12), 0, 0))
        stand(m, p, gait(t, 9, 4.5))

    def sit(t, p):
        """Folds down between its own knees."""
        breath = sin(t)
        p.set("root", None, (0, -10 + .25 * breath, 0)); p.set("torso", (-5 + breath, 0, 0)); p.set("neck", (3, 0, 0))
        tilt = jerk(t, (0, 0), (.3, 11), (.66, 0))
        p.set("head", (-2 - breath, tilt * .5, tilt)); p.set("jaws", (2 * sin(2 * t), 0, 0)); p.set("spikes", (-1.5 * breath, 0, 0))
        for side, s in SIDES: p.set(f"{side}_arm", (-6 + breath, 0, -4 * s)); p.set(f"{side}_forearm", (-24 + 2 * breath, 14 * s, 0))
        stand(m, p, pull=.9)

    def attack(t, p):
        """Rears up with both arms and its front legs high, then comes down on you."""
        rear = keys(t, (0, 0), (.32, 1), (.42, 1), (.56, 0), (1, 0))
        hit = keys(t, (0, 0), (.42, 0), (.58, 1), (.72, .9), (1, 0))
        p.set("root", (5 * rear - 4 * hit, 0, 0), (0, 1 * rear - 2.5 * hit, 2 * rear - 4.5 * hit))
        p.set("torso", (13 * rear - 21 * hit, 0, 0)); p.set("neck", (-6 * rear + 9 * hit, 0, 0)); p.set("head", (-4 * rear + 8 * hit, 0, 0)); p.set("jaws", (20 * rear - 12 * hit, 0, 0))
        for side, s in SIDES:
            p.set(f"{side}_arm", (38 * rear - 8 * hit, 0, 36 * s * rear - 8 * s * hit)); p.set(f"{side}_forearm", (12 * rear - 34 * hit, 14 * s * hit, -62 * s * rear))
            p.set(f"{side}_brow", (0, 0, 5 * s * max(rear, hit)))
        stand(m, p, {f"{side}_shin_1": (9 * rear, -5 * rear - 3 * hit) for side, _ in SIDES})

    clip(m, NAME + "idle", 4.8, idle, 64); clip(m, NAME + "walk", .8, walk, 20)
    clip(m, NAME + "sit", 4.0, sit, 48); clip(m, NAME + "attack", .7, attack, 18, loop=False)


def hatchling_moves(m):
    def idle(t, p):
        breath = sin(2 * t)
        p.set("root", None, (0, -.2 + .2 * breath, 0)); p.set("torso", (1.5 * breath, 0, 2 * sin(t)))
        tilt = jerk(t, (0, 0), (.2, 14), (.42, -14), (.66, 0))
        p.set("head", (-1.5 * breath, tilt * .3, tilt))
        reach = keys(t, (0, 0), (.62, 0), (.7, 1), (.78, .2), (.86, 1), (.96, 0), (1, 0))                                                  # up, up
        for side, s in SIDES: p.set(f"{side}_arm", (4 * breath + 16 * reach, 0, 9 * s * reach)); p.set(f"{side}_forearm", (5 * sin(2 * t - .2) + 14 * reach, 0, 0))
        stand(m, p)

    def walk(t, p):
        p.set("root", (0, 0, 2.5 * sin(t)), (0, .1 + .35 * cos(2 * t), 0)); p.set("torso", (-3, 0, -2 * sin(t))); p.set("head", (3 * sin(2 * t - .15), 0, 5 * sin(t - .15)))
        for side, s in SIDES: p.set(f"{side}_arm", (8 * sin(2 * t - .1), 0, 6 * s + 5 * sin(t))); p.set(f"{side}_forearm", (9 * sin(2 * t - .25), 0, 0))
        stand(m, p, gait(t, 3.4, 1.6))

    def sit(t, p):
        breath = sin(t)
        p.set("root", None, (0, -3.2 + .1 * breath, 0)); p.set("torso", (-2 + breath, 0, 0))
        tilt = jerk(t, (0, 0), (.35, 12), (.7, 0))
        p.set("head", (-4 - 1.5 * breath, 0, tilt))
        for side, s in SIDES: p.set(f"{side}_arm", (-12 + breath, 0, -6 * s)); p.set(f"{side}_forearm", (-30 + 2 * breath, 18 * s, 0))
        stand(m, p, pull=.92)

    def attack(t, p):
        """Arms up, then a headlong bite."""
        rear, hit = keys(t, (0, 0), (.3, 1), (.4, 1), (.56, 0), (1, 0)), keys(t, (0, 0), (.4, 0), (.58, 1), (.7, .9), (1, 0))
        p.set("root", (6 * rear - 6 * hit, 0, 0), (0, .8 * rear - .9 * hit, .8 * rear - 2 * hit)); p.set("torso", (12 * rear - 20 * hit, 0, 0)); p.set("head", (12 * rear - 8 * hit, 0, 0))
        for side, s in SIDES: p.set(f"{side}_arm", (30 * rear - 20 * hit, 0, 22 * s * rear)); p.set(f"{side}_forearm", (20 * rear - 40 * hit, 0, 0))
        stand(m, p, {f"{side}_shin_1": (3 * rear, -1.5 * rear - 1 * hit) for side, _ in SIDES})

    clip(m, NAME + "idle", 4.0, idle, 60); clip(m, NAME + "walk", .5, walk, 16)
    clip(m, NAME + "sit", 3.2, sit, 48); clip(m, NAME + "attack", .55, attack, 16, loop=False)
