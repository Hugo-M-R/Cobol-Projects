package com.converted.cobol.mainframe.zos.ecbap;

import java.util.Arrays;

/**
 * Classe convertida do programa COBOL: TABLE2A
 * 
 * Arquivo original: TABLE2A.cbl
 * 
 * ⚠️ Conversão via regras - revisar manualmente
 *
 * @generated Conversão automática COBOL → Java 21
 * @since 2026-02-11
 */
public class Table2a {

    // ========== Campos ==========

    /** Origem COBOL: WS-Function-Storage */
    private Object wsFunctionStorage;
    /** Origem COBOL: Max-Salary
    PIC: 999999 */
    private int maxSalary;
    /** Origem COBOL: I-Ord-Max
    PIC: 999999 */
    private int iOrdMax;
    /** Origem COBOL: Avg-Salary
    PIC: 999999 */
    private int avgSalary;
    /** Origem COBOL: Salary-Range
    PIC: 999999 */
    private int salaryRange;
    /** Origem COBOL: Total-Payroll
    PIC: 999999 */
    private int totalPayroll;
    /** Origem COBOL: WS-3D-HOLD */
    private Object ws3dHold;
    /** Origem COBOL: WS-HOLD-3D-1 */
    private Object wsHold3d1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler1;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler6;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler7;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler8;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler9;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler10;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler11;
    /** Origem COBOL: WS-HOLD-3D-2 */
    private Object wsHold3d2;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler12;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler13;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler14;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler15;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler16;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler17;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler18;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler19;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler20;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler21;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler22;
    /** Origem COBOL: WS-HOLD-3D-3 */
    private Object wsHold3d3;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler23;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler24;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler25;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler26;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler27;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler28;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler29;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler30;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler31;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler32;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler33;
    /** Origem COBOL: WS-HOLD-3D-4 */
    private Object wsHold3d4;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler34;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler35;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler36;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler37;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler38;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler39;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler40;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler41;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler42;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler43;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler44;
    /** Origem COBOL: WS-HOLD-3D-5 */
    private Object wsHold3d5;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler45;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler46;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler47;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler48;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler49;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler50;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler51;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler52;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler53;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(5) */
    private String filler54;
    /** Origem COBOL: FILLER
    FILLER - usado para espaçamento/formatação
    PIC: X(25) */
    private String filler55;
    /** Origem COBOL: WS-3D-Index-Table-Storage */
    private Object ws3dIndexTableStorage;
    /** Origem COBOL: WS-3D-Table-Setup */
    private Object ws3dTableSetup;
    /** Origem COBOL: WS-3D-Table
    OCCURS 5 TIMES
    INDEXED BY WS-3D1-IDX */
    private Object[] ws3dTable;
    /** Origem COBOL: WS-3D-A
    PIC: X(05) */
    private String ws3dA;
    /** Origem COBOL: WS-3D-L2
    OCCURS 5 TIMES
    INDEXED BY WS-3D2-IDX */
    private Object[] ws3dL2;
    /** Origem COBOL: WS-3D-L2-B
    PIC: X(05) */
    private String ws3dL2B;
    /** Origem COBOL: WS-3D-L3
    OCCURS 5 TIMES
    INDEXED BY WS-3D3-IDX */
    private Object[] ws3dL3;
    /** Origem COBOL: WS-3D-L3-C
    PIC: 9(05) */
    private int ws3dL3C;
    /** Origem COBOL: WS-Company-Storage */
    private Object wsCompanyStorage;
    /** Origem COBOL: WS-Region-Total
    PIC: 9(8) */
    private int wsRegionTotal;
    /** Origem COBOL: WS-Division-Total
    PIC: 9(8) */
    private int wsDivisionTotal;
    /** Origem COBOL: WS-Company-Total
    PIC: 9(8) */
    private int wsCompanyTotal;

    // ========== Construtor ==========

