/*
 * SPDX-FileCopyrightText: © 2024 Gregory Higgins
 * SPDX-License-Identifier: AGPL-3.0-only
 */

package com.telamin.mongoose.example.pnl.server;


// docs:start example-app-integration-tutorial
public class PnlExampleMain {

    public static final String EOB_TRADE_KEY = "eob";
    public static final String INPUT_TRADES_JSONL = "./data-in/trades.jsonl";
    public static final String INPUT_MID_RATE_JSONL = "./data-in/midRate.jsonl";
    public static final String OUTPUT_PNL_SUMMARY_JSONL = "./data-out/pnl-summary.jsonl";

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--demo")) {
            runDemo(java.nio.file.Path.of(args[1]));
            return;
        }
        if (args.length != 0) throw new IllegalArgumentException("Usage: PnlExampleMain [--demo EMPTY_DIRECTORY]");
        java.nio.file.Files.createDirectories(java.nio.file.Path.of("data-in"));
        var calculator = new PnlCalculationServer().startPnlCalculationServer();
        try {
            var generator = new DataGeneratorServer().startFilePublish();
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                generator.stop();
                calculator.stop();
            }));
        } catch (RuntimeException | Error failure) {
            calculator.stop();
            throw failure;
        }
    }

    /** Deterministic file-feed variant: 100 EUR at 1.2 USD minus 110 USD = 10 USD. */
    private static void runDemo(java.nio.file.Path directory) throws Exception {
        java.nio.file.Files.createDirectories(directory);
        try (var files = java.nio.file.Files.list(directory)) {
            if (files.findAny().isPresent()) throw new IllegalArgumentException("Demo directory must be empty");
        }
        var input = java.nio.file.Files.createDirectories(directory.resolve("data-in"));
        var rate = new com.telamin.mongoose.example.pnl.events.MidPrice(com.telamin.mongoose.example.pnl.refdata.RefData.symbolEURUSD, 1.2);
        var trade = new com.telamin.mongoose.example.pnl.events.Trade(com.telamin.mongoose.example.pnl.refdata.RefData.symbolEURUSD, 1, 100, -110);
        java.nio.file.Files.writeString(input.resolve("midRate.jsonl"), com.telamin.mongoose.example.pnl.helper.DataMappers.toJson(rate) + "\n");
        java.nio.file.Files.writeString(input.resolve("trades.jsonl"), com.telamin.mongoose.example.pnl.helper.DataMappers.toJson(trade) + "\n");
        var server = new PnlCalculationServer().startPnlCalculationServer(directory);
        var output = directory.resolve("data-out/pnl-summary.jsonl");
        String result = null;
        try {
            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
            while (result == null && System.nanoTime() < deadline) {
                if (java.nio.file.Files.exists(output)) {
                    String text = java.nio.file.Files.readString(output);
                    int newline = text.lastIndexOf('\n');
                    if (newline >= 0) for (String line : text.substring(0, newline).split("\n")) {
                        var json = com.telamin.mongoose.example.pnl.helper.DataMappers.objectMapper.readTree(line);
                        if (json.path("pnl").isNumber() && Math.abs(json.path("pnl").asDouble() - 10) < 1e-9) result = line;
                    }
                }
                if (result == null) Thread.sleep(5);
            }
            if (result == null) throw new IllegalStateException("No expected demo PnL result before timeout");
        } finally { server.stop(); }
        System.out.println("DEMO summary: " + result);
    }
}
// docs:end example-app-integration-tutorial
