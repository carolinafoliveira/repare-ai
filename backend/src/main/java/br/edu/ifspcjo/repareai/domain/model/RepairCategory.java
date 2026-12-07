// Define as categorias aceitas pela API nos formulários e nos filtros.
package br.edu.ifspcjo.repareai.domain.model;

public enum RepairCategory {
    // Os códigos da lista precisam coincidir com os valores usados nas opções e nos filtros do Angular.
    ROUPAS,
    CALCADOS,
    MOVEIS,
    ELETRODOMESTICOS,
    ELETRONICOS,
    // OUTROS permite classificar solicitações que não se encaixam nas categorias específicas.
    OUTROS
}
