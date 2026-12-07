LAUDO DE QUALIDADE DE SOFTWARE — FRONTEND

Projeto: Doce Miolo — loja virtual de cupcakes artesanais
Data: 5 de dezembro de 2026
Finalidade: apresentar a interface web, suas tecnologias, funcionalidades e resultados dos testes automatizados para fins acadêmicos.

1. INTRODUÇÃO

O frontend do Doce Miolo é a aplicação web utilizada por clientes e administradores da loja. A interface permite consultar o catálogo, autenticar-se, organizar produtos em um carrinho, informar dados de entrega e acompanhar pedidos. O sistema também possui uma área administrativa para consultar indicadores e informações de pedidos.

A aplicação foi desenvolvida com Next.js e React. O frontend se comunica com uma API REST responsável por aplicar regras de negócio, validar permissões e persistir informações.

2. OBJETIVOS

O frontend tem como objetivos:

• Oferecer uma interface acessível para consulta de produtos e realização de pedidos.
• Permitir cadastro e autenticação de clientes.
• Exibir informações de conta, carrinho e pedidos.
• Apresentar uma área administrativa para acompanhamento da operação da loja.
• Integrar a experiência do usuário com a API do sistema por meio de requisições HTTP.

3. TECNOLOGIAS UTILIZADAS

Next.js 16.4.3: framework React utilizado para páginas, navegação e rotas da aplicação.
React 19.3.0: biblioteca utilizada para construir componentes e interfaces interativas.
TypeScript 5: linguagem com tipagem estática utilizada no código da aplicação.
Tailwind CSS 4: ferramenta de estilização baseada em classes utilitárias.
Componentes shadcn/ui e Base UI: componentes utilizados como base para elementos da interface.
Jest 30 e Testing Library: ferramentas utilizadas nos testes unitários.
Jest com jsdom: ambiente de execução dos testes de componentes e lógica relacionada ao navegador.

4. ORGANIZAÇÃO E ARQUITETURA

O código do frontend está localizado em frontend/src. A aplicação utiliza o App Router do Next.js. As páginas ficam organizadas por rota em src/app, os componentes reutilizáveis ficam em src/components e a lógica compartilhada da loja fica em src/lib.

As páginas e funcionalidades principais são:

• / — página principal e catálogo.
• /login — autenticação.
• /cadastro — criação de conta.
• /recuperar-senha — tela informativa de recuperação de senha.
• /conta — informações da conta do cliente.
• /carrinho — produtos selecionados.
• /entrega — informações relacionadas à entrega.
• /pagamento — etapa de pagamento.
• /pedidos — consulta dos pedidos.
• /pedido/[id] — visualização de um pedido específico.
• /admin — dashboard administrativo.

As rotas em src/app/api funcionam como proxies do Next.js para encaminhar solicitações à API backend. Entre as operações encaminhadas estão autenticação, cadastro, consulta de produtos, carrinho, endereços, pedidos e dashboard administrativo.

5. FUNCIONAMENTO PRINCIPAL

5.1 Catálogo e carrinho

O catálogo obtém os produtos da API, incluindo nome, preço, imagem e disponibilidade. Produtos indisponíveis são sinalizados e não podem ser adicionados ao carrinho. O carrinho é mantido no navegador durante a navegação e sincronizado com o backend durante o fluxo de finalização do pedido.

5.2 Autenticação e sessão

O login e o cadastro enviam os dados para as rotas de API correspondentes. Após autenticar, o frontend utiliza o token recebido nas solicitações protegidas. O token fica armazenado em sessionStorage durante a sessão do navegador. Essa escolha é adequada para a implementação atual, mas o token fica acessível ao JavaScript executado na página; uma solução de produção deve avaliar o uso de cookies HttpOnly e as proteções contra CSRF e XSS.

5.3 Entrega e pedidos

No fluxo de compra, o cliente seleciona os produtos e informa os dados necessários para a entrega. Antes da confirmação, o frontend sincroniza o carrinho com o catálogo e envia à API os dados do endereço e, quando informado, o código de cupom. O backend valida a solicitação e registra o pedido.

5.4 Administração

A página administrativa apresenta indicadores e informações sobre períodos, pedidos e pagamentos. O serviço de dashboard está em src/lib/admin-dashboard.ts. Parte do resumo de pedidos ainda utiliza dados simulados no frontend; portanto, essa área não representa uma integração completa com dados administrativos reais.

6. TESTES UNITÁRIOS

6.1 Ferramentas e execução

Os testes utilizam Jest, Testing Library e o ambiente jsdom. As respostas HTTP são simuladas nos testes que verificam integração com serviços, evitando depender da API externa durante a execução unitária.

Para executar todos os testes e gerar o relatório de cobertura, abra o terminal na pasta frontend e rode:

    npm.cmd test -- --coverage

Para executar os testes sem o relatório de cobertura:

    npm.cmd test

6.2 Casos cobertos

shop-data.test.ts — 11 testes

Verifica o cálculo da taxa de entrega e a regra de entrega gratuita, a formatação de moeda, a validação de e-mail, a formatação de CEP e telefone e a conversão de endereços de imagens.

admin-dashboard.test.ts — 6 testes

Verifica a transformação dos dados do dashboard, incluindo valores numéricos e status de pedidos; a validação de datas para períodos personalizados; a apresentação de erros da API; a rejeição de status desconhecidos; e o envio de alterações de status com identificadores codificados.

shop-store.test.tsx — 5 testes

Verifica a normalização do e-mail no login, o armazenamento do token na sessão, operações de inclusão/alteração/remoção de itens do carrinho, o bloqueio de produtos indisponíveis, a exigência de autenticação para finalizar pedidos e a rejeição de dados inválidos persistidos no navegador.

6.3 Resultado da execução

Execução realizada em 6 de dezembro de 2026:

Suítes aprovadas: 3 de 3.
Testes aprovados: 22 de 22.
Testes falhos: 0.
Snapshots: 0.

Cobertura medida pelo Jest:

Statements: 63,09%.
Branches: 44,6%.
Funções: 68%.
Linhas: 67,94%.

A cobertura de shop-data.ts foi de 90% de statements; admin-dashboard.ts alcançou 82,66%; e shop-store.tsx alcançou 55,87%. O projeto não possui um limite mínimo de cobertura configurado. Os números indicam quais partes foram exercitadas pelos testes existentes, mas não garantem ausência de defeitos.

7. OUTRAS VERIFICAÇÕES

Na validação realizada em 6 de dezembro de 2026, o ESLint terminou sem erros. A checagem TypeScript e o build de produção, porém, não foram concluídos com sucesso.

Foi identificado o erro TS2322 em src/lib/shop-store.tsx, linha 642: os campos name e phone são inferidos como unknown, embora a aplicação espere valores string. O Next.js compilou o código, mas interrompeu o build ao executar a verificação de tipos. Esse problema deve ser corrigido antes de considerar o frontend pronto para uma versão de produção.

8. LIMITAÇÕES CONHECIDAS

• A recuperação de senha ainda não está disponível na API.
• O resumo de pedidos do dashboard administrativo contém dados simulados.
• A validação de perfil no frontend não substitui a autorização que deve ser aplicada pela API.
• As imagens de produtos e do banner podem depender de acesso à internet.
• Os testes unitários não substituem testes de integração ou testes ponta a ponta.
• Não foram avaliados desempenho, acessibilidade, compatibilidade entre navegadores ou segurança por auditoria especializada.

9. CONCLUSÃO

O frontend implementa as principais telas da experiência de compra e possui testes unitários para funções utilitárias, transformação de dados do dashboard e operações do estado central da loja. Na execução documentada, os 22 testes passaram e o ESLint terminou sem erros.

Apesar dos resultados positivos dos testes unitários, a aplicação ainda apresenta um erro de tipos que bloqueia a verificação TypeScript e o build de produção. Assim, os resultados demonstram aprovação dos cenários automatizados cobertos, mas não justificam considerar o frontend pronto para produção. Recomenda-se corrigir o erro TS2322, repetir a verificação de tipos e o build e ampliar os testes dos fluxos integrados.

10. REFERÊNCIAS DO PROJETO

README do frontend: frontend/README.md
Documentação técnica geral: docs/documentacao-tecnica.md
Relatório de testes das aplicações: docs/relatorio-testes.md
Laudo geral de qualidade: docs/laudo-qualidade.md
