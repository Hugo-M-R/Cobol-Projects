package com.converted.cobol.mainframe.zos.normal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

// NOTA: A diretiva sobre persistência de dados (JPA/SQL) foi desconsiderada
// pois o programa COBOL original realiza apenas operações de I/O em arquivos (file-to-file),
// não havendo qualquer interação com banco de dados. Modelar os dados como @Entity
// seria uma representação incorreta da lógica de negócio original.

/**
 * Representa uma observação meteorológica, um Value Object imutável.
 * Corresponde à estrutura de dados lida do CSV e escrita no arquivo de saída.
 * Em Java 21, um 'record' é a forma ideal de representar este conceito.
 *
 * @param stationNumber Corresponde a 'StationNumber PIC X(10)'.
 * @param month         Corresponde a 'Month PIC X(10)'.
 * @param day           Corresponde a 'ADay PIC X(10)'.
 * @param year          Corresponde a 'Year PIC X(10)'.
 * @param meanTemp      Corresponde a 'MeanTemp PIC X(10)'.
 * @param fog           Corresponde a 'Fog PIC X(10)