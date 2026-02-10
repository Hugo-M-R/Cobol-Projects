# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Representa os parâmetros passados para o subprograma SUB03,

## Funcionalidades

- Processamento de tabelas/arrays de dados
- Processamento em lote de registros

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | SUB03.cbl, SUB05.cbl, sort1f.cbl, MAINPGM.cbl, BDS0804.cbl, SUB04.cbl, sort4f.cbl, WS532.cbl, BDS0704.cbl, WS72O.cbl, WS63A.cbl, sort3f.cbl, WS63.cbl, SUB02.cbl, WS64.cbl, sort1t.cbl, sort2f.cbl, WS81C.cbl, BDS0802.cbl, BDS0801.cbl, WS172A.cbl, WS120.cbl, SUB01.cbl, TABLEWA.cbl, WS162E.cbl, BDS0702.cbl, BDS0803.cbl, BDS1002.cbl, TABLENA.cbl, WS182.cbl, TABLE3.cbl, WS81D.cbl, TABLE2A.cbl, WS193.cbl, TABLE1.cbl, WS81E.cbl, BDS1001.cbl, FAVRPT.cbl, ODS0106.cbl, ODS000C.cbl, ODS0001.cbl, BDS1003.cbl, BDS1004.cbl, CBL0106.cbl, EXE4.cbl, prtrpt1.cbl, TABLE2.cbl |
| **Data da conversão** | 2026-02-10 09:28:08 |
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
mvn exec:java -Dexec.mainClass="com.converted.cobol.Sub03"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Sub03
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
