# Modified from https://github.com/maxwelljones14/BattleCode2023/blob/main/gen_comms.py
# Modified from smite's Battlecode2022 bot located here
# https://github.com/mvpatel2000/Battlecode2022/blob/main/scripts/generate_comms_handler.py

#! /usr/bin/env python3

from pathlib import Path
import sys

SCHEMA = {
    'message_type': {
        'slots': 1,
        'bits': {
            'id': 4,
        }
    },
    'sym': {
        'slots': 1,
        'bits': {
            'sym': 3,
        }
    },
    "tower_built": {
        "slots": 1,
        "bits": {
            'loc': 12,
            'type': 3, # 3 types of towers, could be 2 bits but 3 is simpler
        }
    },
    "tower_stats": {
        "slots": 1,
        "bits": {
            'health': 13, # max 3000 health for defense tower Lvl. 3
            'action_cooldown': 5, # could be more than 32, but running out of bits
            'paint': 10, # max 1000 paint per tower
        }
    },
    "enemy_spotted": {
        "slots": 1,
        "bits": {
            'loc': 12,
        }
    },

    # Mainly robot <-> tower message types
    "location_update": {
        "slots": 1,
        "bits": {
            'loc': 12,
        }
    },
    "robot_stats": {
        "bits": {
            "health": 8,
            "paint": 9,
            "action_cooldown": 6,
        }
    },
    "enemy_tower_spotted": {
        "bits": {
            "loc": 12,
            "type": 3,
        }
    },
    "enemy_types_spotted": {
        "bits": {
            "soldier": 4,
            "splasher": 4,
            "mopper": 4,
        }
    },
    "enemy_paint_spotted": {
        "bits": {
            "loc": 12, # location of any tile right now
            "num_tiles": 5,
        }
    },
    "wall_spotted": {
        "bits": {
            "loc": 12, # location of any tile right now
            "num_tiles": 5,
        }
    }


}

def gen_constants():
    out = """"""
    for datatype in SCHEMA:
        out += f"""
    public final static int {datatype.upper()}_SLOTS = {SCHEMA[datatype]['slots']};"""
    return out+"\n"

def gen():
    out = """"""""
    # parse_message function
    out += f"""
    public static void parse_messages(Message[] messages) {{
        for (Message message : messages) {{
            int message_bytes = message.getBytes();
    """
    bits_so_far = 0

    # TODO: for each datatype, parse the message and call the responding function
    index = 0
    for datatype in SCHEMA:
        if datatype == 'message_type':
            continue


        if index == 0:
            out += f"""
            if (((message_bytes >>> 28) & 0xF) == 0) {{
"""
        else:
            out += f"""
            else if (((message_bytes >>> 28) & 0xF) == {index}) {{
"""

        # parse fields as int variables
        bits_so_far = 4 # message_type size
        for var_name, size in SCHEMA[datatype]['bits'].items():
            bits_so_far += size
            out += f"""
                int {var_name} = (message_bytes >>> {32 - bits_so_far}) & {2**size - 1};"""

        # Call the action function
        out += f"""
                on_{datatype}(message.getSenderID(), {', '.join(f'{var_name}' for var_name in SCHEMA[datatype]['bits'].keys())});
        """

        # Add closing parentheses
        out += f"""    }}"""
        index += 1


    # Add back closing parentheses
    out += f"""
        }}
    }}
"""

    index = 0
    for datatype in SCHEMA:
        if datatype == 'message_type':
            continue
        # datatype_bits = sum(SCHEMA[datatype]['bits'].values())
        # prefix_bits = 0

        parameters = ", ".join(f"int {key}" for key in SCHEMA[datatype]['bits'].keys())
        out += f"""
    public static void on_{datatype}(int sender_id, {parameters}) {{

    }}
"""
        # Add send function
        out += f"""
    public static void send_{datatype}(MapLocation send_loc, int sender_id, {parameters}) throws GameActionException {{"""
        # Make parameters into one integer and broadcast
        message_bytes = f"""
        int encoded = ({index} << 28)"""

        current_bit_pos = 28
        for var_name, size in SCHEMA[datatype]['bits'].items():
            current_bit_pos -= size
            message_bytes += f""" | ({var_name} << {current_bit_pos})"""

        out += message_bytes
        out += ";"

        out += f"""
        if (send_loc == null) {{
            if (rc.canBroadcastMessage()) {{
                rc.broadcastMessage(encoded);
            }}
        }} else {{
            if (rc.canSendMessage(send_loc)) {{
                rc.sendMessage(send_loc, encoded);
            }}
        }}
"""

        # Add closing parentheses
        out += f"""
    }}
"""
        index += 1

