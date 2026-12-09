// SGITEC WEB - PdfBoxAdapter
package pe.edu.upt.sgitec.incidencias.infrastructure.report;

import pe.edu.upt.sgitec.incidencias.domain.ports.out.ReportePdfPort;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.*;
import org.springframework.stereotype.Component;
import java.io.*;
import java.util.*;

@Component
public class PdfBoxAdapter implements ReportePdfPort {
    
    public byte[] generar(Map<String, Object> datos) {
        try (PDDocument doc = new PDDocument();
ByteArrayOutputStream out = new ByteArrayOutputStream();) {
                var font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
                List<String> lines = new ArrayList<>();
                lines.add("SGITEC WEB - Informe de incidencia");
                lines.add(" ");
                @SuppressWarnings("unchecked")
                var i = (Map<String, Object>)datos.get("incidencia");
                for (String k : List.of("id_incidencia", "id_empresa", "id_reportante", "descripcion", "categoria", "prioridad", "estado", "fecha_registro", "fecha_vencimiento", "fecha_resolucion", "fecha_cierre")) lines.add(k + ": " + Objects.toString(i.get(k), "-"));
                lines.add(" ");
                lines.add("ACTIVOS Y ATENCIONES");
                for (String k : List.of("detalles", "activos", "atenciones")) {
                    lines.add(k.toUpperCase(Locale.ROOT));
                    Object v = datos.get(k);
                    if (v instanceof List<?> l) for (Object row : l) {
                        if (row instanceof Map<?, ?> m) for (var entry : m.entrySet()) lines.add(entry.getKey() + ": " + Objects.toString(entry.getValue(), "-"));
                        lines.add(" ");
                    }
                }
                List<String> wrapped = new ArrayList<>();
                for (String l : lines) {
                    String s = l.replaceAll("[\\r\\n\\t]", " ");
                    StringBuilder safe = new StringBuilder();
                    for (char c : s.toCharArray()) {
                        try {
                            font.encode(String.valueOf(c));
                            safe.append(c);
                        } catch (Exception e) {
                            safe.append('?');
                        }
                    }
                    s = safe.toString();
                    while (s.length() > 85) {
                        int cut = s.lastIndexOf(' ', 85);
                        if (cut < 20) cut = 85;
                        wrapped.add(s.substring(0, cut));
                        s = s.substring(cut).stripLeading();
                    }
                    wrapped.add(s);
                }
                for (int pos = 0; pos < wrapped.size(); ) {
                    PDPage page = new PDPage(PDRectangle.A4);
                    doc.addPage(page);
                    try (PDPageContentStream cs = new PDPageContentStream(doc, page);) {
                        cs.beginText();
                        cs.setFont(font, 10);
                        cs.setLeading(14);
                        cs.newLineAtOffset(45, 790);
                        for (int n = 0; n < 51 && pos < wrapped.size(); n++, pos++) {
                            cs.showText(wrapped.get(pos));
                            cs.newLine();
                        }
                        cs.endText();
                    }
                }
                doc.save(out);
                return out.toByteArray();
            } catch (IOException ex) {
                throw new IllegalStateException("No se pudo generar el PDF", ex);
            }
        }
    }
