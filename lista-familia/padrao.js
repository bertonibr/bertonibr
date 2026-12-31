/* Lista padrão (catálogo) por tipo de lista.
   Na lista, "Escolher da lista padrão" mostra estes itens para marcar
   o que falta. A ordem das seções é a ordem em que aparecem na lista.
   Para mudar: edite aqui (um item por posição, entre aspas). */
window.LISTA_PADRAO = {
  mercado: [
    { secao: 'Hortifruti', itens: [
      'Abobrinha', 'Alho', 'Ameixa seca', 'Banana', 'Cebola', 'Cenoura', 'Frutas da Antonella',
      'Goiaba', 'Limão', 'Maçã', 'Mamão', 'Melancia', 'Melão', 'Mexerica', 'Pera', 'Tomate',
      'Uva', 'Uva-passa',
    ] },
    { secao: 'Mercado', itens: [
      'Açúcar', 'Arroz', 'Aveia em flocos', 'Biscoito de polvilho', 'Biscoito rosquinha',
      'Bolo (Peg e Pese)', 'Café', 'Coador de café', 'Fermento', 'Geleia', 'Leite',
      'Leite condensado', 'Macarrão cabelo de anjo', 'Macarrão espaguete', 'Macarrão parafuso',
      'Molho de macarrão', 'Óleo', 'Ovo de codorna', 'Ovos', 'Pão', 'Pão de forma', 'Papinha mel',
      'Rap10', 'Refrigerante', 'Tody Light', 'Torta de frango (Peg e Pese)',
    ] },
    { secao: 'Limpeza e higiene', itens: [
      'Álcool', 'Amaciante', 'Cândida', 'Cloro', 'Detergente', 'Esponja de pia', 'Paninho de pia',
      'Papel higiênico', 'Papel toalha', 'Pasta de dente', 'Sabonete', 'Veja',
    ] },
    { secao: 'Geladeira', itens: [
      'Batata frita', 'Iogurte natural', 'Manteiga', 'Milho congelado', 'Mussarela', 'Pão de queijo',
      'Presunto', 'Queijo branco', 'Requeijão', 'Suco de laranja', 'Suco de uva (Antonella)',
    ] },
  ],
  // Viagem: uma categoria por pessoa. Itens sem categoria vão para "Geral".
  viagem: [
    { secao: 'Bruno', itens: [] },
    { secao: 'Giovanna', itens: [] },
    { secao: 'Antonella', itens: [] },
    { secao: 'Giulia', itens: [] },
    { secao: 'Mel', itens: [] },
    { secao: 'Geral', itens: [] },
  ],
};
