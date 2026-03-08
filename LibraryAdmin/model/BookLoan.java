package model;

/**
 * Номын зээлийн модел (Admin App)
 * Backend-ын BookLoan entity-тэй адил бүтэцтэй.
 */
public class BookLoan {
  private String id;
  private String userId;
  private String bookId;
  private String userName;
  private String bookTitle;
  private String borrowDate;
  private String dueDate;
  private String returnDate;
  private String status; // BORROWED, RETURNED, OVERDUE

  public BookLoan() {
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getUserId() {
    return userId;
  }

  public String getBookId() {
    return bookId;
  }

  public String getUserName() {
    return userName;
  }

  public String getBookTitle() {
    return bookTitle;
  }

  public String getBorrowDate() {
    return borrowDate;
  }

  public String getDueDate() {
    return dueDate;
  }

  public String getReturnDate() {
    return returnDate;
  }

  public String getStatus() {
    return status;
  }

  // Setters
  public void setId(String id) {
    this.id = id;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public void setBookId(String bookId) {
    this.bookId = bookId;
  }

  public void setUserName(String userName) {
    this.userName = userName;
  }

  public void setBookTitle(String bookTitle) {
    this.bookTitle = bookTitle;
  }

  public void setBorrowDate(String borrowDate) {
    this.borrowDate = borrowDate;
  }

  public void setDueDate(String dueDate) {
    this.dueDate = dueDate;
  }

  public void setReturnDate(String returnDate) {
    this.returnDate = returnDate;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  @Override
  public String toString() {
    return bookTitle + " - " + userName + " (" + status + ")";
  }
}
