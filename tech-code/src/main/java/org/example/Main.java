package org.example;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {


    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        long n = Long.parseUnsignedLong(scanner.nextLine());
        long idx = 10, z = 2;

        if (n <= 9) {
            System.out.println(n);
            return;
        }

        n -= 9;
        while (true) {
            long num = (idx * 9 * z);

            if (n <= num)
                break;

            n -= num;
            idx *= 10;
            z++;
        }

        long g = n / z;
        if (n % z == 0)
            g--;
        long digit = (n - 1) % z;
        digit = z - digit;

        long num = idx + g;

        while (digit > 1) {
            num /= 10;
            digit--;
        }

        num %= 10;
        String ans = Long.toUnsignedString(num);
        System.out.println(ans);


    }

}
