
package org.example.parser;

import org.apache.commons.csv.*;
import org.example.model.Sale;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CsvParser {

    public List<Sale> parse(String filePath) throws IOException {

        List<Sale> sales = new ArrayList<>();

        try (FileReader reader = new FileReader(filePath, StandardCharsets.UTF_8);
             CSVParser parser = CSVFormat.DEFAULT.builder()
                     .setDelimiter(';')
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setAllowMissingColumnNames(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : parser) {

                String region = record.get(0);
                String country = record.get(1);
                String itemType = record.get(2);
                String salesChannel = record.get(3);
                String orderPriority = record.get(4);

                String dateValue = record.get(5);

                LocalDate orderDate;

                try {
                    orderDate = LocalDate.parse(
                            dateValue,
                            DateTimeFormatter.ofPattern("M/d/yyyy")
                    );
                } catch (Exception e) {
                    orderDate = LocalDate.parse(
                            dateValue,
                            DateTimeFormatter.ofPattern("dd.MM.yyyy")
                    );
                }

                int unitsSold = Integer.parseInt(record.get(6));

                double totalProfit = Double.parseDouble(
                        record.get(7).replace(",", ".")
                );

                sales.add(new Sale(
                        region,
                        country,
                        itemType,
                        salesChannel,
                        orderPriority,
                        orderDate,
                        unitsSold,
                        totalProfit
                ));
            }
        }

        return sales;
    }
}
