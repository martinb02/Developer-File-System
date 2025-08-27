package org.example.fs.view;

import java.util.List;

public class ConsoleView {
    public void showOutput(List<String> lines){
        for (String s : lines) System.out.println(s);
    }
}
