# WalletFlow Backend — versão padronizada

Esta versão organiza os nomes de pacotes, arquivos, classes, atributos e métodos seguindo convenções Java.

## Estrutura

- `controller`: endpoints HTTP
- `dto`: objetos de entrada e saída da API
- `enums`: enumerações
- `model`: entidades JPA
- `repository`: interfaces de persistência
- `service`: regras de negócio

## Importante

Esta é uma padronização estrutural, não uma versão funcional completa do backend. O `DespesaService` continua com métodos pendentes e o `DespesaController` ainda não possui endpoints.

Antes de conectar ao banco, confirme os nomes físicos das tabelas e colunas. Os mapeamentos atuais preservam os nomes de tabela encontrados nos models originais (`categorias`, `despesa`, `receita`, `usuario`) e usam as colunas de referência que já apareciam no código ou no contexto do projeto.

As entidades `Despesa` e `Receita` agora declaram relacionamentos `ManyToOne` com `Categoria` e `Usuario`, usando as colunas `categoria_id` e `usuario_id`. Confirme que essas FKs existem no PostgreSQL.

Configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` no ambiente antes de iniciar a aplicação.

## Decisões de padronização

- Pacotes em minúsculas.
- Classes em `PascalCase`.
- Métodos e atributos em `camelCase`.
- IDs como `Integer`, coerentes com os tipos `int` dos models originais e os `JpaRepository<..., Integer>`.
- Valores monetários como `BigDecimal`.
- Datas de movimentação como `LocalDate`.
- Senha removida de `UsuarioResponse` para não expor credenciais pela API.
- Removidos `unique=true` de nome, valor e data de despesas/receitas, pois isso impediria registros legítimos repetidos.
- `TipoCategoria` mapeado com `@Enumerated(EnumType.STRING)`.

## Próximos passos

1. Conferir o schema PostgreSQL e ajustar `@Table` / `@Column` / `@JoinColumn` se necessário.
2. Implementar o `DespesaService`.
3. Criar os endpoints do `DespesaController`.
4. Adicionar tratamento global de exceções e autenticação/autorização.
5. Executar os testes e validar a conexão com o banco.
