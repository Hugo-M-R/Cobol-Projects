# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Este programa atua como um subprograma que modifica um valor

## Funcionalidades

- Processamento de tabelas/arrays de dados

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | SUB04.cbl, SUB03.cbl, SUB05.cbl, sort1f.cbl, BDS0804.cbl, SUB01.cbl, SUB02.cbl, sort2f.cbl, MAINPGM.cbl, sort1t.cbl, sort3f.cbl, WS532.cbl, BDS0702.cbl, WS63.cbl, WS81E.cbl, sort4f.cbl, BDS0704.cbl, TABLE3.cbl, WS72O.cbl, WS64.cbl, WS162E.cbl, TABLE2A.cbl, WS172A.cbl, WS120.cbl, WS81C.cbl, BDS0803.cbl, WS63A.cbl, BDS0802.cbl, TABLE2.cbl, BDS0801.cbl, EXE4.cbl, WS81D.cbl, ODS000C.cbl, BDS1002.cbl, TABLENA.cbl, TABLEWA.cbl, TABLE1.cbl, ODS0001.cbl, WS182.cbl, FAVRPT.cbl, BDS1004.cbl, WS193.cbl, BDS1003.cbl, prtrpt1.cbl, CBL0106.cbl, BDS1001.cbl, ODS0106.cbl |
| **Data da conversão** | 2026-01-30 08:49:30 |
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
