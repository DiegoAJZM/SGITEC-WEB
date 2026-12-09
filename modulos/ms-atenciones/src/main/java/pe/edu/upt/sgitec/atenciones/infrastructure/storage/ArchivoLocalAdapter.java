// SGITEC WEB - ArchivoLocalAdapter
package pe.edu.upt.sgitec.atenciones.infrastructure.storage;

import pe.edu.upt.sgitec.atenciones.domain.ports.out.AlmacenamientoPort;
import pe.edu.upt.sgitec.comun.domain.Problema;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.*;
import java.io.*;
import java.util.UUID;

@Component
public class ArchivoLocalAdapter implements AlmacenamientoPort {
    private final Path carpeta;
    
    public ArchivoLocalAdapter(@Value("${sgitec.evidencias}")
    String ruta) throws IOException {
        carpeta = Path.of(ruta).toAbsolutePath().normalize();
        Files.createDirectories(carpeta);
    }
    
    private Path ruta(String clave) {
        if (!clave.matches("[a-f0-9-]{36}")) throw Problema.invalido("Clave de archivo inválida");
        return carpeta.resolve(clave);
    }
    
    public String guardar(byte[] b) {
        String clave = UUID.randomUUID().toString();
        try {
            Files.write(ruta(clave), b, StandardOpenOption.CREATE_NEW);
            return clave;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la evidencia", e);
        }
    }
    
    public byte[] recuperar(String clave) {
        try {
            return Files.readAllBytes(ruta(clave));
        } catch (IOException e) {
            throw new Problema(404, "Archivo no disponible");
        }
    }
    
    public void eliminar(String clave) {
        try {
            Files.deleteIfExists(ruta(clave));
        } catch (IOException ignored) {
        }
    }
}
