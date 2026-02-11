package com.converted.cobol.mainframe.zos.normal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

// =====================================================================================
// 1. APPLICATION SERVICE (Orchestrator)
// =====================================================================================

/**
 * Serviço de aplicação principal que orquestra o processo de sumarização de vendas
 * de lojas, espelhando o fluxo do programa COBOL BDS0801.
 * <p>
 * Responsabilidades:
 * <ul>
 *   <li>Ponto de entrada da aplicação (main).</li>
 *   <li>Coordena a leitura do arquivo, o