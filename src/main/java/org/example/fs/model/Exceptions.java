package org.example.fs.model;

public class Exceptions {
    public static class FsException extends RuntimeException { public FsException(String m){super(m);} }
    public static class PathNotFound extends FsException { public PathNotFound(String m){super(m);} }
    public static class AlreadyExists extends FsException { public AlreadyExists(String m){super(m);} }
    public static class NotADirectory extends FsException { public NotADirectory(String m){super(m);} }
}
