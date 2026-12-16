package com.zeda.bookimporter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TextProcessor {
    // Constantes
    private static final int MAX_LINE_WIDTH = 114;
    private static final int MAX_LINES = 14;
    private static final int MAX_PAGES = 100;
    private static final int CHARACTER_MISS_WIDTH = 9;

    // Dados recebidos
    private final String text;
    private final HashMap<Character, Integer> widths;

    // Armazenamento
    private final List<String> lines = new ArrayList<>();
    private final List<String> pages = new ArrayList<>();
    private final List<List<String>> books = new ArrayList<>();

    // Processamento
    private int lineWidth = 0;
    private final StringBuilder currentLine = new StringBuilder();
    private int lastSpaceInText = -1;
    private int lastSpaceInLine = -1;

    public TextProcessor(String text, HashMap<Character, Integer> widths) {
        this.text = text.replace("\r\n", "\n").replace("\r", "\n");
        this.widths = widths;
    }

    // Métodos auxiliares
    private void addLine() {
        lines.add(currentLine.toString());
        currentLine.setLength(0);
        lineWidth = 0;
        lastSpaceInLine = -1;
        lastSpaceInText = -1;

        if (lines.size() >= MAX_LINES) {
            addPage();
        }
    }

    private void addPage() {
        if (!lines.isEmpty()) {
            String pageText = String.join("\n", lines);

            pages.add(pageText);
            lines.clear();
        }
        if (pages.size() >= MAX_PAGES) {
            books.add(new ArrayList<>(pages));
            pages.clear();
        }
    }

    private int wrapLine(int i) {
        // Fecha a linha cheia e devolve onde continuar a leitura
        if (text.charAt(i) == ' ') {
            i++;
            if ((i < text.length()) && text.charAt(i) == '\n') {
                i++;
            }
        } else if (lastSpaceInText >= 0) {
            currentLine.setLength(lastSpaceInLine);
            i = lastSpaceInText + 1;
        }
        addLine();
        return i;
    }

    // Método principal
    public List<List<String>> process() {
        int i = 0;
        while (i < text.length()) {
            char currentCharacter = text.charAt(i);

            // Caractere de quebra de linha
            if (currentCharacter == '\n') {
                boolean isTopOfPage = lines.isEmpty() && currentLine.isEmpty();
                if (!isTopOfPage) {
                    addLine();
                }
                i++;
                continue;
            }

            // Importa a largura do caractere atual
            int charWidth = widths.getOrDefault(currentCharacter, CHARACTER_MISS_WIDTH);

            // Quebra de linha
            if ((lineWidth + charWidth > MAX_LINE_WIDTH) && !currentLine.isEmpty()){
                i = wrapLine(i);
                continue;
            }

            // Identificador de espaço para a quebra
            // de linha não interromper palavras
            if (currentCharacter == ' ') {
                lastSpaceInText = i;
                lastSpaceInLine = currentLine.length();
            }

            currentLine.append(currentCharacter);
            lineWidth += charWidth;
            i++;
        }

        if (!currentLine.isEmpty()) {
            addLine();
        }

        addPage();

        if (!pages.isEmpty()) {
            books.add(new ArrayList<>(pages));
        }


        return books;
    }
}
