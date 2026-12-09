// SGITEC WEB - CsvExcelAdapter
package pe.edu.upt.sgitec.inventario.infrastructure.adapter;

import pe.edu.upt.sgitec.inventario.domain.ports.out.ArchivoInventarioPort;
import pe.edu.upt.sgitec.comun.domain.Problema;
import org.apache.commons.csv.*;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class CsvExcelAdapter implements ArchivoInventarioPort {
    public static final String[] COLUMNAS = {"ubicacion_codigo", "ubicacion_nombre", "tipo_ubicacion", "sede_codigo", "direccion", "ubicacion_activa", "codigo", "nombre", "tipo_activo", "marca", "modelo", "numero_serie", "fecha_adquisicion", "criticidad", "estado", "caracteristicas", "activo"};
    
    public List<Map<String, Object>> leer(byte[] bytes, String nombre) {
        if (bytes.length == 0 || bytes.length > 2 * 1024 * 1024) throw Problema.invalido("Archivo vacío o superior a 2 MB");
        List<Map<String, Object>> filas = new ArrayList<>();
        String ext = nombre.toLowerCase(Locale.ROOT);
        try {
            if (ext.endsWith(".csv")) {
                String contenido = new String(bytes, StandardCharsets.UTF_8).replaceFirst("^﻿", "");
                char sep = contenido.lines().findFirst().orElse("").contains(";") ? ';' : ',';
                try (var parser = CSVFormat.DEFAULT.builder().setDelimiter(sep).setHeader().setSkipHeaderRecord(true).build().parse(new StringReader(contenido));) {
                    if (!parser.getHeaderMap().keySet().containsAll(List.of("ubicacion_codigo", "ubicacion_nombre", "tipo_ubicacion", "codigo"))) throw Problema.invalido("Cabecera CSV inválida; usa la plantilla");
                    for (CSVRecord r : parser) {
                        Map<String, Object> f = new LinkedHashMap<>();
                        for (String c : COLUMNAS) if (r.isMapped(c)) f.put(c, r.get(c));
                        filas.add(f);
                        limite(filas);
                    }
                }
            } else if (ext.endsWith(".xls") || ext.endsWith(".xlsx")) {
                try (var book = WorkbookFactory.create(new ByteArrayInputStream(bytes));) {
                    Sheet sheet = book.getSheetAt(0);
                    DataFormatter fmt = new DataFormatter(Locale.ROOT);
                    Row cab = sheet.getRow(0);
                    if (cab == null) throw Problema.invalido("Falta cabecera");
                    Map<String, Integer> idx = new HashMap<>();
                    for (Cell c : cab) idx.put(fmt.formatCellValue(c).trim(), c.getColumnIndex());
                    if (!idx.keySet().containsAll(List.of("ubicacion_codigo", "ubicacion_nombre", "tipo_ubicacion", "codigo"))) throw Problema.invalido("Cabecera Excel inválida");
                    for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                        Row r = sheet.getRow(i);
                        if (r == null) continue;
                        Map<String, Object> f = new LinkedHashMap<>();
                        for (String c : COLUMNAS) if (idx.containsKey(c)) {
                            Cell cell = r.getCell(idx.get(c));
                            String value = cell == null ? "" : fmt.formatCellValue(cell);
                            if (c.equals("fecha_adquisicion") && cell != null && cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) value = cell.getLocalDateTimeCellValue().toLocalDate().toString();
                            f.put(c, value);
                        }
                        if (f.values().stream().allMatch((x)->x.toString().isBlank())) continue;
                        filas.add(f);
                        limite(filas);
                    }
                }
            } else throw Problema.invalido("Solo CSV, XLS y XLSX");
        } catch (Problema p) {
            throw p;
        } catch (Exception e) {
            throw Problema.invalido("No se pudo leer el archivo: verifica formato y columnas");
        }
        if (filas.isEmpty()) throw Problema.invalido("No hay filas de inventario");
        return filas;
    }
    
    private void limite(List<?> l) {
        if (l.size() > 500) throw Problema.invalido("Máximo 500 filas");
    }
    
    public byte[] csv(List<Map<String, Object>> filas) {
        try {
            StringWriter out = new StringWriter();
            try (CSVPrinter p = new CSVPrinter(out, CSVFormat.DEFAULT.builder().setHeader(COLUMNAS).build());) {
                for (var f : filas) {
                    List<Object> values = new ArrayList<>();
                    for (String c : COLUMNAS) {
                        Object v = f.get(c);
                        String t = v == null ? "" : v.toString();
                        values.add(t);
                    }
                    p.printRecord(values);
                }
            }
            return out.toString().getBytes(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
