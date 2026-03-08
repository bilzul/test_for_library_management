package model;

/**
 * Хэрэглэгчийн модел (Admin App)
 * Backend-ын User entity-тэй адил бүтэцтэй.
 */
public class User {
  private String id;
  private String studentCode;
  private String username;
  private String fullName;
  private String email;
  private String password;
  private UserRole role;
  private String createdAt;

  public enum UserRole {
    STUDENT, ADMIN
  }

  public User() {
  }

  // Getters
  public String getId() {
    return id;
  }

  public String getStudentCode() {
    return studentCode;
  }

  public String getUsername() {
    return username;
  }

  public String getFullName() {
    return fullName;
  }

  public String getEmail() {
    return email;
  }

  public String getPassword() {
    return password;
  }

  public UserRole getRole() {
    return role;
  }

  public String getCreatedAt() {
    return createdAt;
  }

  // Setters
  public void setId(String id) {
    this.id = id;
  }

  public void setStudentCode(String studentCode) {
    this.studentCode = studentCode;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public void setRole(UserRole role) {
    this.role = role;
  }

  public void setCreatedAt(String createdAt) {
    this.createdAt = createdAt;
  }

  @Override
  public String toString() {
    return studentCode + " - " + fullName + " (" + username + ")";
  }
}
