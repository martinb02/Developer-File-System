package org.example.fs.model;

import java.util.*;
import static org.example.fs.model.Exceptions.*;

public class Directory extends FsNode {
    private final Map<String, FsNode> children = new HashMap<>();
    public Directory(String name, Directory parent){ super(name, parent); }
    @Override public boolean isDirectory(){ return true; }

    public FsNode child(String n){ return children.get(n); }
    public boolean contains(String n){ return children.containsKey(n); }
    public Collection<FsNode> children(){ return children.values(); }
    public void add(FsNode n){
        if (children.containsKey(n.name)) throw new AlreadyExists("Already exists: " + n.name);
        children.put(n.name, n);
    }
    public void remove(String n){ children.remove(n); }
}
