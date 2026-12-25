"""How the two Dark Sky bosses move: idle, walk, attack and telegraph, like the mod's other bosses. The Spindle also has peek, hang, wave and rise, for
when it watches you from behind something, and a quick way to hide again from each.

The arms are posed by where each part points, as seen from the chest: x is out to the side, y is up, and minus z is forward. The feet are planted.
"""

import numpy as np

from creature_motion import clip, keys, sin, step, swing, turn
from dark_sky_enemy_moves import SIDES, shake, snap


class Limbs:
    """Arms and legs for one boss. ways is {hand: the way it points at rest, on the left}."""

    def __init__(self, m, ways):
        self.rest = {g["name"]: np.array(g["origin"], float) for g in m.groups}
        self.ways = ways

    def stand(self, p, steps=None):
        """Plant the feet flat on the floor. steps is {side: (how high, how far back)}."""
        for side, s in SIDES:
            leg, shin, foot = (f"{side}_{b}" for b in ("leg", "shin", "foot"))
            lift, back = (steps or {}).get(side, (0, 0)); ankle = self.rest[foot]
            p.plant(shin, ankle, ankle + (0, lift, back), [(leg, "rot", 0, 0), (leg, "rot", 2, 0), (shin, "rot", 0, 0)])
            p.face(foot, turn(-3.5 * lift, 0, 0))                                      # toes hang as it lifts

    def arm(self, p, n, s, t, *points):
        """points are (time, upper arm, forearm, hand). Each is a direction, or None for how it rests. s mirrors them."""
        upper, fore, hand = f"{n}_arm", f"{n}_forearm", f"{n}_hand"
        along = self.rest[fore] - self.rest[upper], self.rest[hand] - self.rest[fore], np.array(self.ways[n.split("_")[-1]], float) * (s, 1, 1)
        for i, (bone, still) in enumerate(zip((upper, fore, hand), along, strict=True)):
            still = still / np.linalg.norm(still)
            row = []
            for point in points:
                way = still if point[i + 1] is None else np.array(point[i + 1], float) * (s, 1, 1)
                row.append((point[0], way / np.linalg.norm(way)))
            p.aim(bone, still, keys(t, *row), "torso")

    def reach(self, p, n, wrist, elbow, way, steady=False):
        """Put a wrist at a spot in the world. elbow is roughly the way the elbow sticks out, and way is where the hand points.

        steady works each turn out from the world, not from the part before it. Use it when the body is lying down, or an arm can roll right over in one key.
        """
        upper, fore, hand = f"{n}_arm", f"{n}_forearm", f"{n}_hand"
        first, second = self.rest[fore] - self.rest[upper], self.rest[hand] - self.rest[fore]
        a, b, start = np.linalg.norm(first), np.linalg.norm(second), p.where("torso", self.rest[upper])
        line = np.array(wrist, float) - start; far = np.linalg.norm(line); line /= far; far = min(max(far, abs(a - b) + .1), a + b - .1)
        along = (a * a - b * b + far * far) / (2 * far); side = np.array(elbow, float); side -= line * (side @ line); side /= np.linalg.norm(side)
        bend = start + line * along + side * max(a * a - along * along, 0) ** .5
        for bone, along, to in ((upper, first, bend - start), (fore, second, start + line * far - bend), (hand, np.array(self.ways[n.split("_")[-1]], float) * (np.sign(self.rest[upper][0]), 1, 1), way)):
            if steady: p.face(bone, swing(along, to))
            else: p.aim(bone, along, to)


