package model;

/**
 * Номын модел (Admin App)
 * Backend-ын Book entity-тэй адил бүтэцтэй.
 */
public class Book {
  private String id;
  private String title;
  private String author;
  private String isbn;
  private int publishYear;
  private String language;
  private int stock;
  private String subject;
  private String imageUrl;
  private String description;

  public Book() {
  }

  public Book(String title, String author, String isbn, int publishYear,
      String language, int stock, String subject, String imageUrl, String description) {
    this.title = title;
    this.author = author;
    this.isbn = isbn;
    this.publishYear = publishYear;
    this.language = language;
    this.stock = stock;
    this.subject = subject;
    this.imageUrl = imageUrl;
    this.description = description;
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getAuthor() {
    return author;
  }

  public String getIsbn() {
    return isbn;
  }

  public int getPublishYear() {
    return publishYear;
  }

  public String getLanguage() {
    return language;
  }

  public int getStock() {
    return stock;
  }

  public String getSubject() {
    return subject;
  }

  public String getImageUrl() {
    return imageUrl;
  }

  public String getDescription() {
    return description;
  }

  // Setters
  public void setId(String id) {
    this.id = id;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public void setIsbn(String isbn) {
    this.isbn = isbn;
  }

  public void setPublishYear(int publishYear) {
    this.publishYear = publishYear;
  }

  public void setLanguage(String language) {
    this.language = language;
  }

  public void setStock(int stock) {
    this.stock = stock;
  }

  public void setSubject(String subject) {
    this.subject = subject;
  }

  public void setImageUrl(String imageUrl) {
    this.imageUrl = imageUrl;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  @Override
  public String toString() {
    return title + " - " + author;
  }
}
