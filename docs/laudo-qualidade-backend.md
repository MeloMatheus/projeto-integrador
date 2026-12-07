LAUDO DE QUALIDADE DE SOFTWARE — BACKEND

Projeto: Doce Miolo — API REST
Data da avaliação: 5 de dezembro de 2026
Escopo: compilação e suíte automatizada do módulo backend/srv.

1. PARECER

RESULTADO: APROVADO PARA OS TESTES AUTOMATIZADOS EXECUTADOS.

O comando Maven terminou com BUILD SUCCESS. Foram executados 26 testes, todos aprovados, sem falhas, erros ou testes ignorados. Este parecer se limita à compilação e aos cenários automatizados descritos abaixo; não constitui certificação de produção nem substitui testes em ambiente de homologação.

2. AMBIENTE E PROCEDIMENTO

Java: 21.0.13.1 (Eclipse Temurin)
Framework: Spring Boot 3.5.7
Persistência de teste: H2 em memória
Comando: .\mvnw.cmd test
Diretório de execução: backend/srv
Resultado Maven: BUILD SUCCESS
Tempo informado pelo Maven: 36,410 segundos

O JDK foi baixado para uso temporário, teve seu SHA-256 conferido com os metadados oficiais e foi removido após a execução. Não houve instalação global no Windows.

3. RESULTADO POR GRUPO DE TESTES

Serviços: 15 testes — aprovados.
Configurações: 4 testes — aprovados.
Integração de autenticação e comércio: 6 testes — aprovados.
Inicialização do contexto: 1 teste — aprovado.

TOTAL: 26 testes executados; 26 aprovados; 0 falhas; 0 erros; 0 ignorados.

Os testes de serviço abrangem autenticação, detalhes do usuário, usuários, produtos, cupons, carrinho, endereços, dashboard, pedidos e pagamentos. Os testes de configuração cobrem o provisionamento do administrador inicial e o encoder de senha.

4. AVALIAÇÃO

Compilação do backend para a execução de testes
Evidência: o Maven compilou o projeto e concluiu a fase de testes.
Resultado: aprovado.

Regras de negócio cobertas pelos testes unitários
Evidência: os 15 testes de serviço passaram.
Resultado: aprovado para os casos cobertos.

Integração e contexto Spring
Evidência: seis testes de integração e um teste de contexto passaram.
Resultado: aprovado para os cenários executados.

Banco de dados de produção
Evidência: a execução utilizou H2 em memória; não validou conexão nem comportamento com PostgreSQL.
Resultado: não avaliado.

Segurança, desempenho e cobertura
Evidência: não foram executadas auditoria especializada, teste de carga ou medição de cobertura.
Resultado: não avaliado.

5. LIMITAÇÕES

• Os testes não cobrem todos os cenários possíveis, nem garantem ausência de defeitos fora dos caminhos exercitados.
• O uso de H2 não substitui testes de integração com a versão e configuração reais do PostgreSQL.
• O fluxo de pagamento é demonstrativo e não foi validado contra um provedor financeiro.
• Não foram avaliados testes ponta a ponta, desempenho, acessibilidade, segurança especializada ou cobertura de código.

6. CONCLUSÃO E RECOMENDAÇÕES

O backend está aprovado quanto à compilação e aos 26 testes executados nesta avaliação. Para uma conclusão de qualidade mais abrangente, recomenda-se executar a suíte em CI após alterações, validar os repositórios com PostgreSQL de teste, ampliar os cenários de API e gerar cobertura se houver critério quantitativo definido pelo curso.

DOCUMENTOS RELACIONADOS

Relatório de testes das aplicações
Documentação técnica
Laudo geral de qualidade
