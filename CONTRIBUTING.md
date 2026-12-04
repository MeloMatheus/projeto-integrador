# Contribuindo

Obrigado por considerar uma contribuição para o Doce Miolo.

## Antes de enviar uma alteração

1. Verifique se a mudança está alinhada ao escopo descrito em [`docs/requisitos/escopo.md`](docs/requisitos/escopo.md) e ao estado atual em [`docs/status.md`](docs/status.md).
2. Faça alterações pequenas e focadas, mantendo a organização e os padrões já usados no backend ou frontend.
3. Atualize a documentação relacionada quando o comportamento, a configuração ou os requisitos mudarem.
4. Execute as verificações pertinentes:
   - Backend: `.\mvnw.cmd test` em `backend/srv`.
   - Frontend: `npm run lint`, `npx tsc --noEmit` e `npm run build` em `frontend`.
5. Não inclua credenciais, arquivos `.env`, dependências instaladas ou saídas de build.

Descreva no pull request o objetivo da mudança, como foi validada e quaisquer limitações conhecidas.
