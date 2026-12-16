package dev.eliux.monumentaitemdictionary.web;

import dev.eliux.monumentaitemdictionary.util.Styles;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class WebManager {

    public static void manageRequestsAsynchronous(Runnable onSuccess, Runnable onFailure, WebRequest... requests) {
        ChatHud chat = MinecraftClient.getInstance().inGameHud.getChatHud();

        new Thread(() -> {
            try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
                List<CompletableFuture<HttpResponse<String>>> futures = new ArrayList<>(requests.length);

                for (WebRequest request : requests) {
                    CompletableFuture<HttpResponse<String>> future = client.sendAsync(
                            HttpRequest.newBuilder().GET().uri(URI.create(request.url)).build(),
                            HttpResponse.BodyHandlers.ofString()).orTimeout(60, TimeUnit.SECONDS);
                    futures.add(future);
                    request.future = future;
                }

                CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).whenComplete((unused, throwable) -> {
                    if (throwable == null) {
                        onSuccess.run();
                        chat.addMessage(Text.literal("Monumenta Item Dictionary data request is finished.").setStyle(Styles.GREEN));
                    }
                    else {
                        if (throwable instanceof CompletionException e) {
                            switch (e.getCause()) {
                                case InterruptedException ignored -> {
                                    chat.addMessage(Text.literal("Monumenta Item Dictionary data request was interrupted.").setStyle(Styles.RED));
                                }
                                case ExecutionException ignored -> {
                                    chat.addMessage(Text.literal("An error occurred during an Monumenta Item Dictionary data request.").setStyle(Styles.RED));
                                    e.printStackTrace();
                                }
                                case TimeoutException ignored -> {
                                    chat.addMessage(Text.literal("Monumenta Item Dictionary data request timed out, API might be unreachable. Try again later.").setStyle(Styles.RED));
                                }
                                case HttpTimeoutException ignored -> {
                                    chat.addMessage(Text.literal("Monumenta Item Dictionary data request timed out, API might be unreachable. Try again later.").setStyle(Styles.RED));
                                }
                                default -> {
                                    chat.addMessage(Text.literal("Monumenta Item Dictionary data request failed: unexpected error.").setStyle(Styles.RED));
                                    e.printStackTrace();
                                }
                            }
                        }
                        else {
                            chat.addMessage(Text.literal("Monumenta Item Dictionary data request failed: unexpected error.").setStyle(Styles.RED));
                            throwable.printStackTrace();
                        }
                        onFailure.run();
                    }
                });
                return;
            }
            catch (Exception e) {
                chat.addMessage(Text.literal("Monumenta Item Dictionary data request failed: unexpected error.").setStyle(Styles.RED));
                e.printStackTrace();
            }
            onFailure.run();
        }).start();
    }
}