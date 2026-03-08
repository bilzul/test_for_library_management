package service;

import model.BookLoan;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Зээлийн сервис (Admin App)
 * Backend-ын /api/loans endpoint-руу хүсэлт илгээнэ.
 */
public class LoanService {
  private static final String API_BASE_URL = "http://localhost:8080/api/loans";

  /** Бүх зээлүүд */
  public List<BookLoan> getAllLoans() throws Exception {
    URL url = new URL(API_BASE_URL + "/all");
    return executeGetRequest(url);
  }

  /** Идэвхтэй зээлүүд */
  public List<BookLoan> getActiveLoans() throws Exception {
    URL url = new URL(API_BASE_URL + "/active");
    return executeGetRequest(url);
  }

  /** Хугацаа хэтэрсэн зээлүүд */
  public List<BookLoan> getOverdueLoans() throws Exception {
    URL url = new URL(API_BASE_URL + "/overdue");
    return executeGetRequest(url);
  }

  /** Ном буцаах */
  public boolean returnBook(String loanId) throws Exception {
    URL url = new URL(API_BASE_URL + "/return/" + loanId);
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("POST");
    int responseCode = conn.getResponseCode();
    conn.disconnect();
    return responseCode == 200;
  }

  /** Статистик */
  public Map<String, Object> getStats() throws Exception {
    URL url = new URL(API_BASE_URL + "/stats");
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");

    int responseCode = conn.getResponseCode();
    if (responseCode == 200) {
      String response = readResponse(conn);
      conn.disconnect();
      JSONObject json = new JSONObject(response);
      Map<String, Object> stats = new HashMap<>();
      stats.put("totalLoans", json.optInt("totalLoans", 0));
      stats.put("activeLoans", json.optInt("activeLoans", 0));
      stats.put("returnedLoans", json.optInt("returnedLoans", 0));
      stats.put("overdueLoans", json.optInt("overdueLoans", 0));
      stats.put("totalBooks", json.optInt("totalBooks", 0));
      stats.put("totalUsers", json.optInt("totalUsers", 0));
      return stats;
    } else {
      conn.disconnect();
      throw new Exception("Статистик авахад алдаа: " + responseCode);
    }
  }

  private List<BookLoan> executeGetRequest(URL url) throws Exception {
    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
    conn.setRequestMethod("GET");
    conn.setRequestProperty("Accept", "application/json");

    int responseCode = conn.getResponseCode();
    if (responseCode == 200) {
      String response = readResponse(conn);
      conn.disconnect();
      return parseLoans(new JSONArray(response));
    } else {
      conn.disconnect();
      throw new Exception("Алдаа: " + responseCode);
    }
  }

  private List<BookLoan> parseLoans(JSONArray jsonArray) {
    List<BookLoan> loans = new ArrayList<>();
    for (int i = 0; i < jsonArray.length(); i++) {
      JSONObject json = jsonArray.getJSONObject(i);
      BookLoan loan = new BookLoan();
      loan.setId(json.optString("id", ""));
      loan.setUserId(json.optString("userId", ""));
      loan.setBookId(json.optString("bookId", ""));
      loan.setUserName(json.optString("userName", ""));
      loan.setBookTitle(json.optString("bookTitle", ""));
      loan.setBorrowDate(json.optString("borrowDate", ""));
      loan.setDueDate(json.optString("dueDate", ""));
      loan.setReturnDate(json.optString("returnDate", ""));
      loan.setStatus(json.optString("status", ""));
      loans.add(loan);
    }
    return loans;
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
