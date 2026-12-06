package com.xring.vtxsupport;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class VTXClient {
    private static final String API = "https://xsmmc.caldson.us.ci/api";
    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private VTXClient() {}

    private static JsonObject post(String path, JsonObject body, String token) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(API + path))
            .header("content-type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString()));
        if (token != null) builder.header("authorization", "Bearer " + token);
        HttpResponse<String> response = HTTP.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
        if (response.statusCode() / 100 != 2) throw new IllegalStateException(json.has("message") ? json.get("message").getAsString() : "HTTP " + response.statusCode());
        return json;
    }

    private static String login(String login, String password) throws Exception {
        JsonObject body = new JsonObject();
        body.addProperty("login", login);
        body.addProperty("password", password);
        return post("/login", body, null).get("token").getAsString();
    }

    public static void pay(String login, String password, String amount, String description) throws Exception {
        String token = login(login, password);
        JsonObject body = new JsonObject();
        body.addProperty("type", "payment");
        body.addProperty("amount", amount);
        body.addProperty("party", "Minecraft Bank");
        body.addProperty("description", description);
        body.addProperty("name", "Minecraft Bank");
        body.addProperty("password", password);
        post("/me/trades", body, token);
    }

    public static void credit(String login, String password, String amount) throws Exception {
        String token = login(login, password);
        JsonObject body = new JsonObject();
        body.addProperty("type", "receipt");
        body.addProperty("amount", amount);
        body.addProperty("party", "Minecraft Bank");
        body.addProperty("description", "ATM 提现");
        body.addProperty("name", "Minecraft Bank");
        post("/me/trades", body, token);
    }
}
