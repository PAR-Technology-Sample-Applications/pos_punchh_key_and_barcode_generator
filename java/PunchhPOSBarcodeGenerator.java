import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * 
 * @author Rahul Aurora (PAR Punchh)
 * 
 * This application generates PAR Punchh POS Barcodes without parity bits
 * It supports all POS Map types - Map 1, Map 2, Map 3 and Map 1 Short (Aloha Secure)
 *
 * @version v2024.04.26
 * 
 * For permissions or other questions, please contact:
 * PAR Technology Corporation
 * 8383 Seneca Turnpike, Suite 3
 * New Hartford, New York 13413
 * (315) 738-0600
 * legal@partech.com
 * Copyright © 2024 PAR Technology Corporation. All rights reserved.
 */
public class PunchhPOSBarcodeGenerator {
	private int locationShortKey;
	private long checkNumber;
	private long salt;
	private HashMap<String, int[]> posMap;

	public static void main(String[] args) {
		/*************** FOR PARTNER DEVELOPERS - START *****************/

		PunchhPOSBarcodeGenerator barcodeGenerator = new PunchhPOSBarcodeGenerator();

		// Substitute with location identifier configured in the Punchh Dashboard.
		// LOCATION SHORT KEY MUST BE BETWEEN 0 and 8191 (maximum 13 bits)
		barcodeGenerator.setLocationShortKey(6979);

		// Substitute with merchant specific unique check/transaction identifier
		// No limit on size as such (will be truncated to 15 bits if it exceeds it)
		barcodeGenerator.setCheckNumber(6502L);

		// To avoid barcode collision, we recommend using a salt that increases
		// 	monotonically once every day
		// By default, epoch since 1970-01-01 is used. You may choose a different time
		// 	frame e.g. 2024-01-01
		// The salt should recycle once every 128 days for all map types
		barcodeGenerator.setSalt(getDefaultSalt());

		// A combination of the check number and salt is used to avoid barcode number collision
		// If check numbering is reset daily, then the salt should also be incremented
		// 	exactly once a day to eliminate collision for 64 days
		// If check numbering is not reset daily (and uses the full 15 bits of the check
		// 	number), then increasing the salt monotonically once day will likely eliminate barcode collisions entirely

		// Initialize Punchh POS Type - Must be one of MAP Type 1, 2 or 3 or Type 1 Short
		barcodeGenerator.setPosMap(getPosMapType2());

		// Invoke barcode generation method
		long posBarcode = barcodeGenerator.generateBarcode();

		System.out.println("\n--------------------***************---------------------------");
		System.out.println("\nPAR Punchh POS Barcode (without parity bit) is " + posBarcode);
		System.out.println("\n--------------------***************---------------------------");

		/*************** FOR PARTNER DEVELOPERS - END *******************/


                Scanner stdin = new Scanner(System.in);  // Create a Scanner object
                String command;
                String[] splitCommand;

                System.out.print("> ");
                while (1==1) {
                   command = stdin.nextLine();  // Read user input
		   splitCommand = command.split(" ");

                   if ( (splitCommand[0].equals("set")) && (splitCommand[1].equals("check"))) {
                      if (splitCommand.length == 3) {
                         barcodeGenerator.setCheckNumber(Long.parseLong(splitCommand[2]));
                      }
                   } else if (splitCommand[0].equals("generate")) {
                         barcodeGenerator.generateBarcode();
                   } else if ((splitCommand[0].equals("set")) && (splitCommand[1].equals("store"))) {
                         barcodeGenerator.setLocationShortKey(Integer.parseInt(splitCommand[2]));
                   } else if ((splitCommand[0].equals("set")) && (splitCommand[1].equals("map"))) {
                      if (splitCommand.length == 3) {
                         if (splitCommand[2].equals("map1")) {
                            barcodeGenerator.setPosMap(getPosMapType1());
                         } else if (splitCommand[2].equals("map1short")) {
                            barcodeGenerator.setPosMap(getPosMapType1Short());
                         } else if (splitCommand[2].equals("map2")) {
                            barcodeGenerator.setPosMap(getPosMapType2());
                         } else if (splitCommand[2].equals("map3")) {
                            barcodeGenerator.setPosMap(getPosMapType3());
                         }
                      }


                   } else if (splitCommand[0].equals("help")) {
                      System.out.println("These are the commands ");
                      System.out.println("   help - Get a list of possible commands");
                      System.out.println("   set check <check number> - set the check number. e.g. set check 55678 ");
                      System.out.println("   generate - Generate a barcode with the current configuration ");
                      System.out.println("   set store <store number> - set the store number. e.g. set store 3179 ");
                      System.out.println("   set map <map>  - set the barcode map to one of map1, map1short, map2, or map3");
                      System.out.println("   exit ");


                   } else if (splitCommand[0].equals("exit")) {
                      System.exit(0);
                   }
                   System.out.print("> ");
                }

	}

	/**
	 * 
	 * @param locationShortKey
	 * @param checkNumber
	 * @param daysFromEpoch
	 * @param barcodeLength
	 * @param posMap
	 * @return
	 */
	public long generateBarcode() {
		/** STEP 1: RBITS CALCULATION **/
		// Get salt (by default number of days since epoch 1970)
		System.out.println("RBITS CALCULATION");
		String daysFromEpochBinaryString = padLeadingZeros(Long.toBinaryString(getSalt()),
				getRandomLayout().length);
		System.out.println("daysFromEpoch is " + getSalt());
		System.out.println("daysFromEpochBinaryString is " + daysFromEpochBinaryString);
		System.out.println("daysFromEpochBinaryString length is " + daysFromEpochBinaryString.length());

		// Reduce bit size to RANDOM_LAYOUT length
		String daysFromEpochBinaryStringTrimmed = daysFromEpochBinaryString.substring(
				daysFromEpochBinaryString.length() - getRandomLayout().length, daysFromEpochBinaryString.length());
		System.out.println("daysFromEpochBinaryStringTrimmed is " + daysFromEpochBinaryStringTrimmed);
		System.out.println("daysFromEpochBinaryStringTrimmed length is " + daysFromEpochBinaryStringTrimmed.length());
		long randomLayoutDateDecimal = Long.parseLong(daysFromEpochBinaryStringTrimmed, 2);
		System.out.println("Decimal value of epoch is " + randomLayoutDateDecimal + "\n");

		// Reduce bit size to CHECK_NUMBER_LAYOUT length
		String checkIdBinaryString = padLeadingZeros(Long.toBinaryString(getCheckNumber()), getCheckNumberLayout().length);
		System.out.println("Original checkId string is " + checkIdBinaryString);
		System.out.println("Original checkId string length is " + checkIdBinaryString.length());

		String checkIdBinaryStringTrimmed = checkIdBinaryString
				.substring(checkIdBinaryString.length() - getCheckNumberLayout().length, checkIdBinaryString.length());
		System.out.println("checkIdBinaryStringTrimmed is " + checkIdBinaryStringTrimmed);
		System.out.println("checkIdBinaryStringTrimmed length is " + checkIdBinaryStringTrimmed.length());
		int randomCheckIdDecimal = Integer.parseInt(checkIdBinaryStringTrimmed, 2);
		System.out.println("Decimal value of check is " + randomCheckIdDecimal);

		// Combine date and check id to create rBits
		System.out.println("\nRBITS CALCULATION");
		StringBuffer rBits = new StringBuffer();

		rBits.append(daysFromEpochBinaryStringTrimmed);
		rBits.append(padLeadingZeros(checkIdBinaryStringTrimmed, getCheckNumberLayout().length));

		System.out.println("rBits Binary string is " + rBits);
		System.out.println("rBits length is " + rBits.length() + "\n");

		/** STEP 2: IBITS CALCULATION **/
		System.out.println("IBITS CALCULATION");
		String shortKey = Integer.toBinaryString(locationShortKey);
		String iBitsString = padLeadingZeros(shortKey, getLocationLayout().length);
		System.out.println("ibitsString Binary string is " + iBitsString);
		System.out.println("ibitsString length is " + iBitsString.length() + "\n");

		/** STEP 3: CBITS CALCULATION **/
		System.out.println("CBITS CALCULATION");
		long cBits = checksum4(Long.parseLong(iBitsString, 2), Long.parseLong(rBits.toString(), 2));
		String cBitsBinaryString = padLeadingZeros(Long.toBinaryString(cBits), getChecksumLayout().length);
		System.out.println("cBits (Checksum) is " + cBits);
		System.out.println("cBits Binary string is " + cBitsBinaryString);
		System.out.println("cBits length is " + cBitsBinaryString.length() + "\n");

		/**
		 * STEP 4: Place cBit, iBit and rBit values into the correct positions based on
		 * the POS mapping
		 **/
		long barcode = 0L;

		// Set rBit Values
		barcode = setBits(getFullRLayout(), Integer.parseInt(rBits.toString(), 2), barcode);

		// Set iBit Values
		barcode = setBits(getLocationLayout(), Integer.parseInt(iBitsString, 2), barcode);

		// Set cBit (checkSum)
		barcode = setBits(getChecksumLayout(), Integer.parseInt(cBitsBinaryString, 2), barcode);

		if (barcode < 100000000000L) {
			if (getBarcodeLength()[0] == BARCODE_LENGTH_12[0]) {
				System.out.println("Barcode is less than 100^9");
				System.out.println("Updating 39th bit. Old barcode before adding constant is " + barcode);
				barcode += ADD_TO_UPDATE_BIT_39;
			}
		}

		System.out.println("For store: "+  String.valueOf(getLocationShortKey()) + 
                                   ", check: "  +  Long.toString(getCheckNumber()) + 
                                   ", map: " + getPosMapString() );
		System.out.println("FINAL BARCODE (in decimal) without parity bit:" + barcode + "\n");

		System.out.println("Final Barcode in binary:" + Long.toBinaryString(barcode));
		System.out.println("Final Barcode length is:" + String.valueOf(barcode).length());
		System.out.println("Final Barcode binary length is:" + Long.toBinaryString(barcode).length());

		return barcode;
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

	private long setBits(int[] map, int src, long barcode) {
		printMap(map);
		StringBuffer srcBinary = new StringBuffer(Integer.toBinaryString(src));
		System.out.println("Source binary string is " + srcBinary);
		System.out.println("Source binary string length is " + srcBinary.length());

		for (int i = 0; i < map.length; i++) {
			int bit = (int) getBit(src, (long) i);
			System.out.println("Setting " + map[i] + "th bit in barcode to " + bit);
			barcode = setBit(barcode, map[i], bit);
			System.out.println("Current barcode value is " + padLeadingZeros(Long.toBinaryString(barcode), 40));
		}

		String barcodeBinaryString = Long.toBinaryString(barcode);

		String barcodeBinaryLength40 = padLeadingZeros(barcodeBinaryString, 40);
		System.out.println("Barcode binary string is " + barcodeBinaryLength40);
		System.out.println("Barcode binary string length is " + barcodeBinaryLength40.length() + "\n");

		return barcode;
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
	 * @param binaryString
	 * @param targetLength
	 * @return
	 */
	private String padLeadingZeros(String binaryString, int targetLength) {
		int length = binaryString.length();
		if (length < targetLength) {
			int zerosToAdd = targetLength - length;
			StringBuilder paddedBinary = new StringBuilder();
			for (int i = 0; i < zerosToAdd; i++) {
				paddedBinary.append('0');
			}
			paddedBinary.append(binaryString);
			return paddedBinary.toString();
		}
		return binaryString;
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
		System.out.println("\nGiven map is: ");
		for (int i = 0; i < array.length; i++) {
			System.out.print(array[i]);
			if (i < array.length - 1) {
				System.out.print(", ");
			}
		}
		System.out.println();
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
           } else if (this.posMap == POS_MAP_TYPE_1_SHORT ) {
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

	public int[] getBarcodeLength() {
		return getPosMap().get(BARCODE_LENGTH);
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
		//return concatArrays(getCheckNumberLayout(), getRandomLayout());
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
	
	private static final String BARCODE_LENGTH = "BARCODE_LENGTH";
	private static final String LOCATION_LAYOUT = "LOCATION_LAYOUT";
	private static final String CHECKSUM_LAYOUT = "CHECKSUM_LAYOUT";
	private static final String FULL_R_LAYOUT = "FULL_R_LAYOUT";
	private static final String RANDOM_LAYOUT = "RANDOM_LAYOUT";
	private static final String CHECK_NUMBER_LAYOUT = "CHECK_NUMBER_LAYOUT";
	private static final int[] BARCODE_LENGTH_11 = { 11 };
	private static final int[] BARCODE_LENGTH_12 = { 12 };

	/**
	 * Map 1
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_1 = new HashMap<>();

	private static final int[] MAP_TYPE_1_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28 };
	private static final int[] MAP_TYPE_1_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_1_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_1_CHECKSUM_LAYOUT = { 1, 11, 17, 25 };
	private static final int[] MAP_TYPE_1_LOCATION_LAYOUT = { 3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33 }; // Short Key

	static {
		POS_MAP_TYPE_1.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_1_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_1.put(RANDOM_LAYOUT, MAP_TYPE_1_RANDOM_LAYOUT);
		POS_MAP_TYPE_1.put(FULL_R_LAYOUT, MAP_TYPE_1_FULL_R_LAYOUT);
		POS_MAP_TYPE_1.put(CHECKSUM_LAYOUT, MAP_TYPE_1_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_1.put(LOCATION_LAYOUT, MAP_TYPE_1_LOCATION_LAYOUT);
		POS_MAP_TYPE_1.put(BARCODE_LENGTH, BARCODE_LENGTH_12);
	}
	/** END **/

	/**
	 * Short Map 1 (Aloha Secure)
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_1_SHORT = new HashMap<>();

	private static final int[] MAP_TYPE_1_SHORT_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22 };
	private static final int[] MAP_TYPE_1_SHORT_RANDOM_LAYOUT = { 24, 26, 28, 30, 32, 34, 35 };
	private static final int[] MAP_TYPE_1_SHORT_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 35 };
	private static final int[] MAP_TYPE_1_SHORT_CHECKSUM_LAYOUT = { 1, 11, 17, 25 };
	private static final int[] MAP_TYPE_1_SHORT_LOCATION_LAYOUT = { 3, 5, 7, 9, 13, 15, 19, 21, 23, 27, 29, 31, 33 }; // Short Key
	

	static {
		POS_MAP_TYPE_1_SHORT.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_1_SHORT_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(RANDOM_LAYOUT, MAP_TYPE_1_SHORT_RANDOM_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(FULL_R_LAYOUT, MAP_TYPE_1_SHORT_FULL_R_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(CHECKSUM_LAYOUT, MAP_TYPE_1_SHORT_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(LOCATION_LAYOUT, MAP_TYPE_1_SHORT_LOCATION_LAYOUT);
		POS_MAP_TYPE_1_SHORT.put(BARCODE_LENGTH, BARCODE_LENGTH_11);
	}
	/** END **/

	/**
	 * Map 2
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_2 = new HashMap<>();

	private static final int[] MAP_TYPE_2_CHECK_NUMBER_LAYOUT = { 0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24, 26 };
	private static final int[] MAP_TYPE_2_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_2_FULL_R_LAYOUT = { 0, 2, 4, 6, 8, 10, 13, 15, 16, 19, 20, 22, 23, 24, 26, 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_2_CHECKSUM_LAYOUT = { 1, 12, 18, 27 };
	private static final int[] MAP_TYPE_2_LOCATION_LAYOUT = { 3, 5, 7, 9, 11, 14, 17, 21, 25, 28, 29, 31, 33 }; // Short Key

	static {
		POS_MAP_TYPE_2.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_2_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_2.put(RANDOM_LAYOUT, MAP_TYPE_2_RANDOM_LAYOUT);
		POS_MAP_TYPE_2.put(FULL_R_LAYOUT, MAP_TYPE_2_FULL_R_LAYOUT);
		POS_MAP_TYPE_2.put(CHECKSUM_LAYOUT, MAP_TYPE_2_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_2.put(LOCATION_LAYOUT, MAP_TYPE_2_LOCATION_LAYOUT);
		POS_MAP_TYPE_2.put(BARCODE_LENGTH, BARCODE_LENGTH_12);
	}
	/** END **/

	/**
	 * Map 3
	 **/
	private static final Map<String, int[]> POS_MAP_TYPE_3 = new HashMap<>();

	private static final int[] MAP_TYPE_3_CHECK_NUMBER_LAYOUT = { 0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24, 26 };
	private static final int[] MAP_TYPE_3_RANDOM_LAYOUT = { 30, 32, 34, 35, 36, 37, 38 };
	private static final int[] MAP_TYPE_3_FULL_R_LAYOUT = { 0, 12, 14, 6, 18, 10, 13, 25, 16, 19, 29, 22, 23, 24, 26, 30, 32, 34, 35, 36, 37, 38 };															
	private static final int[] MAP_TYPE_3_CHECKSUM_LAYOUT = { 1, 2, 8, 27 };
	private static final int[] MAP_TYPE_3_LOCATION_LAYOUT = { 3, 5, 7, 9, 11, 4, 17, 21, 15, 28, 20, 31, 33 }; // Short Key

	static {
		POS_MAP_TYPE_3.put(CHECK_NUMBER_LAYOUT, MAP_TYPE_3_CHECK_NUMBER_LAYOUT);
		POS_MAP_TYPE_3.put(RANDOM_LAYOUT, MAP_TYPE_3_RANDOM_LAYOUT);
		POS_MAP_TYPE_3.put(FULL_R_LAYOUT, MAP_TYPE_3_FULL_R_LAYOUT);
		POS_MAP_TYPE_3.put(CHECKSUM_LAYOUT, MAP_TYPE_3_CHECKSUM_LAYOUT);
		POS_MAP_TYPE_3.put(LOCATION_LAYOUT, MAP_TYPE_3_LOCATION_LAYOUT);
		POS_MAP_TYPE_3.put(BARCODE_LENGTH, BARCODE_LENGTH_12);
	}
	/** END **/

	private static final long ADD_TO_UPDATE_BIT_39 = 549755813888L;

	/**
	 * DO NOT USE
	 * 
	 * @deprecated
	 * @param barcode
	 */
	private void validateBarcode(long barcode) {
		// int r_prime = output.get("random");
		// int c_prime = output.get("checksum");

		PunchhPOSBarcodeGenerator barcodeGenerator = new PunchhPOSBarcodeGenerator();
		int location_short_key = barcodeGenerator.getLocationShortKey();

		// WORKS
		int decodedLocation = decode(getLocationLayout(), barcode);
		assertFunction(location_short_key == decodedLocation,
				String.format("%d must equal %d", decodedLocation, location_short_key));
		System.out.println("Encoded location value is " + location_short_key);

		// BROKEN
		int decodedCheckNumber = decode(getCheckNumberLayout(), barcode);
		System.out.println("Encoded check number value is " + getCheckNumber());
		assertFunction(decodedCheckNumber == getCheckNumber(),
				String.format("%d must equal %d", getCheckNumber(), decodedCheckNumber));

		// int decodedRandomNumber = decode(RANDOM_LAYOUT, barcode);
	}

	/**
	 * DO NOT USE
	 * @param map
	 * @param barcode
	 * @return
	 * 
	 * @deprecated
	 */
	private int decode(int[] map, long barcode) {
		// Converting barcode to integer
		return decodeBitsWith(map, barcode);
	}

	/**
	 * DO NOT USE
	 * @param map
	 * @param barcode
	 * @return
	 * 
	 * @deprecated
	 */
	private int decodeBitsWith(int[] map, long barcode) {
		String barcodeBinaryString = Long.toBinaryString(barcode);
		String barcodeBinaryLength40 = padLeadingZeros(barcodeBinaryString, 40);
		System.out.println("Barcode binary string is " + barcodeBinaryLength40);
		int index = 0;
		int tail = barcodeBinaryString.length();
		System.out.println("\n");
		while (index < barcodeBinaryString.length()) {
			System.out.println("Bit " + index + " is set to " + barcodeBinaryString.charAt(tail - 1));
			index++;
			tail--;
		}
		printMap(map);

		long decodedValue = 0;
		for (int i = 0; i < map.length; i++) {
			int bit = (int) getBit(barcode, (long) map[i]);
			System.out.println("Bit for map[i] " + map[i] + " is " + bit);
			decodedValue = setBit(decodedValue, i, bit);
			System.out.println("Decoded value in binary is " + Long.toBinaryString(decodedValue));
		}

//		for (int i = 0; i < map.length; i++) {
//			long j = (1L << map[i]);
//			System.out.println("Processing map index "+i+" with bit value "+map[i]);
//			if ((barcode & j) != 0) {
//				System.out.println("AND'ing barcode with bit " + map[i] + " where j is " + j);
//				//decodedValue |= (1L << i);
//				decodedValue = setBit(decodedValue,map[i],1);
//			}
//		}

		System.out.println("Decoded value for given map is " + decodedValue);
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
