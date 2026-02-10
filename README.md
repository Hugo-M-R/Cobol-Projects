# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Este projeto contém código Java 21 convertido automaticamente de programas COBOL legados.

## Funcionalidades

- Funcionalidades do programa COBOL original convertidas

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | SUB05.cbl, SUB04.cbl, SUB03.cbl, sort1f.cbl, BDS0804.cbl, sort4f.cbl, WS72O.cbl, MAINPGM.cbl, sort3f.cbl, WS63A.cbl, sort2f.cbl, TABLE3.cbl, sort1t.cbl, SUB01.cbl, BDS0704.cbl, WS81E.cbl, SUB02.cbl, BDS0702.cbl, WS81C.cbl, BDS0801.cbl, WS63.cbl, WS172A.cbl, WS193.cbl, BDS0803.cbl, WS120.cbl, WS532.cbl, BDS0802.cbl, WS182.cbl, WS64.cbl, TABLENA.cbl, TABLE2.cbl, TABLE2A.cbl, BDS1002.cbl, TABLE1.cbl, WS162E.cbl, EXE4.cbl, BDS1001.cbl, ODS0106.cbl, prtrpt1.cbl, BDS1004.cbl, BDS1003.cbl, FAVRPT.cbl, ODS0001.cbl, ODS000C.cbl, CBL0106.cbl, TABLEWA.cbl, WS81D.cbl |
| **Data da conversão** | 2026-02-10 10:14:29 |
| **Ferramenta** | Agente de Conversão COBOL → Java 21 |
| **Método de conversão** | Regras básicas (requer revisão) |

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
mvn exec:java -Dexec.mainClass="com.converted.cobol.Sub05"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Sub05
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
- Código gerado via regras básicas de conversão
- **Recomenda-se revisão manual do código**
- Features Java 21 aplicadas (records, pattern matching, etc.)
- BigDecimal usado para valores monetários (precisão garantida)
- Nomenclatura convertida de COBOL-STYLE para camelCase

## TODOs e Revisão Manual

Nenhum TODO encontrado. O código foi convertido completamente pela LLM.

---

*Gerado automaticamente pelo Agente de Conversão COBOL → Java 21*
