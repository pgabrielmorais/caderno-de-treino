# Base de dados

| Arquivo | Conteúdo |
|---|---|
| [schema.sql](schema.sql) | Criação de todas as 15 tabelas planejadas (PostgreSQL 15+) |
| [seed_exercicios.sql](seed_exercicios.sql) | Catálogo inicial com 31 exercícios e seus grupos musculares |

```powershell
psql -h localhost -U myuser -d meu_banco_de_estudo -f database/schema.sql
```

```powershell
psql -h localhost -U myuser -d meu_banco_de_estudo -f database/seed_exercicios.sql
```

Use um banco separado do `mydatabase` do `compose.yaml`, que é o banco gerenciado pelo Flyway.

## Este script x Flyway

- **`database/schema.sql`** é o modelo completo: serve de referência e para criar um banco avulso.
- **`src/main/resources/db/migration`** é o que a API realmente executa. As migrations são criadas
  módulo a módulo, copiando a seção correspondente do `schema.sql`:

| Migration | Seção do schema | Situação |
|---|---|---|
| `V1__usuario_e_auth.sql` | Identidade | criada |
| `V2__exercicio.sql` + `V3__seed_exercicios.sql` | Exercícios | criada |
| `V4__plano.sql` | Planejamento | criada |
| `V5__sessao.sql` | Execução | criada |
| `V6__versao_e_sincronizacao.sql` | Coluna `versao` (optimistic locking) + `registro_excluido` (sync) | criada |
| `V7__progressao_estatistica.sql` | Progressão, Estatísticas | criada |
| `V8__corpo.sql` | Corpo (medidas e fotos) | criada |
| `V9__notificacao.sql` | Notificações (dispositivos, lembretes, preferências) | criada |
| `V10__redefinicao_senha.sql` | Identidade (esqueci a senha) | criada |

Depois que uma migration roda em produção, ela nunca é editada: qualquer mudança vira uma migration nova
(`V11__...`). Não rode o `schema.sql` num banco que o Flyway já gerencia.

## Decisões de modelagem

**Planejado separado do executado.** `plano_treino → divisao_treino → exercicio_prescrito` guarda o que
você *pretende* fazer. `sessao_treino → serie_executada` guarda o que você *fez*. É comparando os dois que
saem a sugestão de carga, os recordes e o histórico. Por isso a sessão:

- guarda uma cópia do nome da divisão;
- mantém o vínculo com o plano por `ON DELETE SET NULL`.

Assim, apagar ou editar um plano não destrói o histórico.

**UUID gerado pela aplicação.** O app cria sessões e séries offline com o próprio id. Na sincronização, a
API reconhece o id e não duplica o registro.

**Enums como `VARCHAR` + `CHECK`.** Funcionam direto com `@Enumerated(EnumType.STRING)` do JPA. Para
acrescentar um valor novo (ex.: um equipamento), basta trocar o `CHECK`, sem precisar de `ALTER TYPE`.

**Cargas sempre em kg, com `NUMERIC(6,2)`.** `NUMERIC` não tem erro de arredondamento como o `double`. A
conversão para libras acontece só na exibição, conforme `usuario.unidade_peso`.

**Grupos musculares numa tabela própria.** Um supino conta para peito (principal) e também para tríceps e
ombro (secundários). É isso que permite calcular o volume semanal por músculo.

**Estatísticas calculadas, não armazenadas.** Volume, frequência e evolução saem de consultas sobre
`serie_executada`, com índice em `(exercicio_id, concluida_em)`. Só o que precisa ser instantâneo é
gravado:

- `recorde_pessoal`, para avisar "novo PR!" na hora;
- `sugestao_carga`, para mostrar a carga ao abrir o treino.

**Regras garantidas pelo próprio banco**, mesmo que haja um bug na API:

- no máximo um plano ativo por usuário (índice único parcial `WHERE ativo`);
- no máximo um treino em andamento por usuário (`WHERE fim IS NULL`);
- faixas válidas para reps, RIR, descanso e peso (`CHECK`);
- ordem dos exercícios única, mas reordenável na mesma transação (`UNIQUE ... DEFERRABLE`).

**Exclusão.**
- Apagar o usuário apaga tudo dele (`ON DELETE CASCADE`), o que atende pedidos de exclusão de conta (LGPD).
  As fotos no S3 precisam ser removidas pela aplicação, pois o banco guarda só a chave do arquivo.
- Exercícios já usados em séries não podem ser apagados: são desativados (`ativo = false`).

## Diagrama

O diagrama simplificado está em [docs/img/04-modelo-dados.svg](../docs/img/04-modelo-dados.svg). As tabelas
`exercicio_grupo_muscular`, `sugestao_carga`, `foto_progresso`, `dispositivo_push` e `lembrete`
detalham esse modelo.
