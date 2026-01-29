# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Description: Program to use COBOL's internal sort facility to sort and process datasets.

## Funcionalidades

- Leitura de arquivos de entrada
- Geração de relatório/arquivo de saída
- Cálculos com precisão decimal (monetários)
- Formatação de valores monetários e numéricos
- Processamento de tabelas/arrays de dados
- Processamento em lote de registros

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | sort1f.cbl, SUB04.cbl, SUB03.cbl, SUB05.cbl, BDS0804.cbl, BDS0702.cbl, sort1t.cbl, SUB02.cbl, WS63.cbl, WS532.cbl, BDS0704.cbl, MAINPGM.cbl, sort3f.cbl, WS64.cbl, WS182.cbl, WS120.cbl, SUB01.cbl, WS81C.cbl, sort4f.cbl, TABLE2A.cbl, WS81E.cbl, WS63A.cbl, WS172A.cbl, WS72O.cbl, WS162E.cbl, EXE4.cbl, TABLE2.cbl, BDS0802.cbl, TABLE1.cbl, BDS0801.cbl, BDS0803.cbl, FAVRPT.cbl, BDS1003.cbl, ODS000C.cbl, sort2f.cbl, BDS1002.cbl, TABLE3.cbl, TABLENA.cbl, BDS1001.cbl, BDS1004.cbl, TABLEWA.cbl, WS193.cbl, ODS0001.cbl, ODS0106.cbl, CBL0106.cbl, prtrpt1.cbl, WS81D.cbl |
| **Data da conversão** | 2026-01-29 12:39:04 |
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
mvn exec:java -Dexec.mainClass="com.converted.cobol.Sort1f"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Sort1f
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
