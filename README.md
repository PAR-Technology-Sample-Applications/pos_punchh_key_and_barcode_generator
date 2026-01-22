# PAR POS Punchh Key and Barcode Generator

This repository contains the code for the PAR POS Punchh Key and  Barcode generator. Each Punchh key or barcode represents a fully paid receipt of the restaurant, and its generation is triggered by the Point of Sale (POS) system. These Punchh keys or barcodes enable users of the Punchh API to execute proper Punchh checkins for a Punchh POS integration.

## class POSPunchhKeyAndBarcodeGenerator

This is the class which implements the code which generates the Punch Key, which the integration uses to generate a EAN-13 parity byte and generate a full POS barcode. 

The function `POSPunchhKeyAndBarcodeGenerator::generatePunchhKey()`  generates 11 or 12 byte Punchh keys. There are also other public and private methods in this class which help use this main function. 

The code is well documented and shows step by step how to generate the data for the Punchh key, and how to use the map to distribute it into the 40-bit Punchh key.


# Program Structure

This program has the following files:
- **./Dockerfile.javalang** - This shows how to build and run the Punchh key and barcode testing program within Docker. 
- **./java/POSPunchhKeyAndBarcodeGenerator.java**  - This is the main file for the Java implementation of the barcode generator.
- **./README.md** - This contains the instructions for using this repository in Markdown.
- **./LICENSE.md** - This file contains a reference license for using the software in this repository. 


# How to Run the Barcode Generator Program

As a prerequisite, Docker must be installed on your computer. 

After downloading the program files and decompressing them into the folder structure, go to the top of that file tree. e.g.  `~/code/pos_punchh_key_and_barcode_generator` do the following if you want to run the Java version. 

```bash
cd ~/code/pos_punchh_key_and_barcode_generator

docker build -t punchh/pos_punchh_key_and_barcode_generator_java -f Dockerfile.javalang .

docker run -i --rm  punchh/pos_punchh_key_and_barcode_generator_java

```

Do the following if you want to run the Python version:
```bash
cd ~/code/pos_punchh_key_and_barcode_generator

docker build -t punchh/pos_punchh_key_and_barcode_generator_python -f Dockerfile.python .

docker run -i --rm  punchh/pos_punchh_key_and_barcode_generator_python
```
The first command goes to the correct directory, the second command builds the docker image, and the third command runs the program. 

The program is interactive, and there is a "help" command to show which commands can be run. 


## How To Use This Code In Your Program

1. Copy the file `./java/POSPunchhKeyAndBarcodeGenerator.java` into your project.
2. Edit the file and completely remove the method `public static void main()` on or about line 31.
3. Use the class `POSPunchhKeyAndBarcodeGenerator` in your program. 
4. The function `public static void main()` from step 2 shows how to use the class. 

Test
