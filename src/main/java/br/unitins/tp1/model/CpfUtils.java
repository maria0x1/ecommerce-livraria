package br.unitins.tp1.model;

public final class CpfUtils {

    private CpfUtils() {
    }

    public static String normalize(String cpf) {
        return cpf == null ? null : cpf.replaceAll("\\D", "");
    }

    public static boolean isValid(String cpf) {
        if (cpf == null || !cpf.matches("[0-9.\\-\\s]+")) {
            return false;
        }
        String digits = normalize(cpf);
        if (digits.length() != 11 || digits.chars().distinct().count() == 1) {
            return false;
        }

        int first = calculateDigit(digits, 9);
        int second = calculateDigit(digits, 10);
        return digits.charAt(9) - '0' == first && digits.charAt(10) - '0' == second;
    }

    private static int calculateDigit(String digits, int length) {
        int sum = 0;
        for (int index = 0; index < length; index++) {
            sum += (digits.charAt(index) - '0') * (length + 1 - index);
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
