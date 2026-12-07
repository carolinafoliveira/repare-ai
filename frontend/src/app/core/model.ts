// Representa os dados de uma conta e prepara o formato usado pela API.
export class User {
  // Os campos começam vazios para abastecer o formulário de cadastro antes da digitação.
  id?: number;
  name = '';
  email = '';
  password = '';
  birthDate = '';
  gender = '';
  neighborhood = '';
  profile = '';
  displayName = '';
  active = true;

  // Monta os campos que o endpoint espera e converte a data de nascimento.
  static toJson(user: User): {
    name: string;
    email: string;
    password: string;
    birthDate: string | null;
    gender: string;
    neighborhood: string;
    profile: string;
    displayName: string;
  } {
    return {
      name: user.name,
      email: user.email,
      password: user.password,
      birthDate: User.formatDate(user.birthDate),
      gender: user.gender,
      neighborhood: user.neighborhood,
      profile: user.profile,
      displayName: user.displayName
    };
  }

  // Converte a data do campo HTML de ano-mês-dia para dia/mês/ano.
  private static formatDate(date: string): string | null {
    if (!date) {
      return null;
    }

    return date.split('-').reverse().join('/');
  }
}
