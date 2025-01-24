import numpy as np
# mopper microdirection switch statements:
move_dxs = [0, 1, 1, 1, 0, -1, -1, -1, 0]
move_dys = [1, 1, 0, -1, -1, -1, 0, 1, 0]

swing_area = np.array([[0, 0, -1, -1, 1, 1], [1, 2,  1,  2, 1, 2]])
rotation_matrix = np.array([[0, 1], [-1,  0]])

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
#