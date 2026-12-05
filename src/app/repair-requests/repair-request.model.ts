export const REPAIR_CATEGORIES = [
  { value: 'ROUPAS', label: 'Roupas' },
  { value: 'CALCADOS', label: 'Calçados' },
  { value: 'MOVEIS', label: 'Móveis' },
  { value: 'ELETRODOMESTICOS', label: 'Eletrodomésticos' },
  { value: 'ELETRONICOS', label: 'Eletrônicos' },
  { value: 'OUTROS', label: 'Outros' }
] as const;

export const SEARCH_REPAIR_REQUEST = 'ROLE_SEARCH_REPAIR_REQUEST';
export const REGISTER_REPAIR_REQUEST = 'ROLE_REGISTER_REPAIR_REQUEST';

export type RepairCategory = typeof REPAIR_CATEGORIES[number]['value'];

export interface RepairRequestInput {
  itemName: string;
  category: RepairCategory | '';
  description: string;
}

export interface RepairRequest {
  id: number;
  itemName: string;
  category: RepairCategory;
  description: string;
  createdDate: string;
}

export interface RepairRequestFilter {
  category: RepairCategory | '';
  initialDate: string;
  finalDate: string;
}
