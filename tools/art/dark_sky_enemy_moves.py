"""How the Dark Sky enemies move. Idle, walk and attack, like the mod's other enemies, plus the screamer's change.

The screamer is two models. The nice one plays "change", then the game swaps to the other model, which plays "scream". Both are squashed at
the swap, so one seems to burst out of the other.
"""

from creature_motion import clip, keys, sin

SIDES = (("left", 1), ("right", -1))


def shake(t, n=0): return (sin(11 * t + n) + sin(17 * t + 2.3 * n) + sin(23 * t + 3.1 * n) - sin(n) - sin(2.3 * n) - sin(3.1 * n)) / 3


def snap(t, *points):
    """Hold still, then jump to the next value."""
    row = [points[0]]
    for (_, a), (t1, b) in zip(points, points[1:], strict=False): row += [(t1 - .035, a), (t1, b)]
    return keys(t, *row, (1.001, points[-1][1]))


def afloat(high, motion):
    """The same motion, held off the ground."""
    def lifted(t, p): motion(t, p); p.set("root", None, (0, high, 0))
    return lifted


def thunderbolt_moves(m):
    name = "animation.thunderbolt."

    def funnel(p, t, wide, trail=0.0):
        """The funnel whips round, each piece a little behind the one above."""
        for i in (1, 2, 3): p.set(f"funnel_{i}", (wide * i * (sin(t - .13 * i) + sin(.13 * i)) - trail, 0, wide * i * (sin(t + .25 - .13 * i) - sin(.25 - .13 * i))))

    def idle(t, p):
        p.set("root", (0, 0, 1.2 * sin(t)), (0, 1.3 * sin(t), 0))
        puff = 1 + .018 * sin(2 * t); p.set("body", None, None, (puff, 1 + .012 * sin(2 * t - .2) + .012 * sin(.2), puff))
        look = snap(t, (0, 0), (.22, 20), (.5, 20), (.56, -18), (.86, 0))                                      # stares, then its head snaps round
        p.set("head", (0, look, look * .25))
        zap = keys(t, (0, 0), (.3, 0), (.32, 1), (.4, 1), (.42, 0), (.7, 0), (.72, 1), (.78, 1), (.8, 0), (1, 0))     # the hands spark
        funnel(p, 2 * t, 3)
        for side, s in SIDES:
            p.set(f"{side}_antenna", (5 * shake(t, s) * zap, 0, 4 * s * sin(2 * t)))
            p.set(f"{side}_arm", (4 * sin(t), 0, 3 * s * sin(2 * t))); p.set(f"{side}_forearm", (5 * (sin(t - .1) + sin(.1)), 0, 0))
            jolt = zap * abs(shake(2 * t, 2 * s))
            p.set(f"{side}_hand", (0, 0, 9 * zap * shake(2 * t, s)), None, (1 + .3 * jolt, 1 + .22 * jolt, 1 + .3 * jolt))

    def walk(t, p):
        """Leans in and flies at you, funnel streaming behind."""
        p.set("root", (-15, 0, 2.5 * sin(t)), (0, 1 + 1 * sin(2 * t), 0)); p.set("head", (13 - 2 * sin(2 * t - .1), 0, -2 * sin(t)))
        funnel(p, 2 * t, 3, 7)
        for side, s in SIDES:
            p.set(f"{side}_antenna", (-16 + 4 * sin(2 * t - .2), 0, 0))
            p.set(f"{side}_arm", (-12 + 9 * s * sin(t), 0, 9 * s)); p.set(f"{side}_forearm", (-4 + 9 * s * sin(t - .12), 0, 0)); p.set(f"{side}_hand", (0, 0, 4 * shake(t, s)))

    def attack(t, p):
        """Swells up with both bolts overhead, then hurls the lightning forward."""
        rear = keys(t, (0, 0), (.36, 1), (.46, 1), (.56, 0), (1, 0)); hit = keys(t, (0, 0), (.46, 0), (.56, 1), (.76, 1), (1, 0))
        p.set("root", (9 * rear - 12 * hit, 0, 0), (.35 * rear * shake(2 * t), 2.5 * rear - 1.5 * hit, 2.5 * rear - 5 * hit))
        p.set("body", None, None, (1 + .1 * rear - .05 * hit,) * 3); p.set("head", (-5 * rear + 10 * hit, 0, 0))
        for i in (1, 2, 3): p.set(f"funnel_{i}", (9 * rear - 7 * hit, 0, 0))
        for side, s in SIDES:
            p.set(f"{side}_antenna", (14 * rear - 20 * hit, 0, 0))
            p.set(f"{side}_arm", (112 * rear + 86 * hit, 0, 22 * s * rear - 8 * s * hit)); p.set(f"{side}_forearm", (26 * rear + 6 * hit, 0, 0))
            wild = max(rear, hit) * shake(3 * t, s)
            p.set(f"{side}_hand", (0, 0, 8 * wild), None, (1 + .25 * rear + .35 * hit, 1 + .15 * rear + .75 * hit + .12 * wild, 1 + .25 * rear + .35 * hit))

    clip(m, name + "idle", 4.0, afloat(7, idle), 40); clip(m, name + "walk", 1.2, afloat(7, walk), 40); clip(m, name + "attack", .8, afloat(7, attack), 40, loop=False)


