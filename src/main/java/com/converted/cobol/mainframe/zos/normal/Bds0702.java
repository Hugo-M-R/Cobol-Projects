package com.converted.cobol.mainframe.zos.normal;

{
        if (line.length() < 43) {
            return null; // Invalid line
        }
        String ssn = line.substring(0, 9).trim();