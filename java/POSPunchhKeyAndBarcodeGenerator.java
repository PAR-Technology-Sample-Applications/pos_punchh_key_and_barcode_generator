import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * 
 * @author Rahul Aurora (PAR Punchh)
 * @author Jay Godse (PAR Punchh)
 * @author Sonali Banerjee (PAR Punchh)
 * 
 * This application generates POS 'Punchh Key' without a parity digit. 
 * Currently, EAN-13 barcode generation is not supported.
 * 
 * It supports all POS Map types - Map 1, Map 2, Map 3 and Map 1 Short (Aloha Secure)
 *
 * For permissions or other questions, please contact: 
 * PAR Technology Corporation
 * 8383 Seneca Turnpike, Suite 3 New Hartford, New York 13413
 * (315) 738-0600 legal@partech.com
 * Copyright © 2024 PAR Technology Corporation. All rights reserved.
 */
public class POSPunchhKeyAndBarcodeGenerator {
	private final static String VERSION = "v2024.06.26";
	private int locationShortKey;
	private long checkNumber;
	private long salt;
	private HashMap<String, int[]> posMap;
	private static boolean debug;

	public POSPunchhKeyAndBarcodeGenerator(int locationShortKey, long checkNumber, int salt, Map<String, int[]> posMap) {
		// Substitute with location identifier configured in the Punchh Dashboard.
		// LOCATION SHORT KEY MUST BE BETWEEN 0 and 8191 (maximum 13 bits)
		this.locationShortKey = locationShortKey;

		// Substitute with merchant specific unique check/transaction identifier
		// No limit on size as such (will be truncated to 15 bits if it exceeds it)
		this.checkNumber = checkNumber;

		// To avoid Punchh Key collision, we recommend using a salt that increases
		// monotonically once every day
		// By default, epoch since 1970-01-01 is used. You may choose a different time
		// frame e.g. 2024-01-01
		// The salt should recycle once every 128 days for all map types
		this.salt = salt;

		// A combination of the check number and salt is used to avoid Punchh Key number collision
		// If check numbering is reset daily, then the salt should also be incremented
		// 	exactly once a day to eliminate collision for 128 days
		// If check numbering is not reset daily (and uses the full 15 bits of the check
		// 	number), then increasing the salt monotonically once day will likely
		// 	eliminate Punchh Key collisions entirely

		// Initialize Punchh POS Type - Must be one of MAP Type 1, 2 or 3 or Type 1 Short
		this.posMap = (HashMap<String, int[]>) posMap;
	}

	/***** This method shows how to use the PunchhPOSBarcodeGenerator class *****/
	/***** If you wish to use this class in your program, remove this method ****/
	public static void main(String[] args) {
		/******	For PARTNER DEVELOPERS - START *****/

		// Initiate the Punchh Key generator
		// For illustration purposes, the following sets arbitrary shortkey, check number & default salt values and POS Map map1
		POSPunchhKeyAndBarcodeGenerator punchhKeyAndBarcodeGenerator = new POSPunchhKeyAndBarcodeGenerator(6979, 22779L, getDefaultSalt(), getPosMapType1());
		
		/******	For PARTNER DEVELOPERS - END *****/
		
		
		/********************** FOR TESTING THE TOOL *************************************************************/
		// Initialize a scanner for standard input of commands with parameters
		Scanner stdin = new Scanner(System.in);
		String command;
		String[] splitCommand;

		System.out.println("\n--------------------***************---------------------------");
		System.out.println("\nWelcome to the PAR Punchh POS Punchh Key & Barcode Generator Tool             \n\n ");
		System.out.println("Typical Usage: \n---------------------------------------------------------");
		System.out.println("  > set map map1");
		System.out.println("  > set salt  ");
		System.out.println("  > set shortkey 6979");
		System.out.println("  > set check 22785  ");
		System.out.println("  > generate 2 ");
		System.out.println("\nThis is the output with the default salt...\n");
		System.out.println("For check: 22785");
		System.out.println(" Config:");
		System.out.println("    shortkey: 6979");
		System.out.println("    map: map1");
		System.out.println("    salt: 19846");
		System.out.println("  Punchh Key (without parity digit) is:        582400802859");
		System.out.println("  EAN-13 Barcode (for printing as QR Code) is: 5824008028591\n");

		System.out.println("For check: 22786");
		System.out.println("  Config:");
		System.out.println("    shortkey: 6979");
		System.out.println("    map: map1");
		System.out.println("    salt: 19846");
		System.out.println("  Punchh Key (without parity digit) is:        582400804908");
		System.out.println("  EAN-13 Barcode (for printing as QR Code) is: 5824008049084");

		System.out.println("\nThese are the commands which can be used:");
		System.out.println("   set check <check number> - Set the check number. e.g. set check 55678 ");
		System.out.println("   set shortkey <short key> - Set the location short key. e.g. set shortkey 3179 ");
		System.out.println(
				"   set map <punchh key map> - Set the Punchh Key map to one of map1, map1short, map2, or map3");
		System.out.println("   set salt <number> - Set the salt to a number. e.g. set salt 12345. If number is blank, then the default salt is used ");
		System.out.println(
				"   generate <number> - Generate set Punchh Key(s) with the current configuration, and increasing check numbers ");
		System.out.println("   get config  - Get the current Punchh Key generator configuration parameters set");
		System.out.println("   get version - Get the current version of the application");
		System.out.println("   help        - Get a list of possible commands");
		System.out.println("   debug on    - Enable debug logs when running the code");
		System.out.println("   debug off   - Disable debug logs when running the code");
		System.out.println("   exit ");
		System.out.println("\n--------------------***************---------------------\n");

		System.out.print("> ");
		while (true) {
			command = stdin.nextLine(); // Read user input
			splitCommand = command.split(" ");

			if ((splitCommand[0].equals("set")) && (splitCommand.length > 1)) {
				if ((splitCommand[1].equals("check")) && (splitCommand.length > 2)) {
					punchhKeyAndBarcodeGenerator.setCheckNumber(Long.parseLong(splitCommand[2]));
				} else if ((splitCommand[1].equals("shortkey")) && (splitCommand.length > 2)) {
					punchhKeyAndBarcodeGenerator.setLocationShortKey(Integer.parseInt(splitCommand[2]));
				} else if ((splitCommand[1].equals("map")) && (splitCommand.length > 2)) {
					if (splitCommand[2].equals("map1")) {
						punchhKeyAndBarcodeGenerator.setPosMap(getPosMapType1());
					} else if (splitCommand[2].equals("map1short")) {
						punchhKeyAndBarcodeGenerator.setPosMap(getPosMapType1Short());
					} else if (splitCommand[2].equals("map2")) {
						punchhKeyAndBarcodeGenerator.setPosMap(getPosMapType2());
					} else if (splitCommand[2].equals("map3")) {
						punchhKeyAndBarcodeGenerator.setPosMap(getPosMapType3());
					}
				} else if ((splitCommand[1].equals("salt"))) {
					if(splitCommand.length == 2) {
						punchhKeyAndBarcodeGenerator.setSalt(getDefaultSalt());
					} else {
						punchhKeyAndBarcodeGenerator.setSalt(Integer.parseInt(splitCommand[2]));
					}
				}
			} else if (splitCommand[0].equals("get") && (splitCommand.length == 2)) {
				if ((splitCommand[1].equals("config"))) {
					System.out.println("Current configuration is set to: shortkey:" + String.valueOf(punchhKeyAndBarcodeGenerator.getLocationShortKey())
					+ ", check:" + Long.toString(punchhKeyAndBarcodeGenerator.getCheckNumber()) + ", map:"
					+ punchhKeyAndBarcodeGenerator.getPosMapString() + ", salt:" + punchhKeyAndBarcodeGenerator.getSalt());
				}
				if ((splitCommand[1].equals("version"))) {
					System.out.println("Current version is " + getVersion());
				}
			} else if (splitCommand[0].equals("generate")) {
				int numberToGenerate;
				if (splitCommand.length == 2) {
					try {
						numberToGenerate = Integer.parseInt(splitCommand[1]);
					} catch (NumberFormatException e) {
						numberToGenerate = 1;
					}
				} else {
					numberToGenerate = 1;
				}
				long initialCheckNumber = punchhKeyAndBarcodeGenerator.getCheckNumber();
				for (int i = 0; i < numberToGenerate; i++) {
					punchhKeyAndBarcodeGenerator.setCheckNumber(initialCheckNumber + i);
					System.out.println("For check: "+ punchhKeyAndBarcodeGenerator.getCheckNumber()+ "\n Config: \n   shortkey: " + String.valueOf(punchhKeyAndBarcodeGenerator.getLocationShortKey())
							+ "\n   map:"
							+ punchhKeyAndBarcodeGenerator.getPosMapString() + "\n   salt: " + punchhKeyAndBarcodeGenerator.getSalt() + "\n Punchh Key (without parity digit) is:        "
							+ punchhKeyAndBarcodeGenerator.generatePunchhKey());
					String punchhKey=punchhKeyAndBarcodeGenerator.generatePunchhKey();
					System.out.println(" EAN-13 Barcode (for printing as QR Code) is: " +punchhKeyAndBarcodeGenerator.generateEAN13Barcode(punchhKey)+"\n ");
				}

			} else if ((splitCommand[0].equals("debug")) && (splitCommand.length > 1)) {
				if (splitCommand[1].equals("on")) {
					punchhKeyAndBarcodeGenerator.debugOn();
				} else if (splitCommand[1].equals("off")) {
					punchhKeyAndBarcodeGenerator.debugOff();
				}
			} else if (splitCommand[0].equals("help")) {
				System.out.println("These are the commands which can be used:");
				System.out.println("   set check <check number> - Set the check number. e.g. set check 55678 ");
				System.out.println("   set shortkey <short key> - Set the location short key. e.g. set shortkey 3179 ");
				System.out.println(
						"   set map <Punchh Key map>    - Set the Punchh Key map to one of map1, map1short, map2, or map3");
				System.out.println("   set salt <number> - Set the salt to a number. e.g. set salt 12345. If number is blank, then the default salt is used ");
				System.out.println(
						"   generate <number> - Generate set Punchh Key(s) with the current configuration, and increasing check numbers ");
				System.out.println("   get config  - Get the current Punchh Key generator configuration parameters set");
				System.out.println("   get version - Get the current version of the application");
				System.out.println("   help        - Get a list of possible commands");
				System.out.println("   debug on    - Enable debug logs when running the code");
				System.out.println("   debug off   - Disable debug logs when running the code");
				System.out.println("   exit ");

			} else if (splitCommand[0].equals("exit")) {
				stdin.close();
				System.exit(0);
			}
			System.out.print("> ");
		}
		/***********************************************************************************************************/
	}

	/**
	 * Method to generate the Punchh Key
	 * @return
	 */
	public String generatePunchhKey() {
		/** STEP 1: RBITS CALCULATION **/
		// Get salt (by default number of days since epoch 1970)
		debugLog("RBITS CALCULATION");
		String daysFromEpochBinaryString = padLeadingZeros(Long.toBinaryString(getSalt()), getRandomLayout().length);
		debugLog("daysFromEpoch is " + getSalt());
		debugLog("daysFromEpochBinaryString is " + daysFromEpochBinaryString);
		debugLog("daysFromEpochBinaryString length is " + daysFromEpochBinaryString.length());

		// Reduce bit size to RANDOM_LAYOUT length
		String daysFromEpochBinaryStringTrimmed = daysFromEpochBinaryString.substring(
				daysFromEpochBinaryString.length() - getRandomLayout().length, daysFromEpochBinaryString.length());
		debugLog("daysFromEpochBinaryStringTrimmed is " + daysFromEpochBinaryStringTrimmed);
		debugLog("daysFromEpochBinaryStringTrimmed length is " + daysFromEpochBinaryStringTrimmed.length());
		long randomLayoutDateDecimal = Long.parseLong(daysFromEpochBinaryStringTrimmed, 2);
		debugLog("Decimal value of epoch is " + randomLayoutDateDecimal + "\n");

		// Reduce bit size to CHECK_NUMBER_LAYOUT length
		String checkIdBinaryString = padLeadingZeros(Long.toBinaryString(getCheckNumber()),
				getCheckNumberLayout().length);
		debugLog("Original checkId string is " + checkIdBinaryString);
		debugLog("Original checkId string length is " + checkIdBinaryString.length());

		String checkIdBinaryStringTrimmed = checkIdBinaryString
				.substring(checkIdBinaryString.length() - getCheckNumberLayout().length, checkIdBinaryString.length());
		debugLog("checkIdBinaryStringTrimmed is " + checkIdBinaryStringTrimmed);
		debugLog("checkIdBinaryStringTrimmed length is " + checkIdBinaryStringTrimmed.length());
		int randomCheckIdDecimal = Integer.parseInt(checkIdBinaryStringTrimmed, 2);
		debugLog("Decimal value of check is " + randomCheckIdDecimal);

		// Combine date and check id to create rBits
		debugLog("\nRBITS CALCULATION");
		StringBuffer rBits = new StringBuffer();

		rBits.append(daysFromEpochBinaryStringTrimmed);
		rBits.append(padLeadingZeros(checkIdBinaryStringTrimmed, getCheckNumberLayout().length));

		debugLog("rBits Binary string is " + rBits);
		debugLog("rBits length is " + rBits.length() + "\n");

		/** STEP 2: IBITS CALCULATION **/
		debugLog("IBITS CALCULATION");
		String shortKey = Integer.toBinaryString(locationShortKey);
		String iBitsString = padLeadingZeros(shortKey, getLocationLayout().length);
		debugLog("ibitsString Binary string is " + iBitsString);
		debugLog("ibitsString length is " + iBitsString.length() + "\n");

		/** STEP 3: CBITS CALCULATION **/
		debugLog("CBITS CALCULATION");
		long cBits = checksum4(Long.parseLong(iBitsString, 2), Long.parseLong(rBits.toString(), 2));
		String cBitsBinaryString = padLeadingZeros(Long.toBinaryString(cBits), getChecksumLayout().length);
		debugLog("cBits (Checksum) is " + cBits);
		debugLog("cBits Binary string is " + cBitsBinaryString);
		debugLog("cBits length is " + cBitsBinaryString.length() + "\n");

		/**
		 * STEP 4: Place cBit, iBit and rBit values into the correct positions based on
		 * the POS mapping
		 **/
		long punchhKey = 0L;

		// Set rBit Values
		punchhKey = setBits(getFullRLayout(), Integer.parseInt(rBits.toString(), 2), punchhKey);

		// Set iBit Values
		punchhKey = setBits(getLocationLayout(), Integer.parseInt(iBitsString, 2), punchhKey);

		// Set cBit (checkSum)
		punchhKey = setBits(getChecksumLayout(), Integer.parseInt(cBitsBinaryString, 2), punchhKey);

		String finalPunchhKey = String.valueOf(punchhKey);
		if (punchhKey < 100000000000L) {
			if (getPunchhKeyLength()[0] == PUNCHH_KEY_LENGTH_12[0]) {
				debugLog("Punchh Key is less than 100^9");
				debugLog("Updating 39th bit. Old Punchh Key before adding constant is " + punchhKey);
				punchhKey += ADD_TO_UPDATE_BIT_39;

				finalPunchhKey = String.valueOf(punchhKey);
			}

			// If POS Type is Map 1 Short and resulting Punchh Key length is less than 11 digits,
			// 	then we must pad it with leading zeroes until the final Punchh Key length is 11
			if (getPosMap().equals(getPosMapType1Short()) && finalPunchhKey.length() < getPunchhKeyLength()[0]) {
				debugLog("Final Punchh Key length (" + finalPunchhKey.length() + ") is less than " + getPunchhKeyLength()[0]
						+ ". Padding leading zeroes.");
				finalPunchhKey = padLeadingZeros(String.valueOf(punchhKey), getPunchhKeyLength()[0]);
			}
		}

		debugLog("For shortkey: " + String.valueOf(getLocationShortKey()) + ", check: " + Long.toString(getCheckNumber())
				+ ", map: " + getPosMapString());
		debugLog("FINAL PUNCHH KEY (in decimal) without parity bit:" + finalPunchhKey + "\n");
		debugLog("Final Punchh Key in binary:" + finalPunchhKey);
		debugLog("Final Punchh Key length is:" + String.valueOf(finalPunchhKey).length());
		debugLog("Final Punchh Key binary length is:" + finalPunchhKey.length());

		return finalPunchhKey;
	}
	
	/**
	 * Currently not supported
	 * @return
	 */
	String generateEAN13Barcode(String barcode) {
		while (barcode.length()<12){
			barcode="0"+barcode;
		}
		int s = 0;
		for (int i = 0; i < 12; i++) {
			int c = Character.getNumericValue(barcode.charAt(i));
			s += c * ( i%2 == 0? 1: 3);
		}
		s = (10 - s % 10) % 10;
		barcode += s;
		return barcode;

	}

	public static void debugLog(String log) {
		if (debug == true) {
			System.out.println(log);
		}
	}

	public static void debugLogLineSegment(String log) {
		if (debug == true) {
			System.out.print(log);
		}
	}

	public void debugOn() {
		debug = true;
	}

	public void debugOff() {
		debug = false;
	}

	/**
	 * 
	 * @return
	 */
	private static int getDefaultSalt() {
		LocalDate epoch = LocalDate.of(1970, 01, 01);
		LocalDate currentDate = LocalDate.now();
		return (int) java.time.temporal.ChronoUnit.DAYS.between(epoch, currentDate);
	}

	private long setBits(int[] map, int src, long punchhKey) {
		printMap(map);
		StringBuffer srcBinary = new StringBuffer(Integer.toBinaryString(src));
		debugLog("Source binary string is " + srcBinary);
		debugLog("Source binary string length is " + srcBinary.length());

		for (int i = 0; i < map.length; i++) {
			int bit = (int) getBit(src, (long) i);
			debugLog("Setting " + map[i] + "th bit in Punchh Key to " + bit);
			punchhKey = setBit(punchhKey, map[i], bit);
			debugLog("Current Punchh Key value is " + padLeadingZeros(Long.toBinaryString(punchhKey), 40));
		}

		String punchhKeyBinaryString = Long.toBinaryString(punchhKey);

		String punchhKeyBinaryLength40 = padLeadingZeros(punchhKeyBinaryString, 40);
		debugLog("Punchh Key binary string is " + punchhKeyBinaryLength40);
		debugLog("Punchh Key binary string length is " + punchhKeyBinaryLength40.length() + "\n");

		return punchhKey;
	}

	private long setBit(long dest, int bit, long value) {
		value &= 1L;
		if (value == 1L) {
			return dest | (1L << bit);
		} else {
			return dest & ~(1L << bit);
		}
	}

	/**
	 * Extracts the value of a specific bit at position bit from the long variable
	 * number
	 * 
	 * @param number
	 * @param bit
	 * @return
	 */
	private long getBit(long number, long bit) {
		long l = (number & (1L << bit)) >> bit;
		return l;
	}

	/**
	 * 
	 * @param stringToPad
	 * @param targetLength
	 * @return
	 */
	private String padLeadingZeros(String stringToPad, int targetLength) {
		int length = stringToPad.length();
		if (length < targetLength) {
			int zerosToAdd = targetLength - length;
			StringBuilder paddedBinary = new StringBuilder();
			for (int i = 0; i < zerosToAdd; i++) {
				paddedBinary.append('0');
			}
			paddedBinary.append(stringToPad);
			return paddedBinary.toString();
		}
		return stringToPad;
	}

	/**
	 * 
	 * @param shortCode
	 * @param r
	 * @return
	 */
	private long checksum4(long shortCode, long r) {
		long c = 0;

		// short_code
		// loop through 4 4-bit pairs (16 bits, although we have 13)
		for (int i = 0; i < 4; i++) {
			// Shift to the right by i * 4 bits, then reduce it to a 4 bit number
			// and add it to the checksum
			c += shortCode >> (i * 4) & 0xF;
		}

		// r
		// loop through 6 4-bit pairs (24 bits, although we have 22)
		for (int i = 0; i < 6; i++) {
			// Shift to the right by i * 4 bits, then reduce it to a 4 bit number
			// and add it to the checksum
			c += r >> (i * 4) & 0xF;
		}

		// reduce the final checksum to a 4-bit number
		return c & 0xF;
	}

	/**
	 * 
	 * @param array
	 */
	public void printMap(int[] array) {
		debugLog("\nGiven map is: ");
		for (int i = 0; i < array.length; i++) {
			debugLogLineSegment(String.valueOf(array[i]));
			if (i < array.length - 1) {
				debugLogLineSegment(", ");
			}
		}
		debugLog("");
	}

//	private int[] concatArrays(int[] arr1, int[] arr2) {
//		int[] result = new int[arr1.length + arr2.length];
//		System.arraycopy(arr1, 0, result, 0, arr1.length);
//		System.arraycopy(arr2, 0, result, arr1.length, arr2.length);
//		return result;
//	}

	public int getLocationShortKey() {
		return locationShortKey;
	}

	public void setLocationShortKey(int locationShortKey) {
		this.locationShortKey = locationShortKey;
	}

	public long getCheckNumber() {
		return checkNumber;
	}

	public void setCheckNumber(long checkNumber) {
		this.checkNumber = checkNumber;
	}

	public long getSalt() {
		return salt;
	}

	public void setSalt(long salt) {
		this.salt = salt;
	}

	public HashMap<String, int[]> getPosMap() {
		return posMap;
	}

	public String getPosMapString() {
		if (this.posMap == POS_MAP_TYPE_2) {
			return new String("map2");
		} else if (this.posMap == POS_MAP_TYPE_1) {
			return new String("map1");
		} else if (this.posMap == POS_MAP_TYPE_1_SHORT) {
			return new String("map1short");
		} else if (this.posMap == POS_MAP_TYPE_3) {
			return new String("map3");
		} else {
			return new String("no such map");
		}
	}

	public void setPosMap(Map<String, int[]> map) {
		this.posMap = (HashMap<String, int[]>) map;
	}

	public int[] getPunchhKeyLength() {
		return getPosMap().get(PUNCHH_KEY_LENGTH);
	}

	private int[] getRandomLayout() {
		return this.getPosMap().get(RANDOM_LAYOUT);
	}

	private int[] getCheckNumberLayout() {
		return this.getPosMap().get(CHECK_NUMBER_LAYOUT);
	}

	private int[] getChecksumLayout() {
		return this.getPosMap().get(CHECKSUM_LAYOUT);
	}

	private int[] getLocationLayout() {
		return this.getPosMap().get(LOCATION_LAYOUT);
	}

	private int[] getFullRLayout() {
		// return concatArrays(getCheckNumberLayout(), getRandomLayout());
		return this.getPosMap().get(FULL_R_LAYOUT);
	}

	public static Map<String, int[]> getPosMapType1() {
		return POS_MAP_TYPE_1;
	}

	public static Map<String, int[]> getPosMapType1Short() {
		return POS_MAP_TYPE_1_SHORT;
	}

	public static Map<String, int[]> getPosMapType2() {
		return POS_MAP_TYPE_2;
	}

	public static Map<String, int[]> getPosMapType3() {
		return POS_MAP_TYPE_3;

	}

	public static String getVersion() {
		return VERSION;
	}

	private static final String PUNCHH_KEY_LENGTH = "PUNCHH_KEY_LENGTH";
	private static final String LOCATION_LAYOUT = "LOCATION_LAYOUT";
	private static final String CHECKSUM_LAYOUT = "CHECKSUM_LAYOUT";
	private static final String FULL_R_LAYOUT = "FULL_R_LAYOUT";
	private static final String RANDOM_LAYOUT = "RANDOM_LAYOUT";
	private static final String CHECK_NUMBER_LAYOUT = "CHECK_NUMBER_LAYOUT";
	private static final int[] PUNCHH_KEY_LENGTH_11 = { 11 };
	private static final int[] PUNCHH_KEY_LENGTH_12 = { 12 };

	/**
	 * Map 1
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_1 = new HashMap<>();

	private static final int[] MAP_TYPE_1_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26,
			28 };
	private static final int[] MAP_TYPE_1_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_1_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30,
			32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_1_CHECKSUM_LAYOUT = { 1, 11, 17, 25 };
	private static final int[] MAP_TYPE_1_LOCATION_LAYOUT = { 3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33 }; // Short
																												// Key

	static {
		POS_MAP_TYPE_1.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_1_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_1.put(RANDOM_LAYOUT, MAP_TYPE_1_RANDOM_LAYOUT);
		POS_MAP_TYPE_1.put(FULL_R_LAYOUT, MAP_TYPE_1_FULL_R_LAYOUT);
		POS_MAP_TYPE_1.put(CHECKSUM_LAYOUT, MAP_TYPE_1_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_1.put(LOCATION_LAYOUT, MAP_TYPE_1_LOCATION_LAYOUT);
		POS_MAP_TYPE_1.put(PUNCHH_KEY_LENGTH, PUNCHH_KEY_LENGTH_12);
	}
	/** END **/

	/**
	 * Short Map 1 (Aloha Secure)
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_1_SHORT = new HashMap<>();

	private static final int[] MAP_TYPE_1_SHORT_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22 };
	private static final int[] MAP_TYPE_1_SHORT_RANDOM_LAYOUT = { 24, 26, 28, 30, 32, 34, 35 };
	private static final int[] MAP_TYPE_1_SHORT_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28,
			30, 32, 34, 35 };
	private static final int[] MAP_TYPE_1_SHORT_CHECKSUM_LAYOUT = { 1, 11, 17, 25 };
	private static final int[] MAP_TYPE_1_SHORT_LOCATION_LAYOUT = { 3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33 }; // Short
																														// Key

	static {
		POS_MAP_TYPE_1_SHORT.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_1_SHORT_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(RANDOM_LAYOUT, MAP_TYPE_1_SHORT_RANDOM_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(FULL_R_LAYOUT, MAP_TYPE_1_SHORT_FULL_R_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(CHECKSUM_LAYOUT, MAP_TYPE_1_SHORT_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(LOCATION_LAYOUT, MAP_TYPE_1_SHORT_LOCATION_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(PUNCHH_KEY_LENGTH, PUNCHH_KEY_LENGTH_11);
	}
	/** END **/

	/**
	 * Map 2
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_2 = new HashMap<>();

	private static final int[] MAP_TYPE_2_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24,
			26 };
	private static final int[] MAP_TYPE_2_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_2_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24, 26, 30,
			32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_2_CHECKSUM_LAYOUT = { 1, 12, 18, 27 };
	private static final int[] MAP_TYPE_2_LOCATION_LAYOUT = { 3, 5, 7, 9, 11, 14, 17, 21, 25, 28, 29, 31, 33 }; // Short
																												// Key

	static {
		POS_MAP_TYPE_2.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_2_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_2.put(RANDOM_LAYOUT, MAP_TYPE_2_RANDOM_LAYOUT);
		POS_MAP_TYPE_2.put(FULL_R_LAYOUT, MAP_TYPE_2_FULL_R_LAYOUT);
		POS_MAP_TYPE_2.put(CHECKSUM_LAYOUT, MAP_TYPE_2_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_2.put(LOCATION_LAYOUT, MAP_TYPE_2_LOCATION_LAYOUT);
		POS_MAP_TYPE_2.put(PUNCHH_KEY_LENGTH, PUNCHH_KEY_LENGTH_12);
	}
	/** END **/

	/**
	 * Map 3
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_3 = new HashMap<>();

	private static final int[] MAP_TYPE_3_CHECK_NUMBER_LAYOUT = { 0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24,
			26 };
	private static final int[] MAP_TYPE_3_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_3_FULL_R_LAYOUT = { 0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24, 26,
			30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_3_CHECKSUM_LAYOUT = { 1, 2, 8, 27 };
	private static final int[] MAP_TYPE_3_LOCATION_LAYOUT = { 3, 5, 7, 9, 11, 4, 17, 21, 15, 28, 20, 31, 33 }; // Short
																												// Key

	static {
		POS_MAP_TYPE_3.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_3_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_3.put(RANDOM_LAYOUT, MAP_TYPE_3_RANDOM_LAYOUT);
		POS_MAP_TYPE_3.put(FULL_R_LAYOUT, MAP_TYPE_3_FULL_R_LAYOUT);
		POS_MAP_TYPE_3.put(CHECKSUM_LAYOUT, MAP_TYPE_3_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_3.put(LOCATION_LAYOUT, MAP_TYPE_3_LOCATION_LAYOUT);
		POS_MAP_TYPE_3.put(PUNCHH_KEY_LENGTH, PUNCHH_KEY_LENGTH_12);
	}
	/** END **/

	private static final long ADD_TO_UPDATE_BIT_39 = 549755813888L;

	/**
	 * DO NOT USE
	 * 
	 * @deprecated
	 * @param punchhKey
	 */
	private void validatePunchhKey(long punchhKey) {
//		int r_prime = output.get("random");
//		int c_prime = output.get("checksum");
//
//		PunchhPOSBarcodeGenerator barcodeGenerator = new PunchhPOSBarcodeGenerator();
//		int location_short_key = barcodeGenerator.getLocationShortKey();
//
//		// WORKS
//		int decodedLocation = decode(getLocationLayout(), barcode);
//		assertFunction(location_short_key == decodedLocation,
//				String.format("%d must equal %d", decodedLocation, location_short_key));
//		debugLog("Encoded location value is " + location_short_key);
//
//		// BROKEN
//		int decodedCheckNumber = decode(getCheckNumberLayout(), barcode);
//		debugLog("Encoded check number value is " + getCheckNumber());
//		assertFunction(decodedCheckNumber == getCheckNumber(),
//				String.format("%d must equal %d", getCheckNumber(), decodedCheckNumber));
//
//		int decodedRandomNumber = decode(RANDOM_LAYOUT, barcode);
	}

	/**
	 * DO NOT USE
	 * 
	 * @param map
	 * @param punchhKey
	 * @return
	 * 
	 * @deprecated
	 */
	private int decode(int[] map, long punchhKey) {
		// Converting Punchh Key to integer
		return decodeBitsWith(map, punchhKey);
	}

	/**
	 * DO NOT USE
	 * 
	 * @param map
	 * @param punchhKey
	 * @return
	 * 
	 * @deprecated
	 */
	private int decodeBitsWith(int[] map, long punchhKey) {
		String punchhKeyBinaryString = Long.toBinaryString(punchhKey);
		String punchhKeyBinaryLength40 = padLeadingZeros(punchhKeyBinaryString, 40);
		debugLog("Punchh Key binary string is " + punchhKeyBinaryLength40);
		int index = 0;
		int tail = punchhKeyBinaryString.length();
		debugLog("\n");
		while (index < punchhKeyBinaryString.length()) {
			debugLog("Bit " + index + " is set to " + punchhKeyBinaryString.charAt(tail - 1));
			index++;
			tail--;
		}
		printMap(map);

		long decodedValue = 0;
		for (int i = 0; i < map.length; i++) {
			int bit = (int) getBit(punchhKey, (long) map[i]);
			debugLog("Bit for map[i] " + map[i] + " is " + bit);
			decodedValue = setBit(decodedValue, i, bit);
			debugLog("Decoded value in binary is " + Long.toBinaryString(decodedValue));
		}

//		for (int i = 0; i < map.length; i++) {
//			long j = (1L << map[i]);
//			debugLog("Processing map index "+i+" with bit value "+map[i]);
//			if ((barcode & j) != 0) {
//				debugLog("AND'ing barcode with bit " + map[i] + " where j is " + j);
//				//decodedValue |= (1L << i);
//				decodedValue = setBit(decodedValue,map[i],1);
//			}
//		}

		debugLog("Decoded value for given map is " + decodedValue);
		return (int) decodedValue;
	}

	/**
	 * 
	 * @param condition
	 * @param message
	 */
	private void assertFunction(boolean condition, String message) {
		if (!condition) {
			throw new AssertionError(message);
		}
	}
}
