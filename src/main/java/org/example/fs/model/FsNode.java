package org.example.fs.model;

import java.util.*;

public abstract class FsNode {
    protected String name;
    protected Directory parent;

    protected FsNode(String name, Directory parent){
        this.name = name; this.parent = parent;
    }

    public String getName(){ return name; }
    public Directory getParent(){ return parent; }
    public abstract boolean isDirectory();

    public String path(){
        if (parent == null) return "/";
        Deque<String> s = new ArrayDeque<>();
        for (FsNode c=this; c!=null && c.parent!=null; c=c.parent) s.push(c.name);
        StringBuilder sb = new StringBuilder("/");
        while(!s.isEmpty()){ sb.append(s.pop()); if(!s.isEmpty()) sb.append("/"); }
        return sb.toString();
    }
}
