import { Routes } from '@angular/router';

import { HomeComponent } from './core/home/home.component';
import { NotAuthorizedComponent } from './core/not-authorized/not-authorized.component';
import { PageNotFoundComponent } from './core/page-not-found/page-not-found.component';
import { authGuard } from './security/auth.guard';
import { LoginFormComponent } from './security/login-form/login-form.component';
import { UserRegisterComponent } from '../users/user-register/user-register.component';

export const routes: Routes = [
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  {
    path: 'home',
    component: HomeComponent,
    title: 'Repare Aí - Painel inicial',
    canActivate: [authGuard],
    data: { roles: ['ROLE_USER'] }
  },
  { path: 'login', component: LoginFormComponent, title: 'Repare Aí - Login' },
  { path: 'users/new', component: UserRegisterComponent, title: 'Repare Aí - Cadastro de usuário' },
  { path: 'not-authorized', component: NotAuthorizedComponent, title: 'Repare Aí - Acesso negado' },
  { path: 'page-not-found', component: PageNotFoundComponent, title: 'Repare Aí - Página não encontrada' },
  { path: '**', redirectTo: 'page-not-found' }
];
