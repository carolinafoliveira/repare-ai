export class User {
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

  private static formatDate(date: string): string | null {
    if (!date) {
      return null;
    }

    return date.split('-').reverse().join('/');
  }
}