    public Table2a() {
        // Inicialização padrão
        this.filler1 = "3D-A1";
        this.filler2 = "A1LB1";
        this.filler4 = "A1LB2";
        this.filler6 = "A1LB3";
        this.filler8 = "A1LB4";
        this.filler10 = "A1LB5";
        this.filler12 = "3D-A2";
        this.filler13 = "A2LB1";
        this.filler15 = "A2LB2";
        this.filler17 = "A2LB3";
        this.filler19 = "A2LB4";
        this.filler21 = "A2LB5";
        this.filler23 = "3D-A3";
        this.filler24 = "A3LB1";
        this.filler26 = "A3LB2";
        this.filler28 = "A3LB3";
        this.filler30 = "A3LB4";
        this.filler32 = "A3LB5";
        this.filler34 = "3D-A4";
        this.filler35 = "A4LB1";
        this.filler37 = "A4LB2";
        this.filler39 = "A4LB3";
        this.filler41 = "A4LB4";
        this.filler43 = "A4LB5";
        this.filler45 = "3D-A5";
        this.filler46 = "A5LB1";
        this.filler48 = "A5LB2";
        this.filler50 = "A5LB3";
        this.filler52 = "A5LB4";
        this.filler54 = "A5LB5";
        this.ws3dTable = new Object[5];
        this.ws3dL2 = new Object[5];
        this.ws3dL3 = new Object[5];
        this.wsRegionTotal = 0;
        this.wsDivisionTotal = 0;
        this.wsCompanyTotal = 0;
    }

    // ========== Métodos ==========

