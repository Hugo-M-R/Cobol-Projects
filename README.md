# Cobol Projects

Projeto Java 21 convertido automaticamente de código COBOL legado.

## Descrição

Este projeto contém código Java 21 convertido automaticamente de programas COBOL legados.

## Funcionalidades

- Funcionalidades do programa COBOL original convertidas

## Origem COBOL

| Item | Valor |
|------|-------|
| **Arquivos COBOL convertidos** | BDS0704.cbl, SUB02.cbl, SUB01.cbl, SUB05.cbl, BDS0804.cbl, SUB04.cbl, WS81C.cbl, BDS1001.cbl, WS162E.cbl, WS193.cbl, WS81E.cbl, BDS0702.cbl, sort4f.cbl, BDS0801.cbl, WS81D.cbl, BDS0802.cbl, WS182.cbl, sort1f.cbl, MAINPGM.cbl, SUB03.cbl, EXE4.cbl, TABLE3.cbl, TABLE1.cbl, BDS1002.cbl, ODS0106.cbl, ODS000C.cbl, BDS1003.cbl, WS532.cbl, WS63.cbl, TABLE2A.cbl, BDS0803.cbl, ODS0001.cbl, FAVRPT.cbl, WS72O.cbl, WS120.cbl, WS64.cbl, sort2f.cbl, sort3f.cbl, TABLE2.cbl, prtrpt1.cbl, WS172A.cbl, WS63A.cbl, sort1t.cbl, BDS1004.cbl, CBL0106.cbl, TABLENA.cbl, TABLEWA.cbl |
| **Data da conversão** | 2026-02-11 09:09:18 |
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
mvn exec:java -Dexec.mainClass="com.converted.cobol.Bds0704"

# Ou via Java diretamente
java -cp target/classes com.converted.cobol.Bds0704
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
