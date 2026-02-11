package com.converted.cobol.mainframe.zos.ecbap;

.infrastructure.io.*`: File handling classes.
        *   `InsuranceTypeLoader`: Replaces the repository idea for a simple file load.
        *   `PatientFileProcessor`: A class that can read the input file, process each line with the help of the domain service, and direct output to the correct writers. This simplifies the `ApplicationService` loop.
        *   `ReportGenerator`: Manages the report file (`RPTFILE`), including headers, details, and footers.
        *   `FileWriterWrapper`: A generic writer for `