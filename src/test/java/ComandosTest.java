import org.example.fs.service.Comandos;
import org.example.fs.model.Exceptions.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ComandosTest {

    @Test
    void flujoBasico() {
        Comandos c = new Comandos();
        assertEquals("/", c.pwd());

        c.mkdir("files");
        c.cd("files");
        c.touch("hello.txt");
        assertEquals(List.of("hello.txt"), c.ls());

        c.mkdir("documents");
        assertEquals(List.of("documents", "hello.txt"), c.ls());

        c.cd("documents");
        assertEquals("/files/documents", c.pwd());

        c.cd("../..");
        assertEquals("/", c.pwd());
    }

    @Test
    void mkdirConRutasEnteras() {
        Comandos c = new Comandos();
        c.mkdir("/home/projects/2025");
        c.touch("/home/projects/2025/readme.txt");
        c.cd("/home/projects/2025");
        assertEquals("/home/projects/2025", c.pwd());
        assertEquals(List.of("readme.txt"), c.ls());
    }

    @Test
    void errores() {
        Comandos c = new Comandos();
        assertThrows(PathNotFound.class, () -> c.cd("/nope"));
        c.mkdir("/x");
        c.touch("/x/a.txt");
        assertThrows(NotADirectory.class, () -> c.cd("/x/a.txt"));
    }
}