def spindle_moves(m):
    name = "animation.spindle."
    body = Limbs(m, {"upper": (-.05, -.86, -.5), "lower": (.05, -.97, -.22)})

    def sway(p, t, k=1.0):
        """The arms hang and drift, never quite still."""
        for side, s in SIDES:
            p.set(f"{side}_upper_arm", (0, 0, 3 * s * k * sin(t))); p.set(f"{side}_upper_forearm", (4 * k * (sin(t - .12 * s) + s * sin(.12)), 0, 0)); p.set(f"{side}_upper_hand", (6 * k * (sin(2 * t - .1 * s) + s * sin(.1)), 0, 0))
            p.set(f"{side}_lower_arm", (3 * k * sin(t) * s, 0, 2 * s * k * sin(t))); p.set(f"{side}_lower_forearm", (4 * k * (sin(t - .2) + sin(.2)), 0, 0)); p.set(f"{side}_lower_hand", (5 * k * (sin(2 * t - .2) + sin(.2)), 0, 0))

    def idle(t, p):
        """Breathes in rattles. The head drops over to the other shoulder, too fast, and stays there."""
        breath = sin(2 * t)
        p.set("hips", (0, 0, .8 * sin(t)), (.5 * sin(t), -1 + .6 * breath, 0)); p.set("torso", (-1.6 * breath, 0, -.8 * sin(t))); body.stand(p); sway(p, t)
        flop = snap(t, (0, 0), (.24, -38), (.3, -31), (.66, 9), (.74, 0))
        p.set("neck", (1.5 * breath, .2 * flop, .3 * flop)); p.set("head", (0, .25 * flop, .7 * flop + 1.2 * shake(t)))
        p.set("jaw", (3 * breath - 5 * keys(t, (0, 0), (.3, 0), (.36, 1), (.6, 1), (.68, 0), (1, 0)), 0, 2 * shake(t, 2)))

    def walk(t, p):
        """Long slow strides, bent forward, with the head held dead level."""
        p.set("hips", (-7, 5 * sin(t + .25), 2.5 * sin(t)), (1.2 * sin(t), -2.6 + 1.5 * sin(2 * t + .1), 0)); p.set("torso", (-9 + 1.5 * sin(2 * t), -9 * sin(t + .25), -3 * sin(t)))
        body.stand(p, {"left": step(t, 21, 6.5, .6), "right": step(t + .5, 21, 6.5, .6)})
        p.set("neck", (6, 0, 0)); p.set("head", (9 - 1.5 * sin(2 * t), 4 * sin(t + .25), 2 * sin(t))); p.set("jaw", (4 * sin(2 * t - .1), 0, 2 * sin(t)))
        for side, s in SIDES:
            p.set(f"{side}_upper_arm", (8 * s * sin(t + .2), 14 * s, 0)); p.set(f"{side}_upper_forearm", (8 + 7 * s * sin(t + .1), 0, 0)); p.set(f"{side}_upper_hand", (10 * sin(2 * t + .2 * s), 0, 0))
            p.set(f"{side}_lower_arm", (12 - 20 * s * sin(t + .25), 0, 0)); p.set(f"{side}_lower_forearm", (6 - 12 * s * sin(t + .13), 0, 0)); p.set(f"{side}_lower_hand", (-8 * s * sin(t), 0, 0))

    def attack(t, p):
        """The top claws come down from over its head, and the bottom pair grabs."""
        rear = keys(t, (0, 0), (.38, 1), (.46, 1), (.56, 0), (1, 0)); hit = keys(t, (0, 0), (.46, 0), (.56, 1), (.74, 1), (1, 0))
        p.set("hips", (3 * rear - 8 * hit, 0, 0), (0, 1 * rear - 6 * hit, 3 * rear - 6 * hit)); p.set("torso", (12 * rear - 24 * hit, 0, 0)); body.stand(p)
        p.set("neck", (4 * rear + 10 * hit, 0, 0)); p.set("head", (6 * rear + 14 * hit, 0, -11 * (rear + hit))); p.set("jaw", (-10 * rear + 7 * hit, 0, 0), (0, -1.2 * rear, 0))
        for side, s in SIDES:
            body.arm(p, f"{side}_upper", s, t, (0, None, None, None), (.38, (.75, .7, .3), (.25, 1, -.1), (.1, .7, -.7)), (.46, (.75, .75, .35), (.25, 1, 0), (.1, .8, -.6)),
                     (.56, (.45, .1, -.9), (-.12, -.5, -.85), (-.1, -.85, -.5)), (.74, (.45, -.1, -.9), (-.15, -.65, -.75), (-.1, -.9, -.35)), (1, None, None, None))
            body.arm(p, f"{side}_lower", s, t, (0, None, None, None), (.44, (.8, -.6, .5), (.35, -.7, -.6), (.1, -.2, -1)), (.6, (.45, -.5, -.8), (-.12, .1, -1), (-.15, .1, -1)),
                     (.76, (.35, -.55, -.75), (-.3, .1, -1), (-.4, .1, -.9)), (1, None, None, None))

    def telegraph(t, p):
        """Curls up with its face in its hands and shakes. Then it opens out to its full height and screams."""
        curl = keys(t, (0, 0), (.2, 1), (.46, 1), (.56, 0), (1, 0)); yell = keys(t, (0, 0), (.46, 0), (.58, 1), (.88, 1), (1, 0))
        fear = curl * keys(t, (0, 0), (.16, 0), (.42, 1), (.56, 0), (1, 0))
        p.set("hips", (-6 * curl + 3 * yell, 0, 0), (.4 * fear * shake(3 * t), -8 * curl + 1.2 * yell, 2 * curl)); p.set("torso", (-24 * curl + 15 * yell, 0, 1.5 * yell * shake(3 * t, 1))); body.stand(p)
        p.set("neck", (-8 * curl + 5 * yell, 0, 0)); p.set("head", (-10 * curl + 20 * yell, 26 * fear * shake(3 * t, 2), -11 * (curl + yell) + 14 * fear * shake(3 * t, 4) + 3 * yell * shake(3 * t, 3)))
        p.set("jaw", (12 * curl - 15 * yell + 3 * yell * shake(4 * t, 5), 0, 0), (0, 1.5 * curl - 2 * yell, 0))
        for side, s in SIDES:
            j = .05 * (curl + yell) * shake(3 * t, s)
            body.arm(p, f"{side}_upper", s, t, (0, None, None, None), (.2, (.6, -.6, -.45), (-.5, .55, -.6), (-.2, .95, .15)), (.46, (.6, -.62, -.42), (-.54, .56, -.58), (-.25, .95, .25)),
                     (.58, (.85, .5, .1), (.6, .8 + j, -.1), (.35, .8, -.5)), (.88, (.85, .55, .15), (.65, .75 - j, 0), (.4, .8, -.45)), (1, None, None, None))
            body.arm(p, f"{side}_lower", s, t, (0, None, None, None), (.2, (.7, -.7, -.1), (-.75, .1, -.65), (-.95, .2, 0)), (.46, (.65, -.75, -.1), (-.8, .15, -.6), (-.95, .25, .1)),
                     (.58, (.9, -.35, .1), (.8, .1 - j, -.5), (.6, .3, -.7)), (.88, (.95, -.3, .15), (.85, .15 + j, -.45), (.65, .35, -.65)), (1, None, None, None))

    def behind(p, s, out, tilt, grips):
        """Standing behind a one-block trunk whose middle is 22.7 in front of it. out is how far the face is past the edge, s is which edge.

        grips is how far round the trunk each hand is, from 0 (tucked in) to 1: top hand, bottom hand, then the top hand on the far edge.
        """
        p.set("hips", (0, 0, -3 * s * out), (3.5 * s * out, -13, 0)); p.set("torso", (0, 0, -9 * s * out)); body.stand(p); p.set("neck", (0, 0, -12 * s * out))          # crouched, to stay under the branches
        p.face("head", turn(3, 0, -s * out * tilt)); p.set("jaw", (4, 0, 0))
        near, far = ("left", "right") if s > 0 else ("right", "left")
        for n, side, grip, high in ((f"{near}_upper", s, grips[0], 56), (f"{near}_lower", s, grips[1], 36), (f"{far}_upper", -s, grips[2], 66), (f"{far}_lower", -s, 0, 0)):
            tucked = np.array((6.2 * side, 36 if "upper" in n else 25, -7.0)); beside = np.array((14.0 * side, high - 3, -17)); round_ = np.array((11.2 * side, high, -29.5))
            wrist = keys(grip, (0, tucked), (.5, beside), (1, round_))
            body.reach(p, n, wrist, (.8 * side, -.5, .3) if grip else (0, -.3, 1), keys(grip, (0, np.array((0, -1, -.1))), (.5, np.array((.15 * side, .2, -1))), (1, np.array((-.93 * side, .12, -.3)))))

    def peek(s):
        def motion(t, p):
            """Fingers come round the trunk, one hand at a time. Then an eye. Then the rest of the face, and the head slowly tips over. Then it slips back."""
            grips = [keys(t, (0, 0), (a, 0), (a + .1, 1), (b, 1), (b + .06, 0), (1, 0)) for a, b in ((.03, .92), (.12, .9), (.2, .91))]
            out = keys(t, (0, 0), (.26, 0), (.36, .55), (.48, .55), (.58, 1), (.86, 1), (.93, 0), (1, 0))
            behind(p, s, out, keys(t, (0, 8), (.6, 8), (.84, 34), (1, 8)), grips)
        return motion

    def hide(s):
        def motion(t, p):
            """You looked too long. The face is gone at once, and the fingers go after it."""
            behind(p, s, keys(t, (0, 1), (.4, 0), (1, 0)), 34 - 26 * t, [keys(t, (0, 1), (a, 1), (a + .5, 0), (1, 0)) for a in (.35, .25, .45)])
        return motion

    def hang(p, s, out, tilt, grips, drop):
        """The same, but upside down on the back of the trunk. It is worked out standing up, then the whole creature is turned over, which swaps its sides."""
        behind(p, -s, out, tilt, grips); body.stand(p, {side: (0, -9) for side, _ in SIDES})
        p.set("root", (0, 0, 180), (0, 112 - 7 * drop, 0))

    def hanging(s):
        def motion(t, p):
            """Hands come round, then the face, upside down. Then the head turns right way up while the rest of it stays where it is."""
            grips = [keys(t, (0, 0), (a, 0), (a + .1, 1), (b, 1), (b + .06, 0), (1, 0)) for a, b in ((.1, .92), (.03, .9), (.16, .91))]
            hang(p, s, keys(t, (0, 0), (.24, 0), (.38, 1), (.86, 1), (.93, 0), (1, 0)), keys(t, (0, 8), (.5, 8), (.56, 60), (.62, 60), (.76, 172), (.86, 172), (1, 8)), grips, keys(t, (0, 0), (.38, 0), (.5, 1), (.86, 1), (1, 0)))
        return motion

    def hang_hide(s):
        def motion(t, p): hang(p, s, keys(t, (0, 1), (.4, 0), (1, 0)), keys(t, (0, 172), (.5, 8), (1, 8)), [keys(t, (0, 1), (a, 1), (a + .5, 0), (1, 0)) for a in (.35, .25, .45)], 1 - t)
        return motion

    def waving(p, s, up, rock, out):
        """Only one hand, out past the edge of the trunk, and later an eye."""
        behind(p, s, out, 8, (0, 0, 0)); n = f"{'left' if s > 0 else 'right'}_upper"
        spot = keys(up, (0, np.array((6.2 * s, 36, -7.0))), (.45, np.array((13.5 * s, 50, -8))), (1, np.array((19.5 * s, 64, -12))))
        body.reach(p, n, spot, (.8 * s, -.5, .3) if up else (0, -.3, 1), (0, -1, -.1)); p.face(f"{n}_hand", turn(170 * up - 8 * up * rock, 0, (-14 * up + 20 * rock) * s))

    def wave(s):
        def motion(t, p):
            """One long hand comes out and waves, much too slowly. It stops. Then an eye comes out to see if you waved back."""
            waving(p, s, keys(t, (0, 0), (.05, 0), (.18, 1), (.88, 1), (.96, 0), (1, 0)), keys(t, (0, 0), (.2, 0), (.26, 1), (.33, -1), (.4, 1), (.47, -1), (.54, 0), (1, 0)), keys(t, (0, 0), (.6, 0), (.72, .8), (.84, .8), (.9, 0), (1, 0)))
        return motion

    def wave_hide(s):
        def motion(t, p): waving(p, s, keys(t, (0, 1), (.3, 1), (1, 0)), 0, .8 * keys(t, (0, 1), (.4, 0), (1, 0)))
        return motion

    def low(p, up, grip, tilt, near):
        """On all fours behind something two blocks tall, whose middle is 68 in front of it. up is how far the head is over the top, and near is how far it has crawled in."""
        p.set("hips", (0, 0, 0), (0, -27 + 4 * up, 0)); body.stand(p); p.set("root", None, (0, 0, -17 * near)); p.set("torso", (-78 + 18 * up, 0, 0)); p.set("neck", (-6 + 16 * up, 0, 0))
        p.face("head", turn(-84 * (1 - up) + 4 * up, 0, -tilt)); p.set("jaw", (4, 0, 0))
        for (n, side, wide, g) in (("left_upper", 1, 19, grip[0]), ("right_upper", -1, 19, grip[1]), ("left_lower", 1, 9, 0), ("right_lower", -1, 9, 0)):
            down, edge, over = np.array((wide * side, 14, -40)), np.array((wide * side, 33, -55)), np.array((wide * side, 37.5, -70))
            way = keys(g, (0, np.array((0, -.6, -.8))), (.5, np.array((0, .5, -.9))), (1, np.array((-.12 * side, -.62, -.78))))
            body.reach(p, n, keys(g, (0, down), (.5, edge), (1, over)), (side, .1, .4), way, steady=True)

    def rise(t, p):
        """Fingers hook over the top, one hand at a time. Then the eyes come up over the edge, stop, and tip to one side."""
        low(p, keys(t, (0, 0), (.24, 0), (.42, .8), (.56, .8), (.66, 1), (.86, 1), (.94, 0), (1, 0)), [keys(t, (0, 0), (a, 0), (a + .11, 1), (b, 1), (b + .06, 0), (1, 0)) for a, b in ((.03, .92), (.14, .9))], keys(t, (0, 0), (.62, 0), (.8, 24), (.88, 24), (1, 0)), keys(t, (0, 0), (.09, 1), (.93, 1), (1, 0)))

    def rise_hide(t, p): low(p, keys(t, (0, 1), (.45, 0), (1, 0)), [keys(t, (0, 1), (a, 1), (a + .5, 0), (1, 0)) for a in (.3, .45)], 24 * keys(t, (0, 1), (.4, 0), (1, 0)), keys(t, (0, 1), (.6, 1), (1, 0)))

    for side, s in SIDES:
        for kind, out, away in (("hang", hanging, hang_hide), ("wave", wave, wave_hide)): clip(m, f"{name}{kind}_{side}", 6.0, out(s), 20); clip(m, f"{name}{kind}_hide_{side}", .5, away(s), 40, loop=False)
    clip(m, name + "rise", 6.0, rise, 20); clip(m, name + "rise_hide", .5, rise_hide, 40, loop=False)
    for side, s in SIDES: clip(m, f"{name}peek_{side}", 6.0, peek(s), 20); clip(m, f"{name}hide_{side}", .5, hide(s), 40, loop=False)
    clip(m, name + "idle", 4.0, idle, 20); clip(m, name + "walk", 1.6, walk, 20); clip(m, name + "attack", 1.0, attack, 40, loop=False); clip(m, name + "telegraph", 2.0, telegraph, 40, loop=False)


def blackout_moves(m):
    name = "animation.blackout."
    body = Limbs(m, {"upper": (-.06, -.9, -.44), "lower": (0, -.96, -.28), "fifth": (0, -1, .06)})
    wrist = body.rest["fifth_hand"]

    def cover(p, up=0.0, out=0.0):
        """Keep the fifth hand over the face, wherever the head goes. up and out lift it away."""
        p.plant("fifth_forearm", wrist, p.where("head", wrist + (0, up, -out)), [("fifth_arm", "rot", 0, 0), ("fifth_arm", "rot", 2, 0), ("fifth_forearm", "rot", 0, 0)])
        p.face("fifth_hand", p.facing("head") @ turn(6 + 2.2 * up, 0, 0))                                  # the head rests tipped down by 6

    def idle(t, p):
        """Slow and enormous. Once in a while the hand slides up, and it looks at you."""
        breath = sin(t)
        peek = keys(t, (0, 0), (.42, 0), (.52, 1), (.74, 1), (.79, 0), (1, 0))
        p.set("hips", (0, 0, .6 * sin(t)), (.6 * sin(t), -1.4 + .9 * breath, 0)); p.set("torso", (-1.6 * breath, 0, -.6 * sin(t))); body.stand(p)
        p.set("neck", (-6 * peek, 0, 0)); p.set("head", (1.4 * breath + 2 * peek, 0, 13 * peek)); cover(p, 9 * peek, 3 * peek)
        for side, s in SIDES:
            p.set(f"{side}_upper_arm", (2 * s * sin(t), 0, 2.5 * s * breath)); p.set(f"{side}_upper_forearm", (3 * (sin(t - .15) + sin(.15)), 0, 2 * s * (sin(t - .2) + sin(.2)))); p.set(f"{side}_upper_hand", (6 * (sin(2 * t - .1 * s) + s * sin(.1)), 0, 0))
            p.set(f"{side}_lower_arm", (0, 0, 3 * s * (sin(t - .1) + sin(.1)))); p.set(f"{side}_lower_forearm", (5 * (sin(t - .3) + sin(.3)), 0, 0)); p.set(f"{side}_lower_hand", (7 * (sin(2 * t - .3) + sin(.3)), 0, 0))

    def walk(t, p):
        """Heavy steps. Everything drops when a foot lands. It never takes the hand off its face."""
        thud = lambda d: keys((t + d) % 1, (0, 1), (.16, 0), (.9, 0), (1, 1))
        land = thud(0) + thud(.5)
        p.set("hips", (-5, 6 * sin(t + .25), 3 * sin(t)), (2 * sin(t), -3.6 + 1.6 * sin(2 * t + .05) - 1.4 * land, 0)); p.set("torso", (-7 - 2.5 * land, -10 * sin(t + .25), -4 * sin(t)))
        body.stand(p, {"left": step(t, 22, 8, .62), "right": step(t + .5, 22, 8, .62)})
        p.set("neck", (3, 0, 0)); p.set("head", (4 - 2 * land, 4 * sin(t + .25), 2 * sin(t))); cover(p)
        for side, s in SIDES:
            p.set(f"{side}_upper_arm", (17 * -s * sin(t + .25), 0, -3 * s * land)); p.set(f"{side}_upper_forearm", (7 - 10 * s * sin(t + .15), 0, 0)); p.set(f"{side}_upper_hand", (-9 * s * sin(t + .05), 0, 0))
            p.set(f"{side}_lower_arm", (11 * s * sin(t + .2), 0, 2 * s * land)); p.set(f"{side}_lower_forearm", (11 + 9 * s * sin(t + .08), 0, 0)); p.set(f"{side}_lower_hand", (9 * s * sin(t), 0, 0))

    def attack(t, p):
        """Two fists come down on the ground from over its head, and the fifth arm strikes over the top like a scorpion's tail."""
        rear = keys(t, (0, 0), (.36, 1), (.46, 1), (.55, 0), (1, 0)); hit = keys(t, (0, 0), (.46, 0), (.55, 1), (.74, 1), (1, 0))
        jolt = keys(t, (0, 0), (.54, 0), (.56, 1), (.7, 0), (1, 0)) * shake(3 * t)
        p.set("hips", (4 * rear - 10 * hit, 0, 0), (.6 * jolt, 1 * rear - 11 * hit + .8 * jolt, 4 * rear - 7 * hit)); p.set("torso", (12 * rear - 36 * hit, 0, 0)); body.stand(p)
        p.set("neck", (4 * rear + 14 * hit, 0, 0)); p.set("head", (6 * rear + 22 * hit, 0, 4 * jolt))
        for side, s in SIDES:
            body.arm(p, f"{side}_upper", s, t, (0, None, None, None), (.36, (.7, .75, .2), (.1, 1, .1), (-.1, .8, -.6)), (.46, (.65, .8, .3), (.05, 1, .25), (-.1, .9, -.4)),
                     (.55, (.4, .1, -.9), (-.14, -.06, -1), (-.05, .16, -.98)), (.74, (.4, .1, -.9), (-.14, -.06, -1), (-.05, .16, -.98)), (1, None, None, None))
            body.arm(p, f"{side}_lower", s, t, (0, None, None, None), (.4, (.9, -.1, .5), (.8, -.4, -.4), (.5, -.6, -.6)), (.56, (.9, -.2, .4), (.8, -.55, .1), (.5, -.8, -.2)), (.74, (.9, -.2, .4), (.8, -.55, .1), (.5, -.8, -.2)), (1, None, None, None))
        body.arm(p, "fifth", 1, t, (0, None, None, None), (.36, (0, .9, .45), (0, .9, -.35), (0, .3, -1)), (.5, (0, .9, .5), (0, .95, -.2), (0, .5, -.9)), (.62, (0, .85, -.5), (0, .1, -1), (0, -.3, -1)), (.78, (0, .85, -.5), (0, 0, -1), (0, -.4, -.9)), (1, None, None, None))

    def telegraph(t, p):
        """The hand peels off its face. Then all five arms go up, and it shakes with the storm inside it."""
        off = keys(t, (0, 0), (.06, 0), (.3, 1), (.9, 1), (1, 0)); rage = keys(t, (0, 0), (.36, 0), (.56, 1), (.88, 1), (1, 0))
        near = off * (1 - rage)
        p.set("hips", (-3 * near + 4 * rage, 0, 0), (.5 * rage * shake(3 * t), -2.4 * near + 1 * rage, -2 * near + 2 * rage)); p.set("torso", (-13 * near + 11 * rage + 1 * rage * shake(3 * t, 1), 0, 0)); body.stand(p)
        p.set("neck", (4 * near + 4 * rage, 0, 0)); p.set("head", (6 * near + 12 * rage + 2 * rage * shake(3 * t, 2), 0, 17 * near + 5 * rage * shake(2 * t, 3)))
        for side, s in SIDES:
            j = .04 * rage * shake(3 * t, s)
            body.arm(p, f"{side}_upper", s, t, (0, None, None, None), (.34, (.95, -.1, -.1), None, None), (.56, (.8, .65, .2), (.45, .9 + j, -.2), (.1, .6, -.8)), (.88, (.8, .7, .25), (.5, .9 - j, -.1), (.1, .65, -.75)), (1, None, None, None))
            body.arm(p, f"{side}_lower", s, t, (0, None, None, None), (.34, (.85, -.6, -.1), None, None), (.56, (.95, -.05, .1), (.75, .6 - j, -.4), (.3, .6, -.75)), (.88, (.95, 0, .15), (.8, .6 + j, -.35), (.35, .65, -.7)), (1, None, None, None))
        body.arm(p, "fifth", 1, t, (0, None, None, None), (.06, None, None, None), (.3, (0, .97, .25), (0, .55, -.85), (0, -.55, -.85)), (.56, (0, .95, .3), (0, .97, -.25), (0, .3, -.95)), (.88, (0, .95, .3), (0, .97, -.25), (0, .3, -.95)), (1, None, None, None))

    clip(m, name + "idle", 5.0, idle, 20); clip(m, name + "walk", 2.0, walk, 20); clip(m, name + "attack", 1.2, attack, 40, loop=False); clip(m, name + "telegraph", 2.0, telegraph, 40, loop=False)
