package com.converted.cobol.mainframe.zos.internal_sort;

I'm now implementing the binary search using `Collections.binarySearch` in the `StateService`. I am incorporating a custom `Comparator` to handle the `SORT` and `SEARCH` logic. I am also making sure that the key matching is accurate to handle the lookup. This approach closely mimics the COBOL `SEARCH ALL` statement, which depends on a sorted table, and I am refining the error handling.



I'm now implementing the `StateService` and am refining my strategy, and I am