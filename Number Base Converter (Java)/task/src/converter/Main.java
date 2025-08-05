package converter;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Scanner;


public class Main {
    private static String DIGITS;
    private static final int FRACTION_PRECISION = 5;
    public static void main(String[] args) {
        DIGITS = makeDigits();

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("Enter two numbers in format: {source base} {target base} (To quit type /exit)");
            String line = scanner.nextLine().trim();

            if (line.equalsIgnoreCase("/exit")) System.exit(0);

            String[] numbers = line.split("\\s+");
            if (numbers.length != 2){
                System.out.println("Invalid input");
                continue;
            }

            int sourceBase, targetBase;

            try{
                sourceBase = Integer.parseInt(numbers[0]);
                targetBase = Integer.parseInt(numbers[1]);

                if (sourceBase < 2 || sourceBase > 36 || targetBase < 2 || targetBase > 36) {
                    System.out.println("Bases must be between 2 and 36");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input");
                continue;
            }

           while(true){
               System.out.printf("Enter number in base %d to convert to base %d (To go back type /back) ",  sourceBase, targetBase);
               String input = scanner.nextLine().trim();
               if (input.equalsIgnoreCase("/back")) {
                   System.out.println();
                   break;
               }
               try{
                   String result = convert(sourceBase, targetBase, input);
                   System.out.println("Conversion result: " + result);
                   System.out.println();
               } catch (Exception e) {
                   System.out.println("Invalid input or cannot convert");
               }
           }
        }

    }

    private static String makeDigits() {
        StringBuilder result = new StringBuilder();
        for (char ch =  '0'; ch <= '9'; ch++) result.append(ch);
        for (char ch = 'a'; ch <= 'z'; ch++) result.append(ch);
        return result.toString();
    }

    private static String convert(int sourceBase, int targetBase, String input) {
        input = input.toLowerCase();
        String[] parts = input.split("\\.");
        String integerPart = parts[0];
        String fractionPart = parts.length > 1 ? parts[1] : "";

        BigInteger decimalInt = convertToDecimal(sourceBase, integerPart);
        String targetBaseInt = convertToBase(targetBase, decimalInt);

        if (fractionPart.isEmpty()){
            return targetBaseInt;
        } else {
            BigDecimal decimalFrac = convertFractionalToDecimal(sourceBase, fractionPart);
            String targetBaseFrac = convertFractionToBase(targetBase, decimalFrac);
            return targetBaseInt + "." + targetBaseFrac;
        }
    }

    private static BigDecimal convertFractionalToDecimal(int sourceBase, String frac) {
        BigDecimal result = BigDecimal.ZERO;
        BigDecimal base = BigDecimal.valueOf(sourceBase);
        for (int i = 0; i < frac.length(); i++) {
            int digit = DIGITS.indexOf(frac.charAt(i));
            if (digit == -1 || digit >= sourceBase) throw new NumberFormatException("Cannot convert " + frac + " to decimal");
            BigDecimal digitBd = BigDecimal.valueOf(digit);
            BigDecimal denominator = base.pow(i + 1);
            BigDecimal value = digitBd.divide(denominator, FRACTION_PRECISION + 20, RoundingMode.FLOOR);
            result = result.add(value);
        }
        return result;
    }


    private static String convertFractionToBase(int targetBase, BigDecimal fraction) {
        StringBuilder sb = new StringBuilder();
        BigDecimal base = BigDecimal.valueOf(targetBase);
        BigDecimal current = fraction;
        for (int i = 0; i < FRACTION_PRECISION; i++) {
            current = current.multiply(base);
            int digit = current.intValue();

            sb.append(DIGITS.charAt(digit));
            current = current.subtract(BigDecimal.valueOf(digit));
        }
        return sb.toString();
    }

    private static String convertToBase(int targetBase, BigInteger decimal) {
        StringBuilder result = new StringBuilder();
        if (decimal.equals(BigInteger.ZERO)) return "0";
        BigInteger base = BigInteger.valueOf(targetBase);
        BigInteger current = decimal;
        while (current.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] rem = current.divideAndRemainder(base);
            int remainder = rem[1].intValue();
            result.append(DIGITS.charAt(remainder));
            current = rem[0];
        }
        return result.reverse().toString();
    }

    private static BigInteger convertToDecimal(int base, String number) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < number.length(); i++) {
            char c = number.charAt(i);
            int digitValue = DIGITS.indexOf(c);
            if (digitValue == -1 || digitValue >= base) {
                throw new NumberFormatException("Cannot convert " + number + " to decimal");
            }
            result = result.multiply(BigInteger.valueOf(base)).add(BigInteger.valueOf(digitValue));
        }
        return result;
    }

}
