/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package validacao;
import java.time.LocalDate;
import java.time.Period;

public class Validacao {
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";

    public static boolean isValidCPF(String cpf) {
            if (cpf == null) return false;

            // Remove caracteres não numéricos
            cpf = cpf.replaceAll("\\D", "");

            // Verifica se tem 11 dígitos
            if (cpf.length() != 11) return false;

            // Elimina CPFs com todos os dígitos iguais (ex: 11111111111)
            if (cpf.matches("(\\d)\\1{10}")) return false;

            try {
                // Cálculo do primeiro dígito verificador
                int soma = 0;
                for (int i = 0; i < 9; i++) {
                    soma += (cpf.charAt(i) - '0') * (10 - i);
                }
                int digito1 = 11 - (soma % 11);
                if (digito1 >= 10) digito1 = 0;

                // Cálculo do segundo dígito verificador
                soma = 0;
                for (int i = 0; i < 10; i++) {
                    soma += (cpf.charAt(i) - '0') * (11 - i);
                }
                int digito2 = 11 - (soma % 11);
                if (digito2 >= 10) digito2 = 0;

                // Verifica se os dígitos calculados batem com os informados
                return digito1 == (cpf.charAt(9) - '0') &&
                        digito2 == (cpf.charAt(10) - '0');
            } catch (Exception e) {
                return false;
            }
        }

        // Expressão regular básica para validar emails

    public static boolean isValid(String email) {
            if (email == null || email.isEmpty()) {
                return false;
            }
            return email.matches(EMAIL_REGEX);
    }
    public static boolean isSenhaForte(String senha) {
        if (senha == null || senha.length() < 8) {
            /*JOptionPane.showMessageDialog(null, "Digite uma senha forte:\n Pelo menos:\n" +
                    "         1 letra maiúscula\n" +
                    "         1 letra minúscula\n" +
                    "         1 número\n" +
                    "         1 caractere especial");*/
            return false;
        }


        String regex = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$";

        return senha.matches(regex);
    }
    public static int idadeValida(LocalDate dataNascimento) {

        LocalDate hoje = LocalDate.now();

        // 1. Verifica se a data de nascimento é no futuro
        if (dataNascimento.isAfter(hoje)) {
            return 1;
        }

        Period periodo = Period.between(dataNascimento, hoje);

        // 2. Verifica se a pessoa tem menos de 18 anos
        if (Period.between(dataNascimento, hoje).getYears() < 18) {
            return 2;
        }

        // 3. Se passou pelas validações acima, a pessoa tem 18 anos ou mais
        return 0;
    }

}
