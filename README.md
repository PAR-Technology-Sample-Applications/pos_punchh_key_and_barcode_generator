# Punchh Barcode Generator

This repository contains the code for the Punchh Barcode generator. Each barcode represents a fully paid receipt of the restaurant, and its generation is triggered by the Point of Sale (POS) system. These barcodes enable users of the Punchh API to execute proper Punchh checkins for a Punchh POS integration.

## class PunchhPOSBarcodeGenerator

This is the class which implements the code which generates the Punch Key, which the integration uses to generate a EAN-13 parity byte and generate a full POS barcode. 

The function `PunchPOSBarCodeGenerator::generateBarcode()`  generates 11 or 12 byte bar codes (without the parity byte). There are also other public and private methods in this class which help use this main function. 

The code is well documented and shows step by step how to generate the data for the barcode, and how to use the map to distribute it into the 40-bit barcode (without the EAN-13 parity byte). 


# Program Structure

This program has the following files:
- **./Dockerfile.javalang** - This shows how to build and run the barcode testing program within Docker. 
- **./java/PunchhPOSBarcodeGenerator.java**  - This is the main file for the Java implementation of the barcode generator.
- **./README.md** - This contains the instructions for using this repository in Markdown.
- **./LICENSE.md** - This file contains a reference license for using the software in this repository. 


# How to Run the Barcode Generator Program

As a prerequisite, Docker must be installed on your computer. 

After downloading the program files and decompressing them into the folder structure, go to the top of that file tree. e.g.  `~/code/punchh_barcode_generator` do the following:

```
cd ~/code/punchh_barcode_generator

docker build -t punchh/barcode_generator -f Dockerfile.javalang .

docker run -i --rm  punchh/barcode_generator

```
The first command goes to the correct directory, the second command builds the docker image, and the third command runs the program. 

The program is interactive, and there is a "help" command to show which commands can be run. 


## How To Use This Code In Your Program

1. Copy the file `./java/PunchhPOSBarcodeGenerator.java` into your project.
2. Edit the file and completely remove the method `public static void main()` on or about line 31.
3. Use the class `PunchhPOSBarcodeGenerator` in your program. 
4. The function `public static void main()` from step 2 shows how to use the class. 