#         for attribute in SCHEMA[datatype]['bits']:
#             if attribute == 'all': # unused since it may be too big
#                 attribute_bits = datatype_bits
#                 prefix_bits = 0
#             else:
#                 attribute_bits = SCHEMA[datatype]['bits'][attribute]
#
#             # read function
#             rets = []
#             for idx in range(SCHEMA[datatype]['slots']):
#                 start_bit = bits_so_far + datatype_bits*idx + prefix_bits
#                 # we want to read attribute_bits starting from start_bit
#                 start_int = start_bit // 16
#                 rem = start_bit % 16
#                 end_int = (start_bit + attribute_bits - 1) // 16
#                 ret = ""
#                 if start_int == end_int:
#                     bitstring = '1' * attribute_bits + '0' * (16 - attribute_bits - rem)
#                     ret = f"(buf{start_int} & {int(bitstring, 2)}) >>> {(16 - attribute_bits - rem)}"
#                 else:
#                     part1_bitstring = '1' * (16 - rem)
#                     part2_bitstring = '1' * (attribute_bits + rem - 16) + '0' * (32 - attribute_bits - rem)
#                     ret = f"((buf{start_int} & {int(part1_bitstring, 2)}) << {(attribute_bits + rem - 16)}) + ((buf{end_int} & {int(part2_bitstring, 2)}) >>> {(32 - attribute_bits - rem)})"
#                 rets.append(ret)
#
#             if SCHEMA[datatype]['slots'] == 1:
#                 out += f"""
#     public static int read{capitalize(datatype)}{capitalize(attribute)}() throws GameActionException {{
#         return {rets[0]};
#     }}
# """
#             else:
#                 out += f"""
#     public static int read{capitalize(datatype)}{capitalize(attribute)}(int idx) throws GameActionException {{
#         switch (idx) {{"""
#                 for idx, ret in enumerate(rets):
#                     out += f"""
#             case {idx}: return {ret};"""
#                 out += f"""
#             default:
#                 Debug.failFast("Comm read param not in range"); return -1;
#         }}
#     }}
# """

#             # write function
#             writes = []
#             for idx in range(SCHEMA[datatype]['slots']):
#                 start_bit = bits_so_far + datatype_bits*idx + prefix_bits
#                 # we want to write attribute_bits starting from start_bit
#                 start_int = start_bit // 16
#                 rem = start_bit % 16
#                 end_int = (start_bit + attribute_bits - 1) // 16
#                 write = []
#                 if start_int == end_int:
#                     bitstring = '1' * rem + '0' * attribute_bits + '1' * (16 - attribute_bits - rem)
#                     write.append(f"buf{start_int} = (buf{start_int} & {int(bitstring, 2)}) | (value << {(16 - attribute_bits - rem)})")
#                     write.append(f"dirty{start_int} = 1")
#                 else:
#                     part1_bitstring = '1' * rem + '0' * (16 - rem)
#                     part2_bitstring = '0' * (attribute_bits + rem - 16) + '1' * (32 - attribute_bits - rem)
#                     value1_bitstring = '1' * (16 - rem) + '0' * (attribute_bits + rem - 16)
#                     value2_bitstring = '1' * (attribute_bits + rem - 16)
#                     write.append(f"buf{start_int} = (buf{start_int} & {int(part1_bitstring, 2)}) | ((value & {int(value1_bitstring, 2)}) >>> {(attribute_bits + rem - 16)})")
#                     write.append(f"dirty{start_int} = 1")
#                     write.append(f"buf{end_int} = (buf{end_int} & {int(part2_bitstring, 2)}) | ((value & {int(value2_bitstring, 2)}) << {(32 - attribute_bits - rem)})")
#                     write.append(f"dirty{end_int} = 1")
#                 writes.append(write)
#
#             if SCHEMA[datatype]['slots'] == 1:
#                 out += f"""
#     public static void write{capitalize(datatype)}{capitalize(attribute)}(int value) throws GameActionException {{"""
#                 out += f"""Debug.betterAssert(value >= 0 && value < {1 << attribute_bits}, "write value out of range");"""
#                 for w in writes[0]:
#                     out += f"""
#         {w};"""
#                 out += f"""
#     }}
# """
#             else:
#                 out += f"""
#     public static void write{capitalize(datatype)}{capitalize(attribute)}(int idx, int value) throws GameActionException {{"""
#                 out += f"""Debug.betterAssert(value >= 0 && value < {1 << attribute_bits}, "write value out of range");"""
#                 out += """
#         switch (idx) {"""
#                 for idx, write in enumerate(writes):
#                     out += f"""
#             case {idx}:"""
#                     for w in write:
#                         out += f"""
#                 {w};"""
#                     out += f"""
#                 break;"""
#                 out += f"""
#             default:
#                 Debug.failFast("Comm write param not in range");
#         }}
#     }}
# """
#
#             prefix_bits += attribute_bits
#
#         bits_so_far += datatype_bits * SCHEMA[datatype]['slots']
#     # remove redundant shifts
#     out = out.replace(" >>> 0", "")
#     out = out.replace(" << 0", "")
#     print("Total bit usage: " + str(bits_so_far))
    return out

def capitalize(s):
    return ''.join(x.capitalize() for x in s.split('_'))


if __name__ == '__main__':
    # Check num bits
    total_bits = sum(sum(SCHEMA[datatype]['bits'].values()) for datatype in SCHEMA)
    if total_bits > 1024:
        raise Exception("Too many bits")

    # package_name = len(sys.argv) > 1 and sys.argv[1] or 'bot1'
    package_name = 'bot1'
    template_file = Path('./CommsTemplate.java')
    out_file = Path('./Comms.java')

    with open(template_file, 'r') as t:
        with open(out_file, 'w') as f:
            f.write("""/* Comms.java is generated by gen_comms.py from CommsTemplate.java. \nDO NOT MODIFY THIS FILE DIRECTLY */\n""")
            for line in t:
                if 'package bot1;' in line:
                    f.write(f"package {package_name};\n")
                elif 'CommsTemplate' in line:
                    f.write(line.replace('CommsTemplate', 'Comms'))
                elif '// MAIN READ AND WRITE METHODS' in line:
                    f.write(gen())
                elif '// CONSTS' in line:
                    f.write(gen_constants())
                else:
                    f.write(line)

