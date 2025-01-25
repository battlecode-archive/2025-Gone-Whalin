import numpy as np
# mopper microdirection switch statements:
# move_dxs = [0, 1, 1, 1, 0, -1, -1, -1, 0]
# move_dys = [1, 1, 0, -1, -1, -1, 0, 1, 0]
#
# swing_area = np.array([[0, 0, -1, -1, 1, 1], [1, 2,  1,  2, 1, 2]])
# rotation_matrix = np.array([[0, 1], [-1,  0]])

INDENT = "    "
def indent(cnt):
    return INDENT * cnt

# mopper micro
# print("switch (enemy_dx) {")
# for enemy_x in range(-3, 3):
#     print(f"case {enemy_x}:\n{indent(1)}switch (enemy_dy) {{")
#     for enemy_y in range(-3, 3):
#         if abs(enemy_x) == 3 and abs(enemy_y) == 3:
#             continue
#         print(f"{indent(1)}case {enemy_y}:")
#         output = ""
#         for micro_i in range(9):
#             micro_x = move_dxs[micro_i]
#             micro_y = move_dys[micro_i]
#             area = swing_area
#             for swing_dir in range(4):
#                 if any(enemy_x == micro_x + area[0, i] and enemy_y == micro_y + area[1, i] for i in range(6)):
#                     output += f"{indent(2)}micros[{micro_i}].swingScore[{swing_dir}] += enemyScore;\n"
#                 area = rotation_matrix @ area
#         output = output + f"{indent(2)}break;"
#         print(output)
#     print(f"{indent(1)}default: break;")
#     print(f"{indent(1)}}}")
#     print(f"{indent(1)}break;")
# print(f"default: break;")
# print("}")

# pattern filler
# MapLocation l1 = center.translate(-2, -2);
# if (rc.canPaint(l1)) {
#     MapInfo i1 = rc.senseMapInfo(l1);
#     switch (i1.getPaint()) {
#         case ALLY_PRIMARY:
#             if ((pattern & (1 << 24)) != 0) {
#                 return l1;
#             }
#             break;
#         case ALLY_SECONDARY:
#             if ((pattern & (1 << 24)) == 0) {
#                 return l1;
#             }
#             break;
#         case EMPTY:
#             return l1;
#         default:
#             Debug.failFast("paint type impossible");
#     }
# }

# for i in range(25):
#     shift_bit = 25 - i - 1
#     x = (i % 5) - 2
#     y = (i // 5) - 2
#     print(f"""
# MapLocation l{i:2d} = center.translate({x}, {y});
# if (rc.canPaint(l{i:2d})) {{
#     MapInfo i{i:2d} = rc.senseMapInfo(l{i:2d});
#     switch (i{i:2d}.getPaint()) {{
#         case ALLY_PRIMARY:
#             if ((pattern & (1 << 24)) != 0) {{
#                 return l{i:2d};
#             }}
#             break;
#         case ALLY_SECONDARY:
#             if ((pattern & (1 << 24)) == 0) {{
#                 return l{i:2d};
#             }}
#             break;
#         case EMPTY:
#             return l{i:2d};
#         default:
#             Debug.failFast("paint type impossible");
#     }}
# }}
#     """)
#
# splasher logic
def get_sq_distance(x1, y1, x2, y2):
    return (x1 - x2) ** 2 + (y1 - y2) ** 2
attack_xs = [2, 0, -2, 0, 1, 1, -1, -1]
attack_ys = [0, 2, 0, -2, 1, -1, 1, -1]
num_attack_locs = len(attack_xs)
print("""
final int MY_PAINT_SCORE = -5;
final int NEUTRAL_PAINT_SCORE = 5;
final int ENEMY_PAINT_SCORE = 12;
final int TOWER_DAMAGE_SCORE = 25;
final int SCORE_CUFOFF = 65;""")
print("MapLocation loc;")
print("PaintType paint;")

for i in range(num_attack_locs):
    print(f"int score_{i} = 0;")
    print(f"MapLocation loc_{i} = rc.getLocation().translate({attack_xs[i]}, {attack_ys[i]});")
for x in range(-4, 5):
    for y in range(-4, 5):
        neutral_statements = ""
        enemy_statements = ""
        my_statements = ""
        for i in range(num_attack_locs):
            attack_x = attack_xs[i]
            attack_y = attack_ys[i]
            dis = get_sq_distance(x, y, attack_x, attack_y)
            if 0 <= dis <= 2:
                my_statements += f"{indent(2)}score_{i} += MY_PAINT_SCORE;\n"
                neutral_statements += f"{indent(2)}score_{i} += NEUTRAL_PAINT_SCORE;\n"
                enemy_statements += f"{indent(2)}score_{i} += ENEMY_PAINT_SCORE;\n"
            elif dis == 4:
                my_statements += f"{indent(2)}score_{i} += MY_PAINT_SCORE;\n"
                neutral_statements += f"{indent(2)}score_{i} += NEUTRAL_PAINT_SCORE;\n"
        if len(neutral_statements) + len(enemy_statements) + len(my_statements) > 0:
            print(f"loc = rc.getLocation().translate({x}, {y});")
            print("if (rc.canSenseLocation(loc)) {")
            print(f"{indent(1)}paint = rc.senseMapInfo(loc).getPaint();")
            print(f"{indent(1)}switch (paint) {{")
            if enemy_statements:
                print(f"{indent(1)}case ENEMY_PRIMARY: case ENEMY_SECONDARY:")
                print(enemy_statements, end='')
                print(f"{indent(2)}break;")
            if neutral_statements:
                print(f"{indent(1)}case EMPTY:")
                print(neutral_statements, end='')
                print(f"{indent(2)}break;")
            if my_statements:
                print(f"{indent(1)}case ALLY_SECONDARY:")
                print(my_statements, end='')
                print(f"{indent(2)}break;")
            print(f"{indent(1)}}}")
            print("}")
print(f"int bestScore = SCORE_CUFOFF;")
print("MapLocation bestLoc = null;")
for i in range(num_attack_locs):
    print(f"if (score_{i} > bestScore) {{ bestScore = score_{i}; bestLoc = loc_{i}; }}")
print("""
for (MapLocation ruinLoc : Cache.nearbyRuins) {
    if (rc.canSenseRobotAtLocation(ruinLoc) && rc.senseRobotAtLocation(ruinLoc).team == oppTeam) {""")
for i in range(num_attack_locs):
    print(f"{indent(2)}if (ruinLoc.isWithinDistanceSquared(loc_{i}, 4)) score_{i} += TOWER_DAMAGE_SCORE;")
print("""
    }
}""")
for i in range(num_attack_locs):
    print(f'Debug.addIndicatorString("{i}:"+score_{i});')

print(f"if (bestScore > SCORE_CUFOFF && rc.canAttack(bestLoc)) rc.attack(bestLoc);")