NAME = "animation.screamer."


def nice_moves(m):
    def idle(t, p):
        """Bobs along and waves at you."""
        p.set("root", (0, 0, 3 * sin(t)), (0, .7 * sin(2 * t), 0)); p.set("tail", (0, 0, 9 * (sin(2 * t - .15) + sin(.15))))
        wave = keys(t, (0, 0), (.3, 0), (.4, 1), (.78, 1), (.88, 0), (1, 0))
        p.set("head", (2 * sin(2 * t), 0, -5 * sin(t) + 10 * wave)); p.set("hat", (0, 0, 2 * sin(2 * t)))
        p.set("left_arm", (0, 0, 88 * wave + 20 * wave * sin(8 * t) + 4 * sin(2 * t)), (2.2 * wave, 0, -1 * wave)); p.set("right_arm", (0, 0, -4 * sin(2 * t)))

    def walk(t, p):
        """Bounces over, arms out."""
        hop = abs(sin(t)); p.set("root", (-7, 0, 5 * sin(t)), (0, 2.2 * hop, 0), (1.05 - .08 * hop, .95 + .1 * hop, 1.05 - .08 * hop))
        p.set("head", (6, 0, -6 * sin(t))); p.set("tail", (-14, 0, 14 * sin(t - .15))); p.set("hat", None, (0, 1 * max(0, abs(sin(t - .1)) - .2), 0))
        for side, s in SIDES: p.set(f"{side}_arm", (20, 0, s * (42 + 14 * sin(2 * t))))

    def change(t, p):
        """Stops. Holds his head. Shakes harder and harder, then crushes down."""
        stop, grab = keys(t, (0, 0), (.12, 1), (1, 1)), keys(t, (0, 0), (.22, 0), (.36, 1), (1, 1))
        mad = keys(t, (0, 0), (.25, 0), (.85, 1), (1, 1)); crush = keys(t, (0, 0), (.84, 0), (1, 1))
        swell = 1 + .14 * mad
        p.set("root", (0, 0, 5 * mad * shake(2 * t, 1)), (.9 * mad * shake(3 * t), .5 * mad * shake(3 * t, 2), 0), (swell * (1 + .18 * crush), swell * (1 - .42 * crush), swell * (1 + .18 * crush)))
        jerk = snap(t, (0, 0), (.4, 24), (.52, -28), (.62, 20), (.7, -30), (.77, 26), (.84, 0))
        p.set("head", (-20 * stop + 14 * crush, 14 * mad * shake(2 * t, 3), jerk)); p.set("tail", (0, 0, 24 * mad * shake(2 * t, 4)))
        p.set("hat", (0, 0, -14 * mad + 8 * mad * shake(2 * t, 5)))
        for side, s in SIDES: p.set(f"{side}_arm", (0, -24 * s * grab, s * (100 * grab + 5 * mad * shake(3 * t, s))), (.5 * s * grab, 0, -1.4 * grab), (1 + .6 * grab,) * 3)

    clip(m, NAME + "idle", 4.0, afloat(3, idle), 40); clip(m, NAME + "walk", .8, afloat(3, walk), 40); clip(m, NAME + "change", 1.6, afloat(3, change), 40, loop=False)