    /**
     * Origem COBOL: GOBACK
     */
    public void goback() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1000-Begin-Job
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                var1100LoadOtherTables();
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 1100-Load-Other-Tables
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                ws3dTableSetup = ws3dHold;
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: 2000-Process
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println("This is the 3D Indexed Table:" D);
                System.out.println("Index-Varying:" D);
                varying();
                System.out.println("WS-3D-Table Entry: " D WS-3D-A(WS-3D1-IDX) D);
                varying();
                System.out.println(" WS-3D-SUB Entry: " D WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) D);
                varying();
                System.out.println(" WS-3D-SUB-SUB Entry: " D WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, WS-3D3-IDX) D END-PERFORM D END-PERFORM D END-PERFORM);
                System.out.println(spaces);
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The 3D table represents a company with 5 Divisions and * within those are 5 Regions with data for each region
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The table is setup "like" a load where the first 4 values * would be loaded from a file
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * * Step 1: Sum the 4 numbers from each region and put that total * in spot 5
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: Note: must make sure spot 5 is ZEROES
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                if (not, you will have to break out and) {
                // ADD não parseado
                varying();
                varying();
                // COMPUTE sem operandos suficientes
                System.out.println("Region within Division Total: " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) END-PERFORM);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Region-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Division-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * 12 WS-Company-Total PIC 9(8) VALUE 0
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                varying();
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 5)) endCompute;
                System.out.println("Division within Company Total: " WS-Division-Total);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        System.out.println(spaces);
                wsCompanyTotal = function sum (ws3dL3C(all, all, 5));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println("Company Total: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Okay, Calculating is fine
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Now, can we calculate and print subtotals in one go
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(spaces);
                System.out.println(spaces);
                System.out.println(spaces);
                ws3dTableSetup = ws3dHold;
                // INITIALIZE sem variável
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        varying();
                varying();
                // COMPUTE sem operandos suficientes
                System.out.println("Total for Region: " WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) " is " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 5) END-PERFORM);
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 5)) endCompute;
                System.out.println("Total for Division: " WS-3D-A(WS-3D1-IDX) " is " WS-Division-Total);
                System.out.println(spaces);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsCompanyTotal = function sum (ws3dL3C(all, all, 5));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println(spaces,);
                System.out.println("Company Total: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * Show me the numbers for each region for the 4th term
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                // TODO: [CONVERSÃO MANUAL NECESSÁRIA] Comando COBOL não suportado
                // Original: * The table is already loaded to I just need to get the right * location
                // Tipo: CobolCommandType.UNKNOWN
                throw new UnsupportedOperationException("Conversão manual necessária: CobolCommandType.UNKNOWN");
                System.out.println(spaces);
                System.out.println(spaces);
                System.out.println(spaces);
                varying();
                varying();
                System.out.println("Region " WS-3D-L2-B(WS-3D1-IDX, WS-3D2-IDX) " Total for the 4th Qtr is: " WS-3D-L3-C(WS-3D1-IDX, WS-3D2-IDX, 4) END-PERFORM);
                wsDivisionTotal = function sum (ws3dL3C(ws3d1Idx, all, 4)) endCompute;
                System.out.println("Division " WS-3D-A(WS-3D1-IDX) " Total for 4th Qtr is: " WS-Division-Total);
                System.out.println(spaces);
    }

    /**
     * Origem COBOL: END-PERFORM
     */
    public void endPerform() {
        wsCompanyTotal = function sum (ws3dL3C(all, all, 4));
    }

    /**
     * Origem COBOL: END-COMPUTE
     */
    public void endCompute() {
        System.out.println(spaces,);
                System.out.println("Company Total for 4th Qtr is: ");
    }

    /**
     * Origem COBOL: WS-Company-Total
     */
    public void wsCompanyTotal() {
        // Convertido via LLM (comandos não suportados: 1)
        // TODO: Verificar se a saída padrão (System.out) é o destino correto para estas mensagens.
        // Em uma aplicação moderna, isso seria substituído por um framework de log (ex: SLF4J, Log4j).
        System.out.println("3000-EOJ: ");
        System.out.println("Normally, I would have something to do here");
    }

    /**
     * Ponto de entrada do programa
     */
    public static void main(String[] args) {
        new Table2a().goback();
    }

    // ========== Getters e Setters ==========

    public Object getWsFunctionStorage() {
        return this.wsFunctionStorage;
    }
    
    public void setWsFunctionStorage(Object wsFunctionStorage) {
        this.wsFunctionStorage = wsFunctionStorage;
    }

    public int getMaxSalary() {
        return this.maxSalary;
    }
    
    public void setMaxSalary(int maxSalary) {
        this.maxSalary = maxSalary;
    }

    public int getIOrdMax() {
        return this.iOrdMax;
    }
    
    public void setIOrdMax(int iOrdMax) {
        this.iOrdMax = iOrdMax;
    }

    public int getAvgSalary() {
        return this.avgSalary;
    }
    
    public void setAvgSalary(int avgSalary) {
        this.avgSalary = avgSalary;
    }

    public int getSalaryRange() {
        return this.salaryRange;
    }
    
    public void setSalaryRange(int salaryRange) {
        this.salaryRange = salaryRange;
    }

    public int getTotalPayroll() {
        return this.totalPayroll;
    }
    
    public void setTotalPayroll(int totalPayroll) {
        this.totalPayroll = totalPayroll;
    }

    public Object getWs3dHold() {
        return this.ws3dHold;
    }
    
    public void setWs3dHold(Object ws3dHold) {
        this.ws3dHold = ws3dHold;
    }

    public Object getWsHold3d1() {
        return this.wsHold3d1;
    }
    
    public void setWsHold3d1(Object wsHold3d1) {
        this.wsHold3d1 = wsHold3d1;
    }

    public String getFiller1() {
        return this.filler1;
    }
    
    public void setFiller1(String filler1) {
        this.filler1 = filler1;
    }

    public String getFiller2() {
        return this.filler2;
    }
    
    public void setFiller2(String filler2) {
        this.filler2 = filler2;
    }

    public String getFiller3() {
        return this.filler3;
    }
    
    public void setFiller3(String filler3) {
        this.filler3 = filler3;
    }

    public String getFiller4() {
        return this.filler4;
    }
    
    public void setFiller4(String filler4) {
        this.filler4 = filler4;
    }

    public String getFiller5() {
        return this.filler5;
    }
    
    public void setFiller5(String filler5) {
        this.filler5 = filler5;
    }

    public String getFiller6() {
        return this.filler6;
    }
    
    public void setFiller6(String filler6) {
        this.filler6 = filler6;
    }

    public String getFiller7() {
        return this.filler7;
    }
    
    public void setFiller7(String filler7) {
        this.filler7 = filler7;
    }

    public String getFiller8() {
        return this.filler8;
    }
    
    public void setFiller8(String filler8) {
        this.filler8 = filler8;
    }

    public String getFiller9() {
        return this.filler9;
    }
    
    public void setFiller9(String filler9) {
        this.filler9 = filler9;
    }

    public String getFiller10() {
        return this.filler10;
    }
    
    public void setFiller10(String filler10) {
        this.filler10 = filler10;
    }

    public String getFiller11() {
        return this.filler11;
    }
    
    public void setFiller11(String filler11) {
        this.filler11 = filler11;
    }

    public Object getWsHold3d2() {
        return this.wsHold3d2;
    }
    
    public void setWsHold3d2(Object wsHold3d2) {
        this.wsHold3d2 = wsHold3d2;
    }

    public String getFiller12() {
        return this.filler12;
    }
    
    public void setFiller12(String filler12) {
        this.filler12 = filler12;
    }

    public String getFiller13() {
        return this.filler13;
    }
    
    public void setFiller13(String filler13) {
        this.filler13 = filler13;
    }

    public String getFiller14() {
        return this.filler14;
    }
    
    public void setFiller14(String filler14) {
        this.filler14 = filler14;
    }

    public String getFiller15() {
        return this.filler15;
    }
    
    public void setFiller15(String filler15) {
        this.filler15 = filler15;
    }

    public String getFiller16() {
        return this.filler16;
    }
    
    public void setFiller16(String filler16) {
        this.filler16 = filler16;
    }

    public String getFiller17() {
        return this.filler17;
    }
    
    public void setFiller17(String filler17) {
        this.filler17 = filler17;
    }

    public String getFiller18() {
        return this.filler18;
    }
    
    public void setFiller18(String filler18) {
        this.filler18 = filler18;
    }

    public String getFiller19() {
        return this.filler19;
    }
    
    public void setFiller19(String filler19) {
        this.filler19 = filler19;
    }

    public String getFiller20() {
        return this.filler20;
    }
    
    public void setFiller20(String filler20) {
        this.filler20 = filler20;
    }

    public String getFiller21() {
        return this.filler21;
    }
    
    public void setFiller21(String filler21) {
        this.filler21 = filler21;
    }

    public String getFiller22() {
        return this.filler22;
    }
    
    public void setFiller22(String filler22) {
        this.filler22 = filler22;
    }

    public Object getWsHold3d3() {
        return this.wsHold3d3;
    }
    
    public void setWsHold3d3(Object wsHold3d3) {
        this.wsHold3d3 = wsHold3d3;
    }

    public String getFiller23() {
        return this.filler23;
    }
    
    public void setFiller23(String filler23) {
        this.filler23 = filler23;
    }

    public String getFiller24() {
        return this.filler24;
    }
    
    public void setFiller24(String filler24) {
        this.filler24 = filler24;
    }

    public String getFiller25() {
        return this.filler25;
    }
    
    public void setFiller25(String filler25) {
        this.filler25 = filler25;
    }

    public String getFiller26() {
        return this.filler26;
    }
    
    public void setFiller26(String filler26) {
        this.filler26 = filler26;
    }

    public String getFiller27() {
        return this.filler27;
    }
    
    public void setFiller27(String filler27) {
        this.filler27 = filler27;
    }

    public String getFiller28() {
        return this.filler28;
    }
    
    public void setFiller28(String filler28) {
        this.filler28 = filler28;
    }

    public String getFiller29() {
        return this.filler29;
    }
    
    public void setFiller29(String filler29) {
        this.filler29 = filler29;
    }

    public String getFiller30() {
        return this.filler30;
    }
    
    public void setFiller30(String filler30) {
        this.filler30 = filler30;
    }

    public String getFiller31() {
        return this.filler31;
    }
    
    public void setFiller31(String filler31) {
        this.filler31 = filler31;
    }

    public String getFiller32() {
        return this.filler32;
    }
    
    public void setFiller32(String filler32) {
        this.filler32 = filler32;
    }

    public String getFiller33() {
        return this.filler33;
    }
    
    public void setFiller33(String filler33) {
        this.filler33 = filler33;
    }

    public Object getWsHold3d4() {
        return this.wsHold3d4;
    }
    
    public void setWsHold3d4(Object wsHold3d4) {
        this.wsHold3d4 = wsHold3d4;
    }

    public String getFiller34() {
        return this.filler34;
    }
    
    public void setFiller34(String filler34) {
        this.filler34 = filler34;
    }

    public String getFiller35() {
        return this.filler35;
    }
    
    public void setFiller35(String filler35) {
        this.filler35 = filler35;
    }

    public String getFiller36() {
        return this.filler36;
    }
    
    public void setFiller36(String filler36) {
        this.filler36 = filler36;
    }

    public String getFiller37() {
        return this.filler37;
    }
    
    public void setFiller37(String filler37) {
        this.filler37 = filler37;
    }

    public String getFiller38() {
        return this.filler38;
    }
    
    public void setFiller38(String filler38) {
        this.filler38 = filler38;
    }

    public String getFiller39() {
        return this.filler39;
    }
    
    public void setFiller39(String filler39) {
        this.filler39 = filler39;
    }

    public String getFiller40() {
        return this.filler40;
    }
    
    public void setFiller40(String filler40) {
        this.filler40 = filler40;
    }

    public String getFiller41() {
        return this.filler41;
    }
    
    public void setFiller41(String filler41) {
        this.filler41 = filler41;
    }

    public String getFiller42() {
        return this.filler42;
    }
    
    public void setFiller42(String filler42) {
        this.filler42 = filler42;
    }

    public String getFiller43() {
        return this.filler43;
    }
    
    public void setFiller43(String filler43) {
        this.filler43 = filler43;
    }

    public String getFiller44() {
        return this.filler44;
    }
    
    public void setFiller44(String filler44) {
        this.filler44 = filler44;
    }

    public Object getWsHold3d5() {
        return this.wsHold3d5;
    }
    
    public void setWsHold3d5(Object wsHold3d5) {
        this.wsHold3d5 = wsHold3d5;
    }

    public String getFiller45() {
        return this.filler45;
    }
    
    public void setFiller45(String filler45) {
        this.filler45 = filler45;
    }

    public String getFiller46() {
        return this.filler46;
    }
    
    public void setFiller46(String filler46) {
        this.filler46 = filler46;
    }

    public String getFiller47() {
        return this.filler47;
    }
    
    public void setFiller47(String filler47) {
        this.filler47 = filler47;
    }

    public String getFiller48() {
        return this.filler48;
    }
    
    public void setFiller48(String filler48) {
        this.filler48 = filler48;
    }

    public String getFiller49() {
        return this.filler49;
    }
    
    public void setFiller49(String filler49) {
        this.filler49 = filler49;
    }

    public String getFiller50() {
        return this.filler50;
    }
    
    public void setFiller50(String filler50) {
        this.filler50 = filler50;
    }

    public String getFiller51() {
        return this.filler51;
    }
    
    public void setFiller51(String filler51) {
        this.filler51 = filler51;
    }

    public String getFiller52() {
        return this.filler52;
    }
    
    public void setFiller52(String filler52) {
        this.filler52 = filler52;
    }

    public String getFiller53() {
        return this.filler53;
    }
    
    public void setFiller53(String filler53) {
        this.filler53 = filler53;
    }

    public String getFiller54() {
        return this.filler54;
    }
    
    public void setFiller54(String filler54) {
        this.filler54 = filler54;
    }

    public String getFiller55() {
        return this.filler55;
    }
    
    public void setFiller55(String filler55) {
        this.filler55 = filler55;
    }

    public Object getWs3dIndexTableStorage() {
        return this.ws3dIndexTableStorage;
    }
    
    public void setWs3dIndexTableStorage(Object ws3dIndexTableStorage) {
        this.ws3dIndexTableStorage = ws3dIndexTableStorage;
    }

    public Object getWs3dTableSetup() {
        return this.ws3dTableSetup;
    }
    
    public void setWs3dTableSetup(Object ws3dTableSetup) {
        this.ws3dTableSetup = ws3dTableSetup;
    }

    public Object[] getWs3dTable() {
        return this.ws3dTable;
    }
    
    public void setWs3dTable(Object[] ws3dTable) {
        this.ws3dTable = ws3dTable;
    }

    public String getWs3dA() {
        return this.ws3dA;
    }
    
    public void setWs3dA(String ws3dA) {
        this.ws3dA = ws3dA;
    }

    public Object[] getWs3dL2() {
        return this.ws3dL2;
    }
    
    public void setWs3dL2(Object[] ws3dL2) {
        this.ws3dL2 = ws3dL2;
    }

    public String getWs3dL2B() {
        return this.ws3dL2B;
    }
    
    public void setWs3dL2B(String ws3dL2B) {
        this.ws3dL2B = ws3dL2B;
    }

    public Object[] getWs3dL3() {
        return this.ws3dL3;
    }
    
    public void setWs3dL3(Object[] ws3dL3) {
        this.ws3dL3 = ws3dL3;
    }

    public int getWs3dL3C() {
        return this.ws3dL3C;
    }
    
    public void setWs3dL3C(int ws3dL3C) {
        this.ws3dL3C = ws3dL3C;
    }

    public Object getWsCompanyStorage() {
        return this.wsCompanyStorage;
    }
    
    public void setWsCompanyStorage(Object wsCompanyStorage) {
        this.wsCompanyStorage = wsCompanyStorage;
    }

    public int getWsRegionTotal() {
        return this.wsRegionTotal;
    }
    
    public void setWsRegionTotal(int wsRegionTotal) {
        this.wsRegionTotal = wsRegionTotal;
    }

    public int getWsDivisionTotal() {
        return this.wsDivisionTotal;
    }
    
    public void setWsDivisionTotal(int wsDivisionTotal) {
        this.wsDivisionTotal = wsDivisionTotal;
    }

    public int getWsCompanyTotal() {
        return this.wsCompanyTotal;
    }
    
    public void setWsCompanyTotal(int wsCompanyTotal) {
        this.wsCompanyTotal = wsCompanyTotal;
    }

}