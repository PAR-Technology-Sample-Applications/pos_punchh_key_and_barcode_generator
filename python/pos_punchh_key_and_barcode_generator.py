# pos_punchh_key_and_barcode_generator.py
# Copyright © 2026, PAR Technology Incorporated
# This application is distributable under the terms of O'Saasy License.
# See LICENSE.txt at the top of the repository or the license template at
# http://www.osaasy.dev

from datetime import datetime
import random
import logging

class POSPunchhKeyAndBarcodeGenerator:
    VERSION = "v2024.06.30"
    PUNCHH_KEY_LENGTH = "PUNCHH_KEY_LENGTH"
    LOCATION_LAYOUT = "LOCATION_LAYOUT"
    CHECKSUM_LAYOUT = "CHECKSUM_LAYOUT"
    FULL_R_LAYOUT = "FULL_R_LAYOUT"
    RANDOM_LAYOUT = "RANDOM_LAYOUT"
    CHECK_NUMBER_LAYOUT = "CHECK_NUMBER_LAYOUT"
    PUNCHH_KEY_LENGTH_11 = [11]
    PUNCHH_KEY_LENGTH_12 = [12]

    POS_MAP_TYPE_1 = {
        CHECK_NUMBER_LAYOUT: [0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28],
        RANDOM_LAYOUT: [30, 32, 34, 35, 36, 37, 38],
        FULL_R_LAYOUT: [0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 35, 36, 37, 38],
        CHECKSUM_LAYOUT: [1, 11, 17, 25],
        LOCATION_LAYOUT: [3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33],
        PUNCHH_KEY_LENGTH: PUNCHH_KEY_LENGTH_12
    }

    POS_MAP_TYPE_1_SHORT = {
        CHECK_NUMBER_LAYOUT: [0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22],
        RANDOM_LAYOUT: [24, 26, 28, 30, 32, 34, 35],
        FULL_R_LAYOUT: [0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 35],
        CHECKSUM_LAYOUT: [1, 11, 17, 25],
        LOCATION_LAYOUT: [3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33],
        PUNCHH_KEY_LENGTH: PUNCHH_KEY_LENGTH_11
    }

    POS_MAP_TYPE_2 = {
        CHECK_NUMBER_LAYOUT: [0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24, 26],
        RANDOM_LAYOUT: [30, 32, 34, 35, 36, 37, 38],
        FULL_R_LAYOUT: [0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24, 26, 30, 32, 34, 35, 36, 37, 38],
        CHECKSUM_LAYOUT: [1, 12, 18, 27],
        LOCATION_LAYOUT: [3, 5, 7, 9, 11, 14, 17, 21, 25, 28, 29, 31, 33],
        PUNCHH_KEY_LENGTH: PUNCHH_KEY_LENGTH_12
    }

    POS_MAP_TYPE_3 = {
        CHECK_NUMBER_LAYOUT: [0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24, 26],
        RANDOM_LAYOUT: [30, 32, 34, 35, 36, 37, 38],
        FULL_R_LAYOUT: [0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24, 26, 30, 32, 34, 35, 36, 37, 38],
        CHECKSUM_LAYOUT: [1, 2, 8, 27],
        LOCATION_LAYOUT: [3, 5, 7, 9, 11, 4, 17, 21, 15, 28, 20, 31, 33],
        PUNCHH_KEY_LENGTH: PUNCHH_KEY_LENGTH_12
    }

    ADD_TO_UPDATE_BIT_39 = 549755813888

    debug = False

    def __init__(self, location_short_key, check_number, salt, pos_map):
        self.location_short_key = location_short_key
        self.check_number = check_number
        self.salt = salt
        self.pos_map = pos_map



    def generate_punchh_key(self):

        POSPunchhKeyAndBarcodeGenerator.debug_log("RBITS CALCULATION")
        days_from_epoch_binary_string = POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(bin(POSPunchhKeyAndBarcodeGenerator.get_salt(self))[2:], len(POSPunchhKeyAndBarcodeGenerator.get_random_layout(self)))
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"daysFromEpoch is {POSPunchhKeyAndBarcodeGenerator.get_salt(self)}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"daysFromEpochBinaryString is {days_from_epoch_binary_string}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"daysFromEpochBinaryString length is {len(days_from_epoch_binary_string)}")

        days_from_epoch_binary_string_trimmed = days_from_epoch_binary_string[-len(POSPunchhKeyAndBarcodeGenerator.get_random_layout(self)):]
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"daysFromEpochBinaryStringTrimmed is {days_from_epoch_binary_string_trimmed}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"daysFromEpochBinaryStringTrimmed length is {len(days_from_epoch_binary_string_trimmed)}")
        random_layout_date_decimal = int(days_from_epoch_binary_string_trimmed, 2)
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Decimal value of epoch is {random_layout_date_decimal}\n")

        check_id_binary_string = POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(bin(POSPunchhKeyAndBarcodeGenerator.get_check_number(self))[2:], len(POSPunchhKeyAndBarcodeGenerator.get_check_number_layout(self)))
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Original checkId string is {check_id_binary_string}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Original checkId string length is {len(check_id_binary_string)}")

        check_id_binary_string_trimmed = check_id_binary_string[-len(POSPunchhKeyAndBarcodeGenerator.get_check_number_layout(self)):]
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"checkIdBinaryStringTrimmed is {check_id_binary_string_trimmed}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"checkIdBinaryStringTrimmed length is {len(check_id_binary_string_trimmed)}")
        random_check_id_decimal = int(check_id_binary_string_trimmed, 2)
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Decimal value of check is {random_check_id_decimal}")

        POSPunchhKeyAndBarcodeGenerator.debug_log("\nRBITS CALCULATION")
        r_bits = days_from_epoch_binary_string_trimmed + POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(check_id_binary_string_trimmed, len(POSPunchhKeyAndBarcodeGenerator.get_check_number_layout(self)))
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"rBits Binary string is {r_bits}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"rBits length is {len(r_bits)}\n")

        POSPunchhKeyAndBarcodeGenerator.debug_log("IBITS CALCULATION")
        short_key = bin(POSPunchhKeyAndBarcodeGenerator.get_location_short_key(self))[2:]
        i_bits_string = POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(short_key, len(POSPunchhKeyAndBarcodeGenerator.get_location_layout(self)))
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"ibitsString Binary string is {i_bits_string}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"ibitsString length is {len(i_bits_string)}\n")

        POSPunchhKeyAndBarcodeGenerator.debug_log("CBITS CALCULATION")
        c_bits = POSPunchhKeyAndBarcodeGenerator.checksum4(self, int(i_bits_string, 2), int(r_bits, 2))
        c_bits_binary_string = POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(bin(c_bits)[2:], len(POSPunchhKeyAndBarcodeGenerator.get_checksum_layout(self)))
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"cBits (Checksum) is {c_bits}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"cBits Binary string is {c_bits_binary_string}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"cBits length is {len(c_bits_binary_string)}\n")

        punchh_key = 0
        punchh_key = POSPunchhKeyAndBarcodeGenerator.set_bits(self, POSPunchhKeyAndBarcodeGenerator.get_full_r_layout(self), int(r_bits, 2), punchh_key)
        punchh_key = POSPunchhKeyAndBarcodeGenerator.set_bits(self, POSPunchhKeyAndBarcodeGenerator.get_location_layout(self), int(i_bits_string, 2), punchh_key)
        punchh_key = POSPunchhKeyAndBarcodeGenerator.set_bits(self, POSPunchhKeyAndBarcodeGenerator.get_checksum_layout(self), int(c_bits_binary_string, 2), punchh_key)

        final_punchh_key = str(punchh_key)
        if punchh_key < 100000000000:
            if POSPunchhKeyAndBarcodeGenerator.get_punchh_key_length(self)[0] == 12:
                POSPunchhKeyAndBarcodeGenerator.debug_log("Punchh Key is less than 100^9")
                POSPunchhKeyAndBarcodeGenerator.debug_log(f"Updating 39th bit. Old Punchh Key before adding constant is {punchh_key}")
                punchh_key += POSPunchhKeyAndBarcodeGenerator.ADD_TO_UPDATE_BIT_39
                final_punchh_key = str(punchh_key)

            if POSPunchhKeyAndBarcodeGenerator.get_pos_map(self) == POSPunchhKeyAndBarcodeGenerator.get_pos_map_type1_short() and len(final_punchh_key) < POSPunchhKeyAndBarcodeGenerator.get_punchh_key_length(self)[0]:
                POSPunchhKeyAndBarcodeGenerator.debug_log(f"Final Punchh Key length ({len(final_punchh_key)}) is less than {POSPunchhKeyAndBarcodeGenerator.get_punchh_key_length()[0]}. Padding leading zeroes.")
                final_punchh_key = POSPunchhKeyAndBarcodeGenerator.pad_leading_zeros(final_punchh_key, POSPunchhKeyAndBarcodeGenerator.get_punchh_key_length()[0])

        POSPunchhKeyAndBarcodeGenerator.debug_log(f"For shortkey: {POSPunchhKeyAndBarcodeGenerator.get_location_short_key(self)}, check: {POSPunchhKeyAndBarcodeGenerator.get_check_number(self)}, map: {POSPunchhKeyAndBarcodeGenerator.get_pos_map(self)}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"FINAL PUNCHH KEY (in decimal) without parity bit: {final_punchh_key}\n")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Final Punchh Key in binary: {final_punchh_key}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Final Punchh Key length is: {len(final_punchh_key)}")
        POSPunchhKeyAndBarcodeGenerator.debug_log(f"Final Punchh Key binary length is: {len(final_punchh_key)}")

        return final_punchh_key






    def generate_ean13_barcode(self, punchh_key):
        while len(punchh_key) < 12:
            punchh_key = '0' + punchh_key
        parity_digit = 0
        for i, char in enumerate(punchh_key):
            parity_digit += int(char) * (1 if i % 2 == 0 else 3)
        parity_digit = (10 - parity_digit % 10) % 10
        return punchh_key + str(parity_digit)

    ############################   BOTTOM ####################

    @staticmethod
    def debug_log(log):
        if POSPunchhKeyAndBarcodeGenerator.debug:
            logging.debug(log)

    @staticmethod
    def debug_log_line_segment(log):
        if POSPunchhKeyAndBarcodeGenerator.debug:
            logging.debug(log, end='')

    def debug_on(self):
        POSPunchhKeyAndBarcodeGenerator.debug = True

    def debug_off(self):
        POSPunchhKeyAndBarcodeGenerator.debug = False

    @staticmethod
    def get_default_salt():
        epoch = datetime(1970, 1, 1)
        current_date = datetime.today()
        return (current_date - epoch).days

    def set_bits(self, map, src, punchh_key):
        self.print_map(map)
        src_binary = bin(src)[2:]
        self.debug_log(f"Source binary string is {src_binary}")
        self.debug_log(f"Source binary string length is {len(src_binary)}")

        for i in range(len(map)):
            bit = self.get_bit(src, i)
            self.debug_log(f"Setting {map[i]}th bit in Punchh Key to {bit}")
            punchh_key = self.set_bit(punchh_key, map[i], bit)
            self.debug_log(f"Current Punchh Key value is {self.pad_leading_zeros(bin(punchh_key)[2:], 40)}")

        punchh_key_binary_string = bin(punchh_key)[2:]
        punchh_key_binary_length_40 = self.pad_leading_zeros(punchh_key_binary_string, 40)
        self.debug_log(f"Punchh Key binary string is {punchh_key_binary_length_40}")
        self.debug_log(f"Punchh Key binary string length is {len(punchh_key_binary_length_40)}\n")

        return punchh_key

    @staticmethod
    def set_bit(dest, bit, value):
        value &= 1
        if value == 1:
            return dest | (1 << bit)
        else:
            return dest & ~(1 << bit)

    @staticmethod
    def get_bit(number, bit):
        return (number & (1 << bit)) >> bit

    @staticmethod
    def pad_leading_zeros(string_to_pad, target_length):
        length = len(string_to_pad)
        if length < target_length:
            zeros_to_add = target_length - length
            return '0' * zeros_to_add + string_to_pad
        return string_to_pad

    def checksum4(self, short_code, r):
        c = 0

        for i in range(4):
            c += (short_code >> (i * 4)) & 0xF

        for i in range(6):
            c += (r >> (i * 4)) & 0xF

        return c & 0xF

    def print_map(self, array):
        self.debug_log("\nGiven map is: ")
        for i in range(len(array)):
            self.debug_log_line_segment(str(array[i]))
            if i < len(array) - 1:
                self.debug_log_line_segment(", ")
        self.debug_log("")

    def get_location_short_key(self):
        return self.location_short_key

    def set_location_short_key(self, location_short_key):
        self.location_short_key = location_short_key

    def get_check_number(self):
        return self.check_number

    def set_check_number(self, check_number):
        self.check_number = check_number

    def get_salt(self):
        return self.salt

    def set_salt(self, salt):
        self.salt = salt

    def get_pos_map(self):
        return self.pos_map

    def get_pos_map_string(self):
        if self.pos_map == self.POS_MAP_TYPE_2:
            return "map2"
        elif self.pos_map == self.POS_MAP_TYPE_1:
            return "map1"
        elif self.pos_map == self.POS_MAP_TYPE_1_SHORT:
            return "map1short"
        elif self.pos_map == self.POS_MAP_TYPE_3:
            return "map3"
        else:
            return "no such map"

    def set_pos_map(self, map):
        self.pos_map = map

    def get_punchh_key_length(self):
        return self.get_pos_map().get(self.PUNCHH_KEY_LENGTH)

    def get_random_layout(self):
        return self.get_pos_map().get(self.RANDOM_LAYOUT)

    def get_check_number_layout(self):
        return self.get_pos_map().get(self.CHECK_NUMBER_LAYOUT)

    def get_checksum_layout(self):
        return self.get_pos_map().get(self.CHECKSUM_LAYOUT)

    def get_location_layout(self):
        return self.get_pos_map().get(self.LOCATION_LAYOUT)

    def get_full_r_layout(self):
        return self.get_pos_map().get(self.FULL_R_LAYOUT)

    @staticmethod
    def get_pos_map_type1():
        return POSPunchhKeyAndBarcodeGenerator.POS_MAP_TYPE_1

    @staticmethod
    def get_pos_map_type1_short():
        return POSPunchhKeyAndBarcodeGenerator.POS_MAP_TYPE_1_SHORT

    @staticmethod
    def get_pos_map_type2():
        return POSPunchhKeyAndBarcodeGenerator.POS_MAP_TYPE_2

    @staticmethod
    def get_pos_map_type3():
        return POSPunchhKeyAndBarcodeGenerator.POS_MAP_TYPE_3

    @staticmethod
    def get_version():
        return POSPunchhKeyAndBarcodeGenerator.VERSION

    def validate_punchh_key(self, punchh_key):
        pass

    def decode(self, map, punchh_key):
        return self.decode_bits_with(map, punchh_key)

    def decode_bits_with(self, map, punchh_key):
        punchh_key_binary_string = bin(punchh_key)[2:]
        punchh_key_binary_length_40 = self.pad_leading_zeros(punchh_key_binary_string, 40)
        self.debug_log(f"Punchh Key binary string is {punchh_key_binary_length_40}")
        index = 0
        tail = len(punchh_key_binary_string)
        self.debug_log("\n")
        while index < len(punchh_key_binary_string):
            self.debug_log(f"Bit {index} is set to {punchh_key_binary_string[tail - 1]}")
            index += 1
            tail -= 1
        self.print_map(map)

        decoded_value = 0
        for i in range(len(map)):
            bit = self.get_bit(punchh_key, map[i])
            self.debug_log(f"Bit for map[i] {map[i]} is {bit}")
            decoded_value = self.set_bit(decoded_value, i, bit)
            self.debug_log(f"Decoded value in binary is {bin(decoded_value)[2:]}")

        self.debug_log(f"Decoded value for given map is {decoded_value}")
        return decoded_value

    @staticmethod
    def assert_function(condition, message):
        if not condition:
            raise AssertionError(message)




def main():
    print("\n--------------------***************---------------------------")
    print("\nWelcome to the PAR Punchh POS Punchh Key & Barcode Generator Tool             \n\n ")
    print("Typical Usage: \n---------------------------------------------------------")
    print("  > set map map1")
    print("  > set salt  ")
    print("  > set shortkey 6979")
    print("  > set check 22785  ")
    print("  > generate 2 ")
    print("\nThis is the output with the default salt...\n")
    print("For check: 22785")
    print(" Config:")
    print("    shortkey: 6979")
    print("    map: map1")
    print("    salt: 19846")
    print("  Punchh Key (without parity digit) is:        582400802859")
    print("  EAN-13 Barcode (for printing as QR Code) is: 5824008028591\n")

    print("For check: 22786")
    print("  Config:")
    print("    shortkey: 6979")
    print("    map: map1")
    print("    salt: 19846")
    print("  Punchh Key (without parity digit) is:        582400804908")
    print("  EAN-13 Barcode (for printing as QR Code) is: 5824008049084")

    print("\nThese are the commands which can be used:")
    print("   set check <check number> - Set the check number. e.g. set check 55678 ")
    print("   set shortkey <short key> - Set the location short key. e.g. set shortkey 3179 ")
    print("   set map <punchh key map> - Set the Punchh Key map to one of map1, map1short, map2, or map3")
    print("   set salt <number> - Set the salt to a number. e.g. set salt 12345. If number is blank, then the default salt is used ")
    print("   generate <number> - Generate set Punchh Key(s) with the current configuration, and increasing check numbers ")
    print("   get config  - Get the current Punchh Key generator configuration parameters set")
    print("   get version - Get the current version of the application")
    print("   help        - Get a list of possible commands")
    print("   debug on    - Enable debug logs when running the code")
    print("   debug off   - Disable debug logs when running the code")
    print("   exit ")
    print("\n--------------------***************---------------------\n")
    
    punchh_key_and_barcode_generator = POSPunchhKeyAndBarcodeGenerator(6979, 22779, 
                                                                       POSPunchhKeyAndBarcodeGenerator.get_default_salt(), 
                                                                       POSPunchhKeyAndBarcodeGenerator.get_pos_map_type1())


    while True:
        command = input("> ").split()
        if ((len(command) > 0) and (command[0] == "set")):
            if command[1] == "check" and len(command) > 2:
                punchh_key_and_barcode_generator.set_check_number(int(command[2]))
            elif command[1] == "shortkey" and len(command) > 2:
                punchh_key_and_barcode_generator.set_location_short_key(int(command[2]))
            elif command[1] == "map" and len(command) > 2:
                if command[2] == "map1":
                    punchh_key_and_barcode_generator.set_pos_map(POSPunchhKeyAndBarcodeGenerator.get_pos_map_type1())
                elif command[2] == "map1short":
                    punchh_key_and_barcode_generator.set_pos_map(POSPunchhKeyAndBarcodeGenerator.get_pos_map_type1_short())
                elif command[2] == "map2":
                    punchh_key_and_barcode_generator.set_pos_map(POSPunchhKeyAndBarcodeGenerator.get_pos_map_type2())
                elif command[2] == "map3":
                    punchh_key_and_barcode_generator.set_pos_map(POSPunchhKeyAndBarcodeGenerator.get_pos_map_type3())
            elif command[1] == "salt":
                if len(command) == 2:
                    punchh_key_and_barcode_generator.set_salt(POSPunchhKeyAndBarcodeGenerator.get_default_salt())
                else:
                    punchh_key_and_barcode_generator.set_salt(int(command[2]))
        elif ((len(command) > 0) and (command[0] == "get") and (len(command) == 2)):
            if command[1] == "config":
                print(f"Current configuration is set to: shortkey: {punchh_key_and_barcode_generator.get_location_short_key()}, check: {punchh_key_and_barcode_generator.get_check_number()}, map: {punchh_key_and_barcode_generator.get_pos_map_string()}, salt: {punchh_key_and_barcode_generator.get_salt()}")
            elif command[1] == "version":
                print(f"Current version is {POSPunchhKeyAndBarcodeGenerator.get_version()}")
        elif ((len(command) > 0) and (command[0] == "generate")):
            number_to_generate = int(command[1]) if len(command) == 2 else 1
            initial_check_number = punchh_key_and_barcode_generator.get_check_number()
            for i in range(number_to_generate):
                punchh_key_and_barcode_generator.set_check_number(initial_check_number + i)
                punchh_key = punchh_key_and_barcode_generator.generate_punchh_key()
                printable_punchh_key = punchh_key
                while len(printable_punchh_key) < 12:
                    printable_punchh_key = " " + printable_punchh_key
                print(f"For check: {punchh_key_and_barcode_generator.get_check_number()}\n Config: \n   shortkey: {punchh_key_and_barcode_generator.get_location_short_key()}\n   map: {punchh_key_and_barcode_generator.get_pos_map_string()}\n   salt: {punchh_key_and_barcode_generator.get_salt()}\n Punchh Key (without parity digit) is:        {printable_punchh_key}")
                print(f" EAN-13 Barcode (for printing as QR Code) is: {punchh_key_and_barcode_generator.generate_ean13_barcode(punchh_key)}\n")
        elif ((len(command) > 0) and (command[0] == "debug") and (len(command) > 1)):
            if command[1] == "on":
                punchh_key_and_barcode_generator.debug_on()
            elif command[1] == "off":
                punchh_key_and_barcode_generator.debug_off()
        elif ((len(command) > 0) and (command[0] == "help")):
            print("These are the commands which can be used:")
            print(" set check <check number> - Set the check number. e.g. set check 55678 ")
            print(" set shortkey <short key> - Set the location short key. e.g. set shortkey 3179 ")
            print(" set map <Punchh Key map> - Set the Punchh Key map to one of map1, map1short, map2, or map3")
            print(" set salt <number> - Set the salt to a number. e.g. set salt 12345. If number is blank, then the default salt is used ")
            print(" generate <number> - Generate set Punchh Key(s) with the current configuration, and increasing check numbers ")
            print(" get config - Get the current Punchh Key generator configuration parameters set")
            print(" get version - Get the current version of the application")
            print(" help - Get a list of possible commands")
            print(" debug on - Enable debug logs when running the code")
            print(" debug off - Disable debug logs when running the code")
            print(" exit ")
        elif ((len(command) > 0) and (command[0] == "exit")):
            break


########## Main-ish ################
# Example usage


if __name__ == "__main__":
    main()
    #pos_map = POSPunchhKeyAndBarcodeGenerator.POS_MAP_TYPE_1
    #generator = POSPunchhKeyAndBarcodeGenerator(1234, 567890, 123, pos_map)
    #print(pos_map)
    #print(generator)
