// Alinha categorias, permissões e formatos de dados entre as telas e a API.
export const REPAIR_CATEGORIES = [
  // Cada opção associa um código enviado à API a um nome mostrado na tela.
  { value: 'ROUPAS', label: 'Roupas' },
  { value: 'CALCADOS', label: 'Calçados' },
  { value: 'MOVEIS', label: 'Móveis' },
  { value: 'ELETRODOMESTICOS', label: 'Eletrodomésticos' },
  { value: 'ELETRONICOS', label: 'Eletrônicos' },
  { value: 'OUTROS', label: 'Outros' }
] as const;

// Mantém os nomes de permissões iguais aos avaliados pela API.
export const SEARCH_REPAIR_REQUEST = 'ROLE_SEARCH_REPAIR_REQUEST';
export const REGISTER_REPAIR_REQUEST = 'ROLE_REGISTER_REPAIR_REQUEST';

// O tipo da categoria deriva da lista para acompanhar os valores disponíveis.
export type RepairCategory = typeof REPAIR_CATEGORIES[number]['value'];

// Descreve apenas os campos editáveis enviados pelo formulário.
export interface RepairRequestInput {
  itemName: string;
  category: RepairCategory | '';
  description: string;
}

// Inclui os campos gerados pelo servidor e usados pela lista.
export interface RepairRequest {
  id: number;
  itemName: string;
  category: RepairCategory;
  description: string;
  createdDate: string;
}

// Um filtro vazio representa um parâmetro ausente na chamada HTTP.
export interface RepairRequestFilter {
  category: RepairCategory | '';
  initialDate: string;
  finalDate: string;
}
