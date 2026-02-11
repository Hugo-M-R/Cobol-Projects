package com.converted.cobol.mainframe.zos.normal;

"123456789DOE            JOHN      19800515M",
"987654321SMITH          JANE      19921122F",
"555001122WILLIAMS       PETER     19750130M"
        );
        this.employees = new ArrayList<>();
        for (String record : mockData) {
            employees.add(parser.parse(record));
        }