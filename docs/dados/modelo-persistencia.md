## Modelo de persistência

![Modelo conceitual de persistência](<../assets/data/mapa conceitual persistencia.svg>)

<br/>
<br/>

### Projeto lógico normalizado

![Projeto lógico normalizado](<../assets/data/projeto logico normalizado.svg>)

## Dicionário de dados

O dicionário resume tipos e restrições do esquema PostgreSQL em `backend/srv/src/main/resources/db/schema.sql`. Consulte o esquema para a definição completa e atualizada.

### Tabelas de domínio e usuários

| Tabela | Campo | Tipo | Restrição / finalidade |
| --- | --- | --- | --- |
| `perfil` | `id_perfil` | UUID | PK, UUID |
| `perfil` | `nome` | VARCHAR(30) | Obrigatório, único |
| `perfil` | `descricao` | VARCHAR(150) | Descrição do perfil |
| `usuario` | `id_usuario` | UUID | PK, UUID |
| `usuario` | `id_perfil` | UUID | FK → `perfil` |
| `usuario` | `nome` | VARCHAR(120) | Nome do usuário |
| `usuario` | `email` | VARCHAR(180) | Obrigatório, único |
| `usuario` | `senha_hash` | VARCHAR(255) | Hash seguro da senha |
| `usuario` | `telefone` | VARCHAR(25) | Opcional |
| `usuario` | `ativo` | BOOLEAN | Ativo por padrão |
| `usuario` | `criado_em` | TIMESTAMP | Data de criação |
| `usuario` | `atualizado_em` | TIMESTAMP | Atualização automática |
| `endereco` | `id_endereco` | UUID | PK, UUID |
| `endereco` | `id_usuario` | UUID | FK → `usuario` |
| `endereco` | `identificacao` | VARCHAR(50) | Ex.: Casa, Trabalho |
| `endereco` | `destinatario` | VARCHAR(120) | Nome do destinatário |
| `endereco` | `cep` | VARCHAR(10) | CEP do endereço |
| `endereco` | `logradouro` | VARCHAR(150) | Rua, avenida etc. |
| `endereco` | `numero` | VARCHAR(20) | Número do imóvel |
| `endereco` | `complemento` | VARCHAR(100) | Opcional |
| `endereco` | `bairro` | VARCHAR(100) | Bairro |
| `endereco` | `cidade` | VARCHAR(100) | Cidade |
| `endereco` | `uf` | CHAR(2) | Unidade federativa |
| `endereco` | `referencia` | VARCHAR(200) | Ponto de referência |
| `endereco` | `principal` | BOOLEAN | Indica endereço preferencial |
| `endereco` | `criado_em` | TIMESTAMP | Data de cadastro |

### Produtos e carrinho

| Tabela | Campo | Tipo | Restrição / finalidade |
| --- | --- | --- | --- |
| `produto` | `id_produto` | UUID | PK, UUID |
| `produto` | `nome` | VARCHAR(120) | Nome comercial |
| `produto` | `descricao` | TEXT | Descrição do cupcake |
| `produto` | `imagem_url` | VARCHAR(500) | Caminho ou URL da imagem |
| `produto` | `preco` | NUMERIC(10,2) | Não negativo |
| `produto` | `disponivel` | BOOLEAN | Disponibilidade para compra |
| `produto` | `criado_em` | TIMESTAMP | Data de criação |
| `produto` | `atualizado_em` | TIMESTAMP | Atualização automática |
| `carrinho` | `id_carrinho` | UUID | PK, UUID |
| `carrinho` | `id_usuario` | UUID | FK → `usuario` |
| `carrinho` | `status` | VARCHAR(20) | ATIVO, FINALIZADO ou ABANDONADO |
| `carrinho` | `criado_em` | TIMESTAMP | Criação do carrinho |
| `carrinho` | `atualizado_em` | TIMESTAMP | Última atualização |
| `item_carrinho` | `id_item_carrinho` | UUID | PK, UUID |
| `item_carrinho` | `id_carrinho` | UUID | FK → `carrinho` |
| `item_carrinho` | `id_produto` | UUID | FK → `produto` |
| `item_carrinho` | `quantidade` | BIGINT | De 1 a 4.294.967.295 |
| `item_carrinho` | `preco_unitario` | NUMERIC(10,2) | Preço registrado no carrinho |

A restrição `UNIQUE (id_carrinho, id_produto)` impede que o mesmo produto apareça em várias linhas do mesmo carrinho. A alteração de quantidade deve atualizar a linha existente.

### Pedidos e itens

| Tabela | Campo | Tipo | Restrição / finalidade |
| --- | --- | --- | --- |
| `status_pedido` | `id_status_pedido` | UUID | PK, UUID |
| `status_pedido` | `nome` | VARCHAR(30) | Único; identifica a etapa |
| `status_pedido` | `descricao` | VARCHAR(150) | Descrição da etapa |
| `status_pedido` | `ordem` | SMALLINT | Ordem de exibição; limitado de 0 a 255 |
| `pedido` | `id_pedido` | UUID | PK, UUID |
| `pedido` | `numero_pedido` | VARCHAR(30) | Identificador público único |
| `pedido` | `id_usuario` | UUID | FK → `usuario` |
| `pedido` | `id_status_pedido` | UUID | FK → `status_pedido` |
| `pedido` | `data_pedido` | TIMESTAMP | Data e hora do registro |
| `pedido` | `subtotal` | NUMERIC(10,2) | Valor dos itens antes do desconto e frete |
| `pedido` | `valor_desconto` | NUMERIC(10,2) | Desconto total aplicado |
| `pedido` | `valor_frete` | NUMERIC(10,2) | Custo da entrega |
| `pedido` | `valor_total` | NUMERIC(10,2) | Total final registrado |
| `pedido` | Campos `*_entrega` | VARCHAR / CHAR | Cópia do endereço na compra |
| `item_pedido` | `id_item_pedido` | UUID | PK, UUID |
| `item_pedido` | `id_pedido` | UUID | FK → `pedido` |
| `item_pedido` | `id_produto` | UUID | FK → `produto` |
| `item_pedido` | `nome_produto_snapshot` | VARCHAR(120) | Nome na data da compra |
| `item_pedido` | `quantidade` | BIGINT | De 1 a 4.294.967.295 |
| `item_pedido` | `preco_unitario` | NUMERIC(10,2) | Preço histórico |
| `item_pedido` | `subtotal` | NUMERIC(12,2) | Coluna calculada: quantidade × preço |

Os campos de endereço do pedido são deliberadamente armazenados como cópia histórica. Assim, uma alteração futura no endereço cadastrado pelo cliente não modifica os dados de uma entrega anterior.

### Pagamentos e histórico

| Tabela | Campo | Tipo | Restrição / finalidade |
| --- | --- | --- | --- |
| `status_pagamento` | `id_status_pagamento` | UUID | PK, UUID |
| `status_pagamento` | `nome` | VARCHAR(30) | Único |
| `status_pagamento` | `descricao` | VARCHAR(150) | Descrição do estado |
| `pagamento` | `id_pagamento` | UUID | PK, UUID |
| `pagamento` | `id_pedido` | UUID | FK → `pedido` |
| `pagamento` | `id_status_pagamento` | UUID | FK → `status_pagamento` |
| `pagamento` | `metodo` | VARCHAR(40) | Modalidade de pagamento |
| `pagamento` | `valor` | NUMERIC(10,2) | Valor da tentativa ou transação |
| `pagamento` | `transacao_externa` | VARCHAR(150) | Referência do provedor |
| `pagamento` | `chave_idempotencia` | VARCHAR(100) | Única por operação |
| `pagamento` | `data_criacao` | TIMESTAMP | Registro da tentativa |
| `pagamento` | `data_confirmacao` | TIMESTAMP | Confirmação efetiva |
| `pagamento` | `atualizado_em` | TIMESTAMP | Última atualização |
| `historico_status_pedido` | `id_historico` | UUID | PK, UUID |
| `historico_status_pedido` | `id_pedido` | UUID | FK → `pedido` |
| `historico_status_pedido` | `id_status_pedido` | UUID | FK → `status_pedido` |
| `historico_status_pedido` | `id_usuario_responsavel` | UUID | FK → `usuario`, opcional |
| `historico_status_pedido` | `data_alteracao` | TIMESTAMP | Momento da alteração |
| `historico_status_pedido` | `observacao` | VARCHAR(500) | Justificativa ou detalhe |

### Cupons e auditoria

| Tabela | Campo | Tipo | Restrição / finalidade |
| --- | --- | --- | --- |
| `tipo_desconto` | `id_tipo_desconto` | UUID | PK, UUID |
| `tipo_desconto` | `nome` | VARCHAR(20) | PERCENTUAL ou VALOR\_FIXO |
| `tipo_desconto` | `descricao` | VARCHAR(100) | Descrição |
| `cupom` | `id_cupom` | UUID | PK, UUID |
| `cupom` | `id_tipo_desconto` | UUID | FK → `tipo_desconto` |
| `cupom` | `codigo` | VARCHAR(50) | Único |
| `cupom` | `descricao` | VARCHAR(255) | Finalidade promocional |
| `cupom` | `valor_desconto` | NUMERIC(10,2) | Percentual ou valor fixo |
| `cupom` | `data_inicio` | TIMESTAMP | Início da validade |
| `cupom` | `data_fim` | TIMESTAMP | Fim da validade |
| `cupom` | `limite_utilizacoes` | BIGINT | Limite global; de 1 a 4.294.967.295; nulo significa sem limite |
| `cupom` | `valor_minimo_pedido` | NUMERIC(10,2) | Valor mínimo elegível |
| `cupom` | `ativo` | BOOLEAN | Ativação administrativa |
| `cupom` | `criado_em` | TIMESTAMP | Criação |
| `cupom` | `atualizado_em` | TIMESTAMP | Atualização automática |
| `uso_cupom` | `id_uso_cupom` | UUID | PK, UUID |
| `uso_cupom` | `id_cupom` | UUID | FK → `cupom` |
| `uso_cupom` | `id_pedido` | UUID | FK → `pedido`, único |
| `uso_cupom` | `id_usuario` | UUID | FK → `usuario` |
| `uso_cupom` | `data_utilizacao` | TIMESTAMP | Momento da aplicação |
| `uso_cupom` | `valor_desconto_aplicado` | NUMERIC(10,2) | Desconto histórico |
| `auditoria` | `id_auditoria` | UUID | PK, UUID |
| `auditoria` | `id_usuario` | UUID | FK → `usuario`, opcional |
| `auditoria` | `entidade` | VARCHAR(80) | Entidade afetada |
| `auditoria` | `id_registro` | VARCHAR(80) | Identificador do registro afetado |
| `auditoria` | `operacao` | VARCHAR(20) | INSERT, UPDATE, DELETE ou STATUS |
| `auditoria` | `detalhes` | JSONB | Dados relevantes da operação |
| `auditoria` | `data_evento` | TIMESTAMP | Data e hora do evento |
