# Doce Miolo

Loja virtual de cupcakes artesanais, desenvolvida como projeto integrador de Engenharia de Software. O sistema reúne uma interface para clientes e uma API com recursos de autenticação, catálogo, pedidos e administração.

## Tecnologias

- **Frontend:** Next.js, TypeScript, Tailwind CSS e shadcn/ui.
- **Backend:** Java 21, Spring Boot, Spring Security e JWT.
- **Banco de dados:** PostgreSQL.

## Estado do projeto

O escopo e os protótipos documentam objetivos do produto, mas nem todos estão implementados. A integração de pagamentos é demonstrativa e o dashboard do frontend ainda usa dados mockados. Consulte o [estado da implementação](docs/status.md) antes de assumir que um requisito está concluído.

## Executar localmente

Consulte os guias específicos para requisitos, configuração e detalhes de segurança:

- [Backend: execução, API e testes](backend/srv/README.md)
- [Frontend: execução e validação](frontend/README.md)

Em resumo, o backend é executado a partir de `backend/srv` com Docker Compose; o frontend exige Node.js 20.9 ou superior e npm. Configure as variáveis de ambiente conforme os exemplos e não versione arquivos `.env` nem credenciais.

## Documentação

- [Índice da documentação](docs/index.md)
- [Escopo e requisitos](docs/requisitos/escopo.md)
- [Diagramas](docs/arquitetura/diagramas.md)
- [Protótipos de interface](docs/interface/prototipos.md)
- [Modelo de persistência e dicionário de dados](docs/dados/modelo-persistencia.md)
- [Estado da implementação](docs/status.md)

## Estrutura

```text
backend/srv/  API Spring Boot, configuração Docker e testes
frontend/     Aplicação Next.js
docs/         Requisitos, diagramas, protótipos e modelo de dados
```

## Contribuição e licença

Leia [CONTRIBUTING.md](CONTRIBUTING.md) antes de enviar alterações. Este repositório está licenciado sob a [MIT License](LICENSE).
