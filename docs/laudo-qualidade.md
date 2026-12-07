# Laudo de qualidade de software

**Projeto:** Doce Miolo  
**Data:** 6 de dezembro de 2026  
**Base da avaliação:** validações executadas no ambiente de desenvolvimento e documentação técnica disponível no repositório.

## Parecer

**Resultado: NÃO APROVADO PARA LIBERAÇÃO.**

O frontend apresenta uma falha verificável de tipagem que impede a conclusão do build de produção. A suíte automatizada do backend passou, mas a validação integrada permanece incompleta e os fluxos autenticados não foram testados ponta a ponta.

Este parecer é limitado às verificações descritas neste documento e no [relatório de testes](relatorio-testes.md). Não representa certificação independente nem substitui testes funcionais executados em ambiente de homologação.

## Avaliação por critério

| Critério | Evidência | Avaliação |
| --- | --- | --- |
| Qualidade estática do frontend | ESLint terminou sem erros. | **Aprovado** |
| Segurança de tipos do frontend | `tsc --noEmit` encontrou `TS2322` em `frontend/src/lib/shop-store.tsx:642`: campos inferidos como `unknown` são incompatíveis com o tipo esperado. | **Reprovado** |
| Build de produção do frontend | O código compilou, mas o build foi interrompido na verificação TypeScript pelo mesmo erro. | **Reprovado** |
| Testes do backend | Execução registrada em 5 de dezembro: `.\mvnw.cmd test`, 26 testes passaram; 0 falhas, 0 erros e 0 ignorados, com Java 21.0.13.1. | **Aprovado para os casos cobertos** |
| Testes automatizados do frontend | `npm.cmd test -- --coverage`: três suítes Jest, 22 testes passaram. | **Aprovado para os casos cobertos** |
| Interface e navegação sem autenticação | Smoke test em `localhost:3000`: login/cadastro/recuperação renderizados e rotas protegidas amostradas redirecionam ao login. | **Parcialmente aprovado** |
| Cobertura de código do frontend | Jest: 63,09% de statements, 44,6% de branches, 68% de funções e 67,94% de linhas. | **Parcial** |
| Comportamento funcional ponta a ponta | Não foi possível autenticar ou testar as jornadas de cliente/administrador. O proxy de login local encaminha para um backend hospedado; as credenciais fornecidas não foram enviadas. | **Não avaliado** |

## Observações de escopo

- A suíte backend foi executada com sucesso. São 15 testes unitários de serviços, quatro de configuração, seis de integração e um teste de inicialização do contexto.
- O backend foi testado com H2 em memória; não foi feita nesta execução validação de integração com PostgreSQL.
- Os testes frontend cobrem helpers da loja, transformação/validação do dashboard e operações selecionadas do `ShopProvider`; eles não constituem validação ponta a ponta. A cobertura foi medida com `npm.cmd test -- --coverage`: 63,09% de statements, 44,6% de branches, 68% de funções e 67,94% de linhas no conjunto instrumentado. `shop-store.tsx` teve 55,87% de statements e 37,53% de branches; não há limite mínimo de cobertura configurado.
- O DTO `ResetSenhaRequest`, necessário ao endpoint local de redefinição de senha em `AuthController`, foi incluído com validação de entrada.
- A validação no navegador confirmou que a recuperação de senha informa estar indisponível. O cadastro foi testado apenas com campos vazios para verificar a validação obrigatória; nenhum dado foi submetido.
- O smoke test sem sessão não valida a autorização dos endpoints no servidor nem substitui um teste ponta a ponta autenticado.
- A documentação do projeto identifica pagamentos como demonstrativos e o dashboard administrativo do frontend como parcial, com dados mockados. Esses limites funcionais devem ser considerados ao comparar o produto com os requisitos.
- Não foram avaliados desempenho, acessibilidade, compatibilidade entre navegadores ou segurança por meio de auditoria especializada.
- O erro de tipos ocorreu em um arquivo que já continha alterações locais durante a execução. Sem uma execução de referência anterior, não é possível determinar quando ou por qual alteração o problema foi introduzido.

## Condições para nova aprovação

1. Corrigir a validação ou tipagem que deixa `name`/`phone` como `unknown` em `frontend/src/lib/shop-store.tsx:642`.
2. Executar novamente `tsc --noEmit` e `next build`, confirmando conclusão sem erros.
3. Reexecutar a suíte backend em CI e após alterações futuras, mantendo os 26 testes aprovados.
4. Apontar o frontend para um backend local/de teste confirmado e executar os fluxos funcionais integrados de cadastro/login, catálogo, carrinho, endereço, checkout e pedidos, sem usar dados de produção.
5. Se o processo de entrega exigir rastreabilidade quantitativa, comparar a cobertura medida com o critério de aceite do projeto e ampliar os testes conforme necessário.

Após cumprir os itens aplicáveis e repetir as verificações, este laudo deve ser atualizado com as novas evidências e um novo parecer.
