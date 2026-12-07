# Relatório de testes das aplicações

**Data da execução:** 6 de dezembro de 2026  
**Escopo:** validação automatizada do backend e do frontend no estado atual do repositório.

## Resumo

| Aplicação | Verificação | Resultado |
| --- | --- | --- |
| Backend | Testes automatizados Maven (`.\mvnw.cmd test`) | **Aprovado**: 26 testes passaram; 0 falhas, 0 erros e 0 ignorados. |
| Frontend | ESLint (`eslint .`) | **Aprovado**: execução concluída sem erros. |
| Frontend | Testes unitários e cobertura (`npm.cmd test -- --coverage`) | **Aprovado**: 22 testes em três suítes passaram; 63,09% de statements, 44,6% de branches, 68% de funções e 67,94% de linhas. |
| Frontend | TypeScript (`tsc --noEmit`) | **Reprovado**: erro de tipos em `src/lib/shop-store.tsx:642`. |
| Frontend | Build de produção (`next build`) | **Reprovado**: compilação da aplicação concluída, mas a etapa de verificação TypeScript encontrou o mesmo erro. |
| Frontend | Smoke test manual em `localhost:3000` | **Parcial**: telas públicas e redirecionamento sem sessão verificados; fluxos autenticados bloqueados. |

## Backend

O projeto contém 26 métodos `@Test`, executados em 5 de dezembro de 2026:

- 15 testes unitários em serviços de autenticação, detalhes do usuário, usuários, produtos, cupons, carrinho, endereços, dashboard, pedidos e pagamentos.
- Quatro testes unitários de configuração: provisionamento do administrador inicial e encoder de senha.
- Seis testes de integração: quatro em `AuthIntegrationTests` e dois em `CommerceIntegrationTests`.
- Um teste de carregamento do contexto em `SrvApplicationTests`.

O comando `.\mvnw.cmd test`, executado no diretório `backend/srv`, terminou com `BUILD SUCCESS`: 26 testes executados, 0 falhas, 0 erros e 0 testes ignorados. Na execução mais recente, foi usado Java 21.0.13.1 e o Maven informou duração de 36,410 segundos. O JDK foi extraído temporariamente e não foi instalado globalmente.

Para completar o endpoint local de redefinição de senha em `AuthController`, foi criado o DTO `ResetSenhaRequest` com validação de e-mail e senha. Em `AuthService`, foi corrigido o uso incorreto `toLowerEmail` para `toLowerCase` na normalização do e-mail, coberta pelos testes.

## Frontend

### ESLint

O ESLint concluiu com código de saída zero, sem apontar problemas.

### Testes unitários

A suíte foi executada com Jest (`npm.cmd test -- --coverage`): **22 testes passaram em três suítes**. Os casos cobrem funções utilitárias da loja, transformação e validação das respostas do dashboard administrativo e operações principais do `ShopProvider`, com chamadas HTTP simuladas. A cobertura global do código instrumentado foi de **63,09% de statements**, **44,6% de branches**, **68% de funções** e **67,94% de linhas**. `admin-dashboard.ts` alcançou 82,66% de statements; `shop-data.ts`, 90%; e `shop-store.tsx`, 55,87%.

### Verificação de tipos

`tsc --noEmit` encerrou com erro `TS2322` em `src/lib/shop-store.tsx:642`. O valor atribuído a `ShopUser[]` contém `name` e `phone` inferidos como `unknown`, incompatíveis com os tipos esperados. A mensagem aponta que `unknown` não pode ser atribuído a `string`.

### Build

O Next.js compilou o código, mas o build não terminou: a etapa de verificação de tipos encontrou o mesmo `TS2322`. Assim, não foi gerado um build de produção validado.

Os testes unitários não substituem a validação integrada ou ponta a ponta. Não há limite mínimo de cobertura configurado no projeto; os números acima são informativos.

### Smoke test manual no navegador

| Cenário | Resultado |
| --- | --- |
| Tela de login e controles | **Aprovado**: formulário/links renderizados; o botão de exibição alternou de “Mostrar senha” para “Ocultar senha”. O envio vazio bloqueou a submissão e focou o e-mail. |
| Cadastro sem preencher campos | **Aprovado parcialmente**: a validação nativa manteve o envio bloqueado e focou o primeiro campo obrigatório; nenhum cadastro foi enviado. |
| Recuperação de senha | **Limitação confirmada**: a tela informa que a recuperação está indisponível no momento. |
| Acesso sem sessão a `/`, `/conta`, `/admin`, `/carrinho` e `/pedidos` | **Aprovado**: as rotas redirecionaram para `/login`. |
| Login com a conta informada e fluxos autenticados | **Não executados**: a rota local `POST /api/auth/login` encaminha a requisição para o backend hospedado em `https://projeto-integrador-jqoo.onrender.com`. As credenciais não foram submetidas a esse serviço externo. |

Como o login não foi realizado, não foi possível testar catálogo autenticado, carrinho sincronizado, endereço, checkout, pedidos, perfil ou dashboard. Nenhuma compra, alteração de conta ou outro dado persistente foi criado.

## Conclusão e próximos passos

A validação geral está **incompleta**: o backend passou nos testes automatizados, mas o frontend ainda precisa corrigir a validação/inferência dos campos `name` e `phone` antes de passar na checagem de tipos e no build. Para completar o teste funcional, configure e confirme um backend local para que o login não encaminhe os dados ao serviço hospedado. Depois dessas ações, recomenda-se repetir as verificações e anexar os resultados atualizados.

O repositório já continha alterações locais em `backend/srv/src/main/java/br/com/cupcake/srv/controller/AuthController.java`, `backend/srv/src/main/java/br/com/cupcake/srv/service/AuthService.java` e `frontend/src/lib/shop-store.tsx` durante a execução. Este relatório registra o estado observado e não atribui a origem do erro TypeScript às alterações sem uma comparação com uma execução de referência.

Consulte também o [laudo de qualidade do backend](laudo-qualidade-backend.md) e o [laudo geral de qualidade](laudo-qualidade.md) para os pareceres e critérios de avaliação.
