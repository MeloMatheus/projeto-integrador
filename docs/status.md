# Estado da implementação

Este resumo separa o escopo originalmente documentado do comportamento descrito nos guias de execução. Requisitos e protótipos representam objetivos de produto, não uma garantia de que todas as telas ou integrações já estejam prontas.

| Área | Estado | Observações |
| --- | --- | --- |
| Autenticação e perfis | Implementado no backend | O cadastro público cria clientes; ações administrativas exigem autorização no servidor. |
| Catálogo, carrinho, endereços e pedidos | Implementado no fluxo descrito | Consulte o [guia do backend](../backend/srv/README.md) e o [guia do frontend](../frontend/README.md) para limites e detalhes de execução. |
| Cupons | Implementado no backend | Cadastro e gerenciamento são administrativos; validação e cálculo do desconto ocorrem no servidor. |
| Pagamentos | Demonstrativo, sem provedor externo | A API registra tentativas; a confirmação descrita é administrativa. Não há cobrança real nem armazenamento de dados de cartão. |
| Dashboard administrativo | Parcial | A API possui resumo administrativo, mas o serviço do frontend ainda usa pedidos mockados. |
| Relatórios e gráficos dos protótipos | Planejado ou sujeito a validação | Compare o [escopo](requisitos/escopo.md) e os [protótipos](interface/prototipos.md) com a implementação antes de considerar esses critérios concluídos. |

Atualize esta tabela quando o comportamento mudar, incluindo links para os guias ou evidências relevantes. Para detalhes operacionais, consulte também os READMEs do [backend](../backend/srv/README.md) e do [frontend](../frontend/README.md).
