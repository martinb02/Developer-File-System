package org.example.fs.app;

import org.example.fs.service.Comandos;

public class Main {
    public static void main(String[] args) {
        Comandos cmd = new Comandos();

        System.out.println(cmd.pwd());           // /
        cmd.mkdir("files");
        cmd.cd("files");
        cmd.touch("hello.txt");
        System.out.println(cmd.ls());            // [hello.txt]
        cmd.mkdir("documents");
        System.out.println(cmd.ls());            // [documents, hello.txt]
        cmd.cd("documents");
        System.out.println(cmd.pwd());           // /files/documents
        cmd.cd("../..");
        System.out.println(cmd.pwd());           // /

        // BONUS rutas enteras:
        cmd.mkdir("/home/projects/2025");
        cmd.touch("/home/projects/2025/readme.txt");
        cmd.cd("/home/projects/2025");
        System.out.println(cmd.pwd()); // /home/projects/2025
        System.out.println(cmd.ls());  // [readme.txt]

    }
}
