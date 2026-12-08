package entity;

import java.util.Set;

// A Class design to store and uncode hex digit color code into rgb integers
public class RGBColor {
    private final int RED;
    private final int GREEN;
    private final int BLUE;

    public RGBColor(String c) {
        // The legal input of color is "#XXXXXX", index 1 and 2 is hexDigit for red
        // index 3 and 4 is for green; index 5 and 6 for blue.
        if (c.charAt(0) != '#') {throw new IllegalArgumentException("your color input is invalid");
            }
        String color = c.substring(1).toLowerCase();
        Set<Character> wordBank = Set.of('0', '1', '2', '3', '4', '5', '6',
                    '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f');
        if (color.length() != 6) {
            throw new IllegalArgumentException("your color input is invalid");
        }
        for (int i = 0; i < color.length(); i++) {
            if (!wordBank.contains(color.charAt(i))) {
                throw new IllegalArgumentException("your color input is invalid");
            }
        }
        String hexDigits = "0123456789abcdef";
        this.RED = hexDigits.indexOf(String.valueOf(color.charAt(0))) * 16 +
                hexDigits.indexOf(String.valueOf(color.charAt(1)));
        this.GREEN = hexDigits.indexOf(String.valueOf(color.charAt(2))) * 16 +
                hexDigits.indexOf(String.valueOf(color.charAt(3)));
        this.BLUE = hexDigits.indexOf(String.valueOf(color.charAt(4))) * 16 +
                hexDigits.indexOf(String.valueOf(color.charAt(5)));

    }

    public int getBlue() {
        return BLUE;
    }

    public int getGreen() {
        return GREEN;
    }

    public int getRed() {
        return RED;
    }
}
