# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Este projeto contém código Java 21 convertido automaticamente de programas COBOL legados.

## Funcionalidades

- Funcionalidades do programa COBOL original convertidas

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | SUB01.cbl, SUB05.cbl, SUB03.cbl, MAINPGM.cbl, BDS0804.cbl, WS63A.cbl, TABLENA.cbl, sort1f.cbl, WS193.cbl, sort1t.cbl, sort3f.cbl, BDS0704.cbl, BDS0702.cbl, TABLE3.cbl, WS81D.cbl, SUB02.cbl, TABLE1.cbl, WS532.cbl, BDS0801.cbl, WS63.cbl, ODS0001.cbl, BDS0802.cbl, SUB04.cbl, BDS1003.cbl, WS64.cbl, ODS0106.cbl, WS72O.cbl, EXE4.cbl, WS182.cbl, WS120.cbl, FAVRPT.cbl, TABLE2A.cbl, TABLE2.cbl, BDS1001.cbl, sort2f.cbl, BDS1002.cbl, BDS0803.cbl, WS81E.cbl, WS162E.cbl, CBL0106.cbl, BDS1004.cbl, sort4f.cbl, ODS000C.cbl, WS81C.cbl, WS172A.cbl, prtrpt1.cbl, TABLEWA.cbl |
| **Data da conversão** | 2026-02-20 11:31:35 |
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
mvn exec:java -Dexec.mainClass="com.converted.cobol.Sub01"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Sub01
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
