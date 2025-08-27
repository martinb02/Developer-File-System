package org.example.fs.model;

public class FileNode extends FsNode {
    public FileNode(String name, Directory parent){ super(name, parent); }
    @Override public boolean isDirectory(){ return false; }
}
