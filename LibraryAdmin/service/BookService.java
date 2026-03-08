package service;

import model.Book;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class BookService {
  private static final String API_BASE_URL = "http://localhost:8080/api/books";

  /**
   * 1. Бүх номуудыг авах
   */
  public List<Book> getAllBooks() throws Exception {
    URL url = new URL(API_BASE_URL + "/all");
    return executeGetRequest(url);
  }

  /**
   * 2. Номын нэрээр хайх
   */
  public List<Book> searchByTitle(String title) throws Exception {
    String encodedTitle = java.net.URLEncoder.encode(title, StandardCharsets.UTF_8.name());
    URL url = new URL(API_BASE_URL + "/search/title?title=" + encodedTitle);
    return executeGetRequest(url);
  }

  /**
   * 3. Сэдвээр хайх
   */
  public List<Book> searchBySubject(String subject) throws Exception {
    String encodedSubject = java.net.URLEncoder.encode(subject, StandardCharsets.UTF_8.name());
    URL url = new URL(API_BASE_URL + "/search/subject?subject=" + encodedSubject);
    return executeGetRequest(url);
  }

  /**
   * 4. Оноор хайх
   */
  public List<Book> searchByYear(int year) throws Exception {
    URL url = new URL(API_BASE_URL + "/search/year?year=" + year);
    return executeGetRequest(url);
  }

  /**
   * 5. Үлдэгдэлтэй номууд
   */
  public List<Book> getStockBooks() throws Exception {
    URL url = new URL(API_BASE_URL + "/stock");
    return executeGetRequest(url);
  }

  /**
   * 6. Монгол хэл дээрх номын тоо
   */
  public int countMongolianBooks() throws Exception {
    URL url = new URL(API_BASE_URL + "/count/mongolian");
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");

    int responseCode = conn.getResponseCode();
    if (responseCode == 200) {
      BufferedReader in = new BufferedReader(
          new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
      StringBuilder response = new StringBuilder();
      String line;
      while ((line = in.readLine()) != null) {
        response.append(line);
      }
      in.close();
      conn.disconnect();

      try {
        JSONObject json = new JSONObject(response.toString());
        return json.optInt("count", 0);
      } catch (Exception e) {
        return Integer.parseInt(response.toString().trim());
      }
    } else {
      conn.disconnect();
      throw new Exception("Failed to get count: " + responseCode);
    }
  }

  /**
   * 7. Зохиогчоор хайх
   */
  public List<Book> searchByAuthor(String author) throws Exception {
    String encodedAuthor = java.net.URLEncoder.encode(author, StandardCharsets.UTF_8.name());
    URL url = new URL(API_BASE_URL + "/search/author?author=" + encodedAuthor);
    return executeGetRequest(url);
  }

  /**
   * Шинэ ном нэмэх
   */
  public boolean addBook(Book book) throws Exception {
    URL url = new URL(API_BASE_URL + "/add");
    return executePostRequest(url, bookToJson(book));
  }

  /**
   * Ном засварлах
   */
  public boolean updateBook(Book book) throws Exception {
    URL url = new URL(API_BASE_URL + "/" + book.getId());
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("PUT");
    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
    conn.setDoOutput(true);

    JSONObject json = bookToJson(book);
    json.put("id", book.getId());

    try (OutputStreamWriter writer = new OutputStreamWriter(
        conn.getOutputStream(), StandardCharsets.UTF_8)) {
      writer.write(json.toString());
      writer.flush();
    }

    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  /**
   * Ном устгах
   */
  public boolean deleteBook(String id) throws Exception {
    URL url = new URL(API_BASE_URL + "/" + id);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("DELETE");

    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  // Helper methods
  private List<Book> executeGetRequest(URL url) throws Exception {
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");

    int responseCode = conn.getResponseCode();
    if (responseCode == 200) {
      BufferedReader in = new BufferedReader(
          new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
      StringBuilder response = new StringBuilder();
      String line;
      while ((line = in.readLine()) != null) {
        response.append(line);
      }
      in.close();
      conn.disconnect();

      return parseJsonArrayToBooks(new JSONArray(response.toString()));
    } else {
      conn.disconnect();
      throw new Exception("Request failed: " + responseCode);
    }
  }

  private boolean executePostRequest(URL url, JSONObject json) throws Exception {
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("POST");
    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
    conn.setDoOutput(true);

    try (OutputStreamWriter writer = new OutputStreamWriter(
        conn.getOutputStream(), StandardCharsets.UTF_8)) {
      writer.write(json.toString());
      writer.flush();
    }

    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  private List<Book> parseJsonArrayToBooks(JSONArray jsonArray) {
    List<Book> books = new ArrayList<>();
    for (int i = 0; i < jsonArray.length(); i++) {
      JSONObject json = jsonArray.getJSONObject(i);
      Book book = new Book();

      if (json.has("id") && !json.isNull("id")) {
        book.setId(json.getString("id"));
      }
      book.setTitle(json.optString("title", ""));
      book.setAuthor(json.optString("author", ""));
      book.setIsbn(json.optString("isbn", ""));
      book.setPublishYear(json.optInt("publishYear", 0));
      book.setLanguage(json.optString("language", ""));
      book.setStock(json.optInt("stock", 0));
      book.setSubject(json.optString("subject", ""));
      book.setImageUrl(json.optString("imageUrl", ""));
      book.setDescription(json.optString("description", ""));

      books.add(book);
    }
    return books;
  }

  private JSONObject bookToJson(Book book) {
    JSONObject json = new JSONObject();
    json.put("title", book.getTitle());
    json.put("author", book.getAuthor());
    json.put("isbn", book.getIsbn());
    json.put("publishYear", book.getPublishYear());
    json.put("language", book.getLanguage());
    json.put("stock", book.getStock());
    json.put("subject", book.getSubject());
    if (book.getImageUrl() != null && !book.getImageUrl().isEmpty()) {
      json.put("imageUrl", book.getImageUrl());
    }
    if (book.getDescription() != null && !book.getDescription().isEmpty()) {
      json.put("description", book.getDescription());
    }
    return json;
  }
}
