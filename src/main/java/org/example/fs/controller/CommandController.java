package org.example.fs.controller;

import org.example.fs.service.Comandos;
import org.example.fs.model.Exceptions.*;
import java.util.*;

public class CommandController {
    private final Comandos comandos;

    public CommandController(Comandos comandos){ this.comandos = comandos; }

    public List<String> execute(String line){
        line = line.trim();
        if (line.isEmpty()) return List.of();
        String[] parts = line.split("\\s+");
        String cmd = parts[0];
        String arg = (parts.length > 1) ? line.substring(cmd.length()).trim() : null;

        try {
            return switch (cmd) {
                case "cd"    -> { comandos.cd(arg); yield List.of(); }
                case "mkdir" -> { comandos.mkdir(arg); yield List.of(); }
                case "touch" -> { comandos.touch(arg); yield List.of(); }
                case "ls"    -> comandos.ls();
                case "pwd"   -> List.of(comandos.pwd());
                case "rm"    -> { comandos.rm(arg); yield List.of(); }
                default      -> List.of("Unknown command: " + cmd);
            };
        } catch (FsException e){
            return List.of("Error: " + e.getMessage());
        }
    }
}
