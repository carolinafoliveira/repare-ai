// Associa endereços a telas e declara as permissões exigidas pelas rotas protegidas.
import { Routes } from '@angular/router';

import { HomeComponent } from './core/home/home.component';
import { NotAuthorizedComponent } from './core/not-authorized/not-authorized.component';
import { PageNotFoundComponent } from './core/page-not-found/page-not-found.component';
import { RepairRequestListComponent } from './repair-requests/repair-request-list.component';
import { RepairRequestRegisterComponent } from './repair-requests/repair-request-register.component';
import { REGISTER_REPAIR_REQUEST, SEARCH_REPAIR_REQUEST } from './repair-requests/repair-request.model';
import { authGuard } from './security/auth.guard';
import { LoginFormComponent } from './security/login-form/login-form.component';
import { UserRegisterComponent } from '../users/user-register/user-register.component';

export const routes: Routes = [
  // A raiz redireciona ao painel somente quando o endereço inteiro está vazio.
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  // O painel exige a permissão básica ROLE_USER.
  {
    path: 'home',
    component: HomeComponent,
    title: 'Repare Aí - Painel inicial',
    canActivate: [authGuard],
    data: { roles: ['ROLE_USER'] }
  },
  // A lista exige a permissão de consulta de solicitações.
  {
    path: 'repair-requests',
    component: RepairRequestListComponent,
    title: 'Repare Aí - Minhas solicitações',
    canActivate: [authGuard],
    data: { roles: [SEARCH_REPAIR_REQUEST] }
  },
  // O formulário exige a permissão de cadastro.
  {
    path: 'repair-requests/new',
    component: RepairRequestRegisterComponent,
    title: 'Repare Aí - Nova solicitação',
    canActivate: [authGuard],
    data: { roles: [REGISTER_REPAIR_REQUEST] }
  },
  // Rotas públicas permitem entrar, criar conta e consultar as páginas de erro.
  { path: 'login', component: LoginFormComponent, title: 'Repare Aí - Login' },
  { path: 'users/new', component: UserRegisterComponent, title: 'Repare Aí - Cadastro de usuário' },
  { path: 'not-authorized', component: NotAuthorizedComponent, title: 'Repare Aí - Acesso negado' },
  { path: 'page-not-found', component: PageNotFoundComponent, title: 'Repare Aí - Página não encontrada' },
  // A rota curinga precisa ficar no fim para capturar somente endereços não reconhecidos.
  { path: '**', redirectTo: 'page-not-found' }
];
