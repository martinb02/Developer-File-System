package org.example.fs.service;

import org.example.fs.model.*;
import static org.example.fs.model.Exceptions.*;
import java.util.*;

public class FileSystemService {
    private final Directory root = new Directory("", null);
    private Directory cwd = root;

    // ==== API pública interna ====
    public void cd(String path){
        FsNode target = resolve(path, false);
        if (!(target instanceof Directory)) throw new NotADirectory("Not a directory: " + path);
        cwd = (Directory) target;
    }

    public void mkdir(String path){
        if (path == null || path.isEmpty()) throw new FsException("Empty path");

        // Punto de inicio según sea absoluta o relativa
        Directory current = path.startsWith("/") ? root : cwd;

        String[] tokens = path.split("/");
        for (int i = 0; i < tokens.length; i++) {
            String tok = tokens[i];
            if (tok.isEmpty() || tok.equals(".")) continue;

            if (tok.equals("..")) {
                // subir si no estamos en root
                if (current.getParent() != null) current = current.getParent();
                else current = root;
                continue;
            }

            // buscamos el hijo
            FsNode next = current.child(tok);
            if (next == null) {
                // no existe: lo creamos (mkdir -p)
                Directory created = new Directory(tok, current);
                current.add(created);
                current = created;
            } else {
                // existe: debe ser directorio para seguir bajando
                if (!(next instanceof Directory)) {
                    throw new NotADirectory("Not a directory in path: " + tok);
                }
                current = (Directory) next;
            }
        }
    }


    public void touch(String path){
        PathSplit sp = resolveParent(path);
        if (sp.parent.contains(sp.leaf)) throw new AlreadyExists("Already exists: " + sp.leaf);
        sp.parent.add(new FileNode(sp.leaf, sp.parent));
    }

    public List<String> ls(){
        List<String> dirs = new ArrayList<>(), files = new ArrayList<>();
        for (FsNode n : cwd.children()) if (n.isDirectory()) dirs.add(n.getName()); else files.add(n.getName());
        Collections.sort(dirs); Collections.sort(files); dirs.addAll(files); return dirs;
    }

    public String pwd(){ return cwd.path(); }

    public void rm(String path){
        PathSplit sp = resolveParent(path);
        FsNode t = sp.parent.child(sp.leaf);
        if (t == null) throw new PathNotFound("Not found: " + path);
        deleteRecursive(t);
        sp.parent.remove(sp.leaf);
        if (t == cwd || isAncestor(t, cwd)) cwd = root; // política simple
    }

    // ==== Helpers ====
    private void deleteRecursive(FsNode node){
        if (node instanceof Directory d){
            List<String> names = new ArrayList<>();
            for (FsNode c : d.children()) names.add(c.getName());
            for (String n : names){ deleteRecursive(d.child(n)); d.remove(n); }
        }
    }
    private boolean isAncestor(FsNode anc, FsNode node){
        for (FsNode cur=node; cur!=null; cur=cur.getParent()) if (cur==anc) return true; return false;
    }

    private record PathSplit(Directory parent, String leaf){}

    private PathSplit resolveParent(String path){
        String p = stripTrailingSlash(path);
        int idx = p.lastIndexOf('/');
        String parentPath = (idx <= 0) ? (p.startsWith("/")?"/":".") : p.substring(0, idx);
        String leaf = (idx < 0) ? p : p.substring(idx+1);
        FsNode parent = resolve(parentPath, false);
        if (!(parent instanceof Directory)) throw new NotADirectory("Not a directory: " + parentPath);
        return new PathSplit((Directory) parent, leaf);
    }

    private FsNode resolve(String path, boolean stopBeforeLast){
        if (path == null || path.isEmpty()) throw new FsException("Empty path");
        Directory start = path.startsWith("/") ? root : cwd;
        String[] tokens = path.split("/");
        FsNode cur = start;
        for (int i=0;i<tokens.length;i++){
            String tok = tokens[i]; boolean last = (i==tokens.length-1);
            if (tok.isEmpty() || tok.equals(".")) continue;
            if (tok.equals("..")) { cur = (cur instanceof Directory d && d.getParent()!=null) ? d.getParent() : root; continue; }
            if (stopBeforeLast && last) break;
            if (!(cur instanceof Directory)) throw new NotADirectory("Not a directory: " + tok);
            Directory d = (Directory) cur; FsNode next = d.child(tok);
            if (next == null) throw new PathNotFound("Path not found: " + path);
            cur = next;
        }
        return cur;
    }

    private static String stripTrailingSlash(String p){
        if ("/".equals(p)) return "/";
        int end=p.length(); while(end>1 && p.charAt(end-1)=='/') end--; return p.substring(0,end);
    }
}
