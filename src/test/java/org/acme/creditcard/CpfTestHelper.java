package org.acme.creditcard;

import java.util.concurrent.ThreadLocalRandom;

public final class CpfTestHelper {

  private CpfTestHelper() {
  }

  public static String generateValidCpf() {
    int[] d = new int[11];
    for (int i = 0; i < 9; i++) {
      d[i] = ThreadLocalRandom.current().nextInt(0, 10);
    }
    d[9] = firstCheckDigit(d);
    d[10] = secondCheckDigit(d);
    return String.format("%d%d%d.%d%d%d.%d%d%d-%d%d",
        d[0], d[1], d[2], d[3], d[4], d[5], d[6], d[7], d[8], d[9], d[10]);
  }

  private static int firstCheckDigit(int[] d) {
    int sum = 10 * d[0] + 9 * d[1] + 8 * d[2] + 7 * d[3] + 6 * d[4] + 5 * d[5] + 4 * d[6] + 3 * d[7] + 2 * d[8];
    int r = sum % 11;
    return r < 2 ? 0 : 11 - r;
  }

  private static int secondCheckDigit(int[] d) {
    int sum = 10 * d[1] + 9 * d[2] + 8 * d[3] + 7 * d[4] + 6 * d[5] + 5 * d[6] + 4 * d[7] + 3 * d[8] + 2 * d[9];
    int r = sum % 11;
    return r < 2 ? 0 : 11 - r;
  }
}
