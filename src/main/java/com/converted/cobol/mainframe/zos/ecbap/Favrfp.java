package com.converted.cobol.mainframe.zos.ecbap;

continue; // Skip to the next iteration if the RFP is null
            }

            // Validate the RFP
            if (rfpValidationService.isValid(rfp)) {
                // Calculate the proposal
                Proposal proposal = proposalCalculationService.calculate(rfp);

                // Write the proposal to the output file
                proposalFileHandler.write(proposal);

                // Add the proposal to the report
                proposalReportGenerator.addDetailLine(proposal);
            } else {
                // Log the invalid record
                logInvalidRecord(rfp