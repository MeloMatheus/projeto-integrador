# Documentação técnica — Doce Miolo

**Projeto:** Doce Miolo — loja virtual de cupcakes artesanais  
**Data de atualização:** 5 de dezembro de 2026  
**Finalidade:** apresentar a arquitetura, as tecnologias, os principais fluxos e a validação do backend e do frontend para documentação acadêmica.

## 1. Objetivo do sistema

O Doce Miolo é uma aplicação web para consulta de produtos e realização de pedidos de uma loja de cupcakes. O sistema separa a interface apresentada ao cliente da API que aplica regras de negócio, controla o acesso e persiste os dados.

## 2. Arquitetura geral

```text
Navegador
   │
   ▼
Frontend Next.js (porta 3000)
   │ solicitações HTTP / JSON
   ▼
API REST Spring Boot (porta 8081)
   │ persistência via JPA
   ▼
PostgreSQL
```

O frontend também possui rotas proxy do Next.js. No ambiente descrito pelo README, elas encaminham solicitações à API hospedada. Para desenvolvimento local, o backend pode ser iniciado na porta 8081 por Docker Compose, conforme o guia do backend.

## 3. Backend

### 3.1 Tecnologias e responsabilidades

- **Java 21** e **Spring Boot 3.5.7** para implementar a API REST.
- **Spring Web** para os endpoints HTTP e serialização JSON.
- **Spring Data JPA** e **Hibernate** para acesso relacional aos dados.
- **PostgreSQL** como banco de dados da aplicação.
- **Spring Security** e tokens **JWT** para autenticação e autorização.
- **Jakarta Validation** para validar os dados recebidos nos DTOs.
- **Springdoc OpenAPI** para documentação interativa da API.

### 3.2 Organização em camadas

O código fica em `backend/srv/src/main/java/br/com/cupcake/srv` e segue uma separação por responsabilidade:

| Camada/pacote | Responsabilidade |
| --- | --- |
| `controller` | Receber requisições HTTP, validar a entrada e devolver respostas/status. |
| `request` e `response` | Definir os dados de entrada e saída da API; os DTOs de entrada aplicam validações. |
| `service` | Aplicar regras de negócio, coordenar operações e validar transições. |
| `repository` | Consultar e persistir entidades através do Spring Data JPA. |
| `model` | Representar entidades e dados do domínio. |
| `config` e componentes de segurança | Configurar a aplicação, autenticação, autorização e valores iniciais. |

### 3.3 Funcionalidades principais

- Cadastro e autenticação de usuários, com perfil de cliente ou administrador.
- Consulta e gerenciamento de produtos.
- Carrinho, endereços de entrega, pedidos e cupons.
- Atualização do status do pedido com registro de histórico.
- Tentativas de pagamento e resumo administrativo.

O registro público cria contas de cliente. A API deve autorizar operações administrativas no servidor; a verificação de perfil feita pela interface não substitui esse controle.

O pagamento é demonstrativo: não existe integração com adquirente ou cobrança real. Os pedidos podem exigir confirmação administrativa, e nenhum dado de cartão é armazenado. Os detalhes de endpoints, configuração e variáveis de ambiente estão no [README do backend](../backend/srv/README.md).

## 4. Frontend

### 4.1 Tecnologias e responsabilidades

- **Next.js 16 (App Router)** para páginas e rotas da aplicação.
- **React 19** para composição de componentes e gerenciamento de estado.
- **TypeScript** para tipagem estática.
- **Tailwind CSS** e componentes da biblioteca **shadcn/ui** para a interface.
- **Jest** e **Testing Library** para os testes unitários.

O frontend apresenta as telas de login, cadastro, catálogo, sacola, conta, pedidos e administração. O estado de interface da loja é centralizado pelo `ShopProvider`; dados persistentes da loja são armazenados no navegador, enquanto o token de autenticação fica no `sessionStorage`.

O catálogo e as operações de cliente consomem endpoints da API através de rotas proxy. O dashboard administrativo está parcialmente integrado: o frontend contém dados de pedidos simulados, embora a API possua um endpoint de resumo. A recuperação de senha também não está disponível na interface atual.

## 5. Fluxos principais

1. **Autenticação:** o frontend envia e-mail e senha à API; após autenticação, usa o token JWT nas chamadas protegidas.
2. **Catálogo e carrinho:** os produtos e preços são obtidos da API. O carrinho local é sincronizado antes da criação do pedido.
3. **Checkout:** o cliente seleciona endereço e cupom; o backend valida os dados e registra o pedido.
4. **Administração:** operações restritas, como gerenciamento de produtos/cupons e atualização de pedidos, são autorizadas pelo backend.

## 6. Testes automatizados

### 6.1 Backend

Comando, executado no diretório `backend/srv`:

```powershell
.\mvnw.cmd test
```

Os testes utilizam JUnit 5, Mockito e Spring Boot Test. A configuração de testes usa H2 em memória, sem depender de um banco PostgreSQL de produção.

| Grupo | Quantidade | Escopo |
| --- | ---: | --- |
| Testes unitários de serviços | 15 | Autenticação, usuários, produtos, carrinho, endereços, cupons, pedidos, pagamentos e dashboard. |
| Testes de configuração | 4 | Provisionamento do administrador inicial e encoder de senha. |
| Testes de integração | 6 | Autenticação e operações de comércio. |
| Teste de contexto | 1 | Inicialização do contexto da aplicação. |
| **Total** | **26** | **26 passaram; 0 falhas, 0 erros e 0 ignorados.** |

**Execução mais recente, em 5/12/2026:** `BUILD SUCCESS`, com Java 21.0.13.1. Tempo informado pelo Maven: 36,410 segundos. O JDK foi usado temporariamente para a execução e não foi instalado globalmente.

### 6.2 Frontend

Comandos principais, executados no diretório `frontend`:

```powershell
npm test
npm run lint
npx tsc --noEmit
npm run build
```

Na execução registrada, os **22 testes unitários passaram em três suítes** e o ESLint terminou sem erros. Os casos cobrem funções utilitárias, mapeamento e validação de dados administrativos, além de operações selecionadas do estado da loja com chamadas HTTP simuladas.

O `tsc --noEmit` ainda aponta `TS2322` em `src/lib/shop-store.tsx:642`: os campos `name` e `phone` são inferidos como `unknown` onde se espera `string`. O build de produção também é interrompido por essa falha de tipos. Não foi produzido relatório de cobertura.

## 7. Limitações e considerações

- A suíte automatizada não substitui testes ponta a ponta com serviços de integração.
- O backend foi testado com banco em memória; não foi realizada nesta execução uma validação de integração com PostgreSQL.
- O frontend ainda não passou na verificação de tipos nem no build de produção.
- O dashboard administrativo do frontend tem dados simulados em parte do fluxo.
- Pagamentos são demonstrativos e não representam uma transação financeira real.
- Não foram avaliados desempenho, acessibilidade, compatibilidade entre navegadores ou cobertura de código.

## 8. Conclusão

Os testes automatizados do backend foram executados com sucesso: os 26 testes existentes passaram. O frontend também passou nos testes unitários e no lint, mas a falha de tipagem impede aprovar o build de produção. Portanto, a evidência confirma a aprovação dos casos automatizados executados, mas não permite concluir que todos os fluxos integrados ou requisitos do sistema foram validados.

Para instruções operacionais, consulte os guias do [backend](../backend/srv/README.md) e do [frontend](../frontend/README.md), além do [relatório de testes](relatorio-testes.md), do [laudo de qualidade do backend](laudo-qualidade-backend.md) e do [laudo geral](laudo-qualidade.md).
