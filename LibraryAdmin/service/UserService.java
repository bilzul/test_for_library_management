package service;

import model.User;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Хэрэглэгчийн сервис (Admin App)
 * Backend-ын /api/users endpoint-руу хүсэлт илгээнэ.
 */
public class UserService {
  private static final String API_BASE_URL = "http://localhost:8080/api/users";

  /** Бүх хэрэглэгчдийг авах */
  public List<User> getAllUsers() throws Exception {
    URL url = new URL(API_BASE_URL);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");

    int responseCode = conn.getResponseCode();
    if (responseCode == 200) {
      String response = readResponse(conn);
      conn.disconnect();
      return parseUsers(new JSONArray(response));
    } else {
      conn.disconnect();
      throw new Exception("Хэрэглэгч авахад алдаа: " + responseCode);
    }
  }

  /** Хэрэглэгч устгах */
  public boolean deleteUser(String id) throws Exception {
    URL url = new URL(API_BASE_URL + "/" + id);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("DELETE");
    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  /** Хэрэглэгч шинэчлэх */
  public boolean updateUser(String id, User user) throws Exception {
    URL url = new URL(API_BASE_URL + "/" + id);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("PUT");
    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
    conn.setDoOutput(true);

    JSONObject json = new JSONObject();
    json.put("studentCode", user.getStudentCode());
    json.put("username", user.getUsername());
    json.put("fullName", user.getFullName());
    json.put("email", user.getEmail());
    json.put("role", user.getRole().name());

    try (OutputStreamWriter writer = new OutputStreamWriter(
        conn.getOutputStream(), StandardCharsets.UTF_8)) {
      writer.write(json.toString());
      writer.flush();
    }

    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  private List<User> parseUsers(JSONArray jsonArray) {
    List<User> users = new ArrayList<>();
    for (int i = 0; i < jsonArray.length(); i++) {
      JSONObject json = jsonArray.getJSONObject(i);
      User user = new User();
      user.setId(json.optString("id", ""));
      user.setStudentCode(json.optString("studentCode", ""));
      user.setUsername(json.optString("username", ""));
      user.setFullName(json.optString("fullName", ""));
      user.setEmail(json.optString("email", ""));
      String roleStr = json.optString("role", "STUDENT");
      try {
        user.setRole(User.UserRole.valueOf(roleStr));
      } catch (IllegalArgumentException e) {
        user.setRole(User.UserRole.STUDENT);
      }
      user.setCreatedAt(json.optString("createdAt", ""));
      users.add(user);
    }
    return users;
  }

  private String readResponse(HttpURLConnection conn) throws Exception {
    BufferedReader in = new BufferedReader(
        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
    StringBuilder response = new StringBuilder();
    String line;
    while ((line = in.readLine()) != null) {
      response.append(line);
    }
    in.close();
    return response.toString();
  }
}