def mad_moves(m):
    def scream(t, p):
        """Bursts up out of the crushed little fellow, throws his head back and screams."""
        tall = keys(t, (0, .44), (.1, 1.22), (.19, .93), (.27, 1.03), (.35, 1), (1, 1)); wide = keys(t, (0, 1.1), (.1, .86), (.19, 1.06), (.27, .98), (.35, 1), (1, 1))
        yell = keys(t, (0, 0), (.12, 1), (.76, 1), (.95, 0), (1, 0))
        p.set("root", None, (.45 * yell * shake(3 * t), 1.5 * yell + .4 * yell * shake(3 * t, 1), 0), (wide, tall, wide))
        p.set("body", (8 * yell, 0, 0)); p.set("head", (17 * yell + 3 * yell * shake(3 * t, 2), 0, 5 * yell * shake(2 * t, 3)))
        p.set("jaw", (12 * keys(t, (0, 1), (.08, 0), (1, 0)) - 20 * yell + 4 * yell * shake(4 * t, 4), 0, 0))
        fly = keys(t, (0, 0), (.06, 0), (.18, 1), (.34, 0), (1, 0)); p.set("hat", (0, 0, 30 * fly), (0, 7 * fly, 0))                       # the hat pops off and lands again
        p.set("tail", (12 * yell * shake(t, 5), 0, 14 * yell * shake(t, 6)))
        for side, s in SIDES: p.set(f"{side}_arm", (-6 * yell, 0, s * (30 * yell + 4 * yell * shake(3 * t, s)))); p.set(f"{side}_forearm", (0, 0, s * (-34 * yell)))

    def idle(t, p):
        """Heaves for breath, and twitches."""
        p.set("root", (0, 0, 1.5 * sin(t)), (0, 1 * sin(t), 0)); p.set("body", (3 * sin(2 * t), 0, 0))
        twitch = snap(t, (0, 0), (.18, 16), (.27, -9), (.33, 0), (.62, -24), (.8, 0))
        p.set("head", (3 * sin(2 * t - .1) + 3 * sin(.1), twitch * .5, twitch)); p.set("jaw", (4 * sin(2 * t) + 2 * sin(6 * t), 0, 0)); p.set("hat", (0, 0, -.3 * twitch))
        p.set("tail", (5 * sin(t), 0, 9 * (sin(t - .15) + sin(.15))))
        flick = keys(t, (0, 0), (.4, 0), (.43, 1), (.5, 1), (.54, 0), (1, 0))
        for side, s in SIDES: p.set(f"{side}_arm", (0, 0, s * 4 * sin(2 * t))); p.set(f"{side}_forearm", (6 * (sin(2 * t - .1 * s) + s * sin(.1)) + 12 * flick * shake(3 * t, s), 0, 0))

    def walk(t, p):
        """Comes at you flat out, clawing the air."""
        p.set("root", (-20, 0, 4 * sin(t)), (0, 1.1 * sin(2 * t), 0)); p.set("head", (20 + 3 * sin(2 * t), 0, 9 * sin(t - .1))); p.set("jaw", (-6 + 7 * sin(2 * t), 0, 0))
        p.set("tail", (-22 + 5 * sin(2 * t - .2), 0, 14 * sin(t - .2)))
        for side, s in SIDES: p.set(f"{side}_arm", (4 + 20 * s * sin(t), -8 * s, 0)); p.set(f"{side}_forearm", (-20 + 24 * s * sin(t - .12), 0, 0))

    def attack(t, p):
        """Jaw wide, claws up, then he lunges and bites."""
        rear = keys(t, (0, 0), (.32, 1), (.42, 1), (.56, 0), (1, 0)); hit = keys(t, (0, 0), (.42, 0), (.58, 1), (.74, .9), (1, 0))
        p.set("root", (8 * rear - 16 * hit, 0, 0), (0, 2 * rear - 1 * hit, 3 * rear - 8 * hit)); p.set("body", (6 * rear - 9 * hit, 0, 0))
        p.set("head", (10 * rear - 4 * hit, 0, 0)); p.set("jaw", (-24 * rear + 13 * hit, 0, 0)); p.set("tail", (12 * rear - 26 * hit, 0, 0)); p.set("hat", None, (0, 1.6 * keys(t, (0, 0), (.5, 0), (.62, 1), (.8, 0), (1, 0)), 0))
        for side, s in SIDES: p.set(f"{side}_arm", (22 * rear - 16 * hit, 24 * s * hit, 24 * s * rear)); p.set(f"{side}_forearm", (18 * rear - 48 * hit, 0, -10 * s * rear))

    clip(m, NAME + "scream", 1.8, afloat(3.5, scream), 40, loop=False); clip(m, NAME + "idle", 2.4, afloat(3.5, idle), 40)
    clip(m, NAME + "walk", .7, afloat(3.5, walk), 40); clip(m, NAME + "attack", .6, afloat(3.5, attack), 40, loop=False)
