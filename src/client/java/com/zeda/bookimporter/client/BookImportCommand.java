package com.zeda.bookimporter.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import com.mojang.brigadier.context.CommandContext;
import com.zeda.bookimporter.TextProcessor;
import com.zeda.bookimporter.WidthLoader;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WritableBookContent;

public class BookImportCommand {

    public static List<List<String>> startPasting(CommandContext<FabricClientCommandSource> context) {
        // Pega o texto da clipboard
        Minecraft minecraft = Minecraft.getInstance();
        String text = minecraft.keyboardHandler.getClipboard();

        // Verifica se o text está vazio
        if (text.isBlank()) {
            feedback("NO CONTENT FOUND IN THE CLIPBOARD, PLEASE COPY SOMETHING TO BE ABLE TO PASTE IT IN THE BOOK.", context);
            return null;
        }

         // Verifica se o player está carregando um livro
        ItemStack book = getBookInHand(minecraft, context);
        if (book == null) {
            return null;
        }

        // Importa as larguras a partir do banco de dados
        HashMap<Character, Integer> widths;
        try {
            widths = WidthLoader.load();
        } catch (IOException e) {
            feedback("ERROR IN THE DATABASE, PLEASE REINSTALL THE MOD", context);
            return null;
        }

        // Processa o texto copiado conforme as larguras
        TextProcessor processor = new TextProcessor(text, widths);
        List<List<String>> books = processor.process();

        openBookScreen(minecraft, book, books.get(0));

        feedback("CONTENT PASTED IN THE BOOK", context);
        return books;
    }

     public static int continuePasting(
         CommandContext<FabricClientCommandSource> context,
         List<String> pages) {

            Minecraft minecraft = Minecraft.getInstance();

            ItemStack book = getBookInHand(minecraft, context);
            if (book == null) {
                return 0;
            }

            openBookScreen(minecraft, book, pages);
            return 1;
     }

    private static ItemStack getBookInHand(
        Minecraft minecraft,
        CommandContext<FabricClientCommandSource> context
    ) {
        ItemStack item = minecraft.player.getMainHandItem();

        if (!item.is(Items.WRITABLE_BOOK)) {
            feedback(
                "BOOK NOT FOUND, PLEASE LEAVE A BOOK AND QUILL IN THE MAIN HAND",
                context
            );
            return null;
        }

        return item;
    }

    private static void openBookScreen(
        Minecraft minecraft,
        ItemStack book,
        List<String> texts
    ) {
        // Trata o formato dos strings para o livro
        List<Filterable<String>> pages = new ArrayList<>();
        for (String page : texts) {
            pages.add(Filterable.passThrough(page));
        }

        // Cria a tela do livro e escreve o conteúdo
        WritableBookContent content = new WritableBookContent(pages);
        InteractionHand hand = InteractionHand.MAIN_HAND;
        LocalPlayer player = minecraft.player;

        BookEditScreen screen = new BookEditScreen(player, book, hand, content);
        minecraft.schedule(() -> minecraft.gui.setScreen(screen));
    }

    public static void feedback(String text, CommandContext<FabricClientCommandSource> context) {
        context.getSource().sendFeedback(
            Component.literal("BOOKIMPORT : " + text));
    }
}
