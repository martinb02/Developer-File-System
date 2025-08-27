package org.example.fs.service;

import org.example.fs.model.Exceptions.*;
import java.util.List;

/** Fachada con los comandos solicitados. */
public class Comandos {
    private final FileSystemService fs;

    public Comandos(FileSystemService fs) { this.fs = fs; }
    public Comandos() { this(new FileSystemService()); }

    public void cd(String dirName) throws FsException { fs.cd(dirName); }
    public void touch(String fileName) throws FsException { fs.touch(fileName); }
    public List<String> ls() { return fs.ls(); }
    public void mkdir(String dirName) throws FsException { fs.mkdir(dirName); }
    public String pwd() { return fs.pwd(); }
    public void rm(String name) throws FsException { fs.rm(name); }
}
