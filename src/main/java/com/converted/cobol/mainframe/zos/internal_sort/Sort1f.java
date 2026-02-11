package com.converted.cobol.mainframe.zos.internal_sort;

/**
 * The main application service class, which orchestrates the entire process.
 *  This class is responsible for the overall flow of the application.
 */
public class Sort1fApplicationService {

    private final CustomerRepository customerRepository;
    private final DataInitializer dataInitializer;
    private final OutputFileGenerator outputFileGenerator;

    public Sort1fApplicationService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
        this.data