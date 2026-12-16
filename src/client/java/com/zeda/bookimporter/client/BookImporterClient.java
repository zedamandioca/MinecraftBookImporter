package com.zeda.bookimporter.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;

public class BookImporterClient implements ClientModInitializer {
    private List<List<String>> books = new ArrayList<>();
	private int nextBookIndex = 0;
	private int booksAmount = 0;
	private boolean isPasting = false;

	private void resetImport() {
        isPasting = false;
        nextBookIndex = 0;
        booksAmount = 0;
        books.clear();
	}

    @Override
	public void onInitializeClient() {
		// This entrypoint is suitable for setting up client-specific logic, such as rendering.
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(
			    ClientCommands.literal("bookimport")
					.executes(context -> {
					    if (!isPasting) {
							books = BookImportCommand.startPasting(context);

							if (books == null || books.isEmpty()) {
							    return 0;
							}

							booksAmount = books.size();

							if (booksAmount > 1) {
    							nextBookIndex = 1;
    							isPasting = true;
                                BookImportCommand.feedback(
                                    "CONTENT LONGER THAN 100 PAGES, IT WILL NEED MORE BOOKS",
                                    context);
                                BookImportCommand.feedback(
                                    String.format("BOOK %s/%s PASTED", nextBookIndex, booksAmount),
                                    context);

							} else {
			                    resetImport();
							}

							return 1;
						} else {
						    if (BookImportCommand.continuePasting(context, books.get(nextBookIndex)) == 0) {
								return 0;
							}

							nextBookIndex++;



							if (nextBookIndex >= booksAmount) {
                			    BookImportCommand.feedback(
                                    "ALL BOOKS PASTED",
                                    context);
			                    resetImport();
							} else {
			                    BookImportCommand.feedback(
                                    String.format("BOOK %s/%s PASTED", nextBookIndex, booksAmount),
                                    context);
							}

							return 1;
						}
					})
					.then(ClientCommands.literal("cancel")
					    .executes(context -> {
							if (isPasting) {
    							BookImportCommand.feedback(
                                    "PASTING PROCESS CANCELLED",
                                    context);
			                    resetImport();
								return 1;
							}
							BookImportCommand.feedback(
                                "NO PASTING IN PROGRESS",
                                context);

							return 0;
						})
					)
					.then(ClientCommands.literal("index")
    					.then(ClientCommands.argument("index", IntegerArgumentType.integer())
                            .executes(context -> {
                                int index = IntegerArgumentType.getInteger(context, "index");

                                if (!isPasting) {
                                    BookImportCommand.feedback(
                                        "NO PASTING IN PROGRESS",
                                        context);
                                    return 0;
                                }

                                if (index > booksAmount) {
                                    BookImportCommand.feedback(
                                        String.format("INDEX GREATER THAN THE AMOUNT OF BOOKS, MAX IS %s", booksAmount),
                                        context);
                                    return 0;
                                }

                                if (index < 1) {
                                    BookImportCommand.feedback(
                                        "INVALID INDEX, MUST BE EQUAL OR GREATER THAN 1",
                                        context);
                                    return 0;
                                }

                                nextBookIndex = index - 1;
                                BookImportCommand.feedback(
                                    String.format("NEXT BOOK SET TO %s", index),
                                    context);
                                return 1;
                            })
    					)
			        )
			);
		});
	}
}
