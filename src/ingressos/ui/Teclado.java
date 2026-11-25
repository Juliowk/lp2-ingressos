package ingressos.ui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Teclado {
    
    private static final Scanner SC = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String lerTexto(String rotulo) {
        System.out.print(rotulo);
        return SC.nextLine().trim();
    }

    public static int lerInt(String rotulo) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(rotulo));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    public static int lerIntEntre(String rotulo, int minimo, int maximo) {
        while (true) {
            int numero = lerInt(rotulo);
            if (numero >= minimo && numero <= maximo) {
                return numero;
            }
            System.out.println("Digite um número entre " + minimo + " e " + maximo + ".");
        }
    }

    public static double lerDouble(String rotulo) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(rotulo).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 40,50).");
            }
        }
    }

    public static LocalDateTime lerDataHora(String rotulo) {
        while (true) {
            try {
                return LocalDateTime.parse(lerTexto(rotulo), FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("Use o formato dd/MM/aaaa HH:mm");
            }
        }
    }

    public static LocalDate lerData(String rotulo) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(rotulo), FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Use o formato dd/MM/aaaa");
            }
        }
    }

    public static String formatar(LocalDateTime dataHora) {
        return dataHora.format(FORMATO);
    }
}