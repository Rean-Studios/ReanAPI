package net.reanstudios.database.impl;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.logging.Logger;

public final class MongoProvider {

    private static final Logger LOGGER = Logger.getLogger(MongoProvider.class.getName());

    private final String uri;
    private final String databaseName;
    private final ExecutorService executor;

    private @Nullable MongoClient client;
    private @Nullable MongoDatabase database;

    public MongoProvider(final @NotNull String uri, final @NotNull String databaseName) {
        this.uri = uri;
        this.databaseName = databaseName;
        this.executor = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() / 2), runnable -> {
            final Thread t = new Thread(runnable, "ReanAPI-Mongo");
            t.setDaemon(true);
            return t;
        });
    }

    public void connect() {
        this.client = MongoClients.create(uri);
        this.database = client.getDatabase(databaseName);
    }

    public void disconnect() {
        executor.shutdown();
        if (client != null) client.close();
    }

    public boolean isConnected() {
        return client != null && database != null;
    }

    public @NotNull MongoDatabase database() {
        if (database == null) throw new IllegalStateException("MongoDB not connected");
        return database;
    }

    public @NotNull MongoCollection<Document> collection(final @NotNull String name) {
        return database().getCollection(name);
    }

    public @NotNull CompletableFuture<Void> runAsync(final @NotNull Consumer<MongoDatabase> task) {
        return CompletableFuture.runAsync(() -> task.accept(database()), executor)
                .exceptionally(ex -> {
                    LOGGER.severe("Mongo task failed: " + ex.getMessage());
                    return null;
                });
    }

    public <T> @NotNull CompletableFuture<T> supplyAsync(final @NotNull Function<MongoDatabase, T> task) {
        return CompletableFuture.supplyAsync(() -> task.apply(database()), executor);
    }
}
