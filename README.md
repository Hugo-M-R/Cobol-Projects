# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Serviço de aplicação principal que orquestra a execução da lógica

## Funcionalidades

- Processamento de tabelas/arrays de dados
- Processamento em lote de registros

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | SUB04.cbl, SUB05.cbl, SUB03.cbl, sort1t.cbl, BDS0804.cbl, sort1f.cbl, sort2f.cbl, SUB02.cbl, BDS0704.cbl, WS532.cbl, sort3f.cbl, BDS0702.cbl, sort4f.cbl, SUB01.cbl, MAINPGM.cbl, TABLE2A.cbl, WS81C.cbl, WS193.cbl, WS172A.cbl, TABLE3.cbl, WS72O.cbl, WS120.cbl, WS81E.cbl, WS81D.cbl, WS63.cbl, WS182.cbl, WS63A.cbl, WS64.cbl, BDS0803.cbl, TABLENA.cbl, WS162E.cbl, TABLEWA.cbl, TABLE2.cbl, BDS0801.cbl, BDS0802.cbl, EXE4.cbl, TABLE1.cbl, BDS1002.cbl, FAVRPT.cbl, BDS1001.cbl, CBL0106.cbl, ODS000C.cbl, BDS1003.cbl, ODS0001.cbl, BDS1004.cbl, ODS0106.cbl, prtrpt1.cbl |
| **Data da conversão** | 2026-02-10 08:59:04 |
| **Ferramenta** | Agente de Conversão COBOL → Java 21 |
| **Método de conversão** | LLM (Gemini/GPT - código completo) |

## Como Executar

### Pré-requisitos

- Java 21 ou superior
- Maven 3.8 ou superior

### Compilação

```bash
mvn clean compile
```

### Execução

```bash
# Via Maven
mvn exec:java -Dexec.mainClass="com.converted.cobol.Sub04"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Sub04
```



## Estrutura do Projeto

```
cobol-projects/
├── pom.xml                    # Configuração Maven
├── README.md                  # Este arquivo
├── conversion-report.json     # Relatório de conversão
└── src/
    └── main/
        └── java/
            └── com/converted/cobol/
                └── *.java     # Classes Java geradas
```



## Notas de Conversão

- Conversão automática via Agente de Conversão COBOL → Java 21
- Código gerado via LLM (Gemini/GPT) para máxima qualidade
- Estrutura do programa COBOL preservada fielmente
- Features Java 21 aplicadas (records, pattern matching, etc.)
- BigDecimal usado para valores monetários (precisão garantida)
- Nomenclatura convertida de COBOL-STYLE para camelCase

## TODOs e Revisão Manual

Nenhum TODO encontrado. O código foi convertido completamente pela LLM.

---

*Gerado automaticamente pelo Agente de Conversão COBOL → Java 21*
