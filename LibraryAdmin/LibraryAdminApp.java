import model.Book;
import model.BookLoan;
import model.User;
import service.BookService;
import service.UserService;
import service.LoanService;
import util.SSLUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Map;

/**
 * Цахим номын сангийн Админ панел (Java Swing)
 * MongoDB backend-тэй холбогдоно.
 */
public class LibraryAdminApp extends JFrame {
  // Өнгөний тогтмолууд
  private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
  private static final Color SUCCESS_COLOR = new Color(39, 174, 96);
  private static final Color DANGER_COLOR = new Color(231, 76, 60);
  private static final Color WARNING_COLOR = new Color(243, 156, 18);
  private static final Color DARK_BG = new Color(44, 62, 80);
  private static final Color LIGHT_BG = new Color(236, 240, 241);
  private static final Color WHITE = Color.WHITE;

  // Сервисүүд
  private BookService bookService;
  private UserService userService;
  private LoanService loanService;

  // Номын удирдлагын талбарууд
  private JTable bookTable;
  private DefaultTableModel tableModel;
  private JTextField titleField, authorField, isbnField, yearField,
      languageField, stockField, subjectField, imageUrlField, descriptionField, searchField;
  private JLabel idLabel, statusLabel, totalBooksLabel, stockLabel;
  private JButton addButton, updateButton, deleteButton, clearButton, searchButton;
  private String selectedBookId = null;

  // Зээлийн удирдлагын талбарууд
  private DefaultTableModel loanTableModel;
  private JTable loanTable;

  public LibraryAdminApp() {
    // SSL сертификатын шалгалтыг идэвхгүй болгох (хөгжүүлэлтийн орчинд)
    SSLUtil.disableSSLVerification();

    // Сервисүүдийг эхлүүлэх
    bookService = new BookService();
    userService = new UserService();
    loanService = new LoanService();

    setTitle("Сургуулийн цахим номын сан - Админ панел");
    setSize(1400, 800);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);

    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Үндсэн контейнер
    JPanel mainContainer = new JPanel(new BorderLayout(0, 0));
    mainContainer.setBackground(LIGHT_BG);

    JPanel headerPanel = createHeaderPanel();
    JPanel statusBar = createStatusBar(); // statusLabel-ийг эхлээд үүсгэх
    JPanel managementPanel = createManagementPanel();

    mainContainer.add(headerPanel, BorderLayout.NORTH);
    mainContainer.add(managementPanel, BorderLayout.CENTER);
    mainContainer.add(statusBar, BorderLayout.SOUTH);

    add(mainContainer);

    // Анхны өгөгдлийг ачаалах
    loadBooks();
  }

  /** Толгой хэсэг */
  private JPanel createHeaderPanel() {
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setBackground(DARK_BG);
    headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

    JLabel titleLabel = new JLabel("Сургуулийн цахим номын сан");
    titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
    titleLabel.setForeground(WHITE);

    JLabel subtitleLabel = new JLabel("Админ удирдлагын панел");
    subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    subtitleLabel.setForeground(new Color(189, 195, 199));

    JPanel leftPanel = new JPanel(new GridLayout(2, 1, 0, 5));
    leftPanel.setOpaque(false);
    leftPanel.add(titleLabel);
    leftPanel.add(subtitleLabel);

    totalBooksLabel = new JLabel("Нийт: 0");
    totalBooksLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    totalBooksLabel.setForeground(WARNING_COLOR);

    stockLabel = new JLabel("Нөөц: 0");
    stockLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    stockLabel.setForeground(SUCCESS_COLOR);

    JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
    rightPanel.setOpaque(false);
    rightPanel.add(totalBooksLabel);
    rightPanel.add(stockLabel);

    headerPanel.add(leftPanel, BorderLayout.WEST);
    headerPanel.add(rightPanel, BorderLayout.EAST);

    return headerPanel;
  }

  /** Үндсэн удирдлагын панел (табуудтай) */
  private JPanel createManagementPanel() {
    JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
    tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
    tabbedPane.setBackground(LIGHT_BG);

    tabbedPane.addTab("Номын удирдлага", createBookManagementPanel());
    tabbedPane.addTab("Хэрэглэгчид", createUserManagementPanel());
    tabbedPane.addTab("Зээлийн удирдлага", createLoanManagementPanel());
    tabbedPane.addTab("Статистик", createStatsPanel());

    JPanel container = new JPanel(new BorderLayout());
    container.setBackground(LIGHT_BG);
    container.add(tabbedPane, BorderLayout.CENTER);

    return container;
  }

  private JPanel createBookManagementPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(LIGHT_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    // Left side - Form
    JPanel formPanel = createModernFormPanel();

    // Right side - Table with search
    JPanel tablePanel = createModernTablePanel();

    JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formPanel, tablePanel);
    splitPane.setDividerLocation(450);
    splitPane.setBackground(LIGHT_BG);

    panel.add(splitPane, BorderLayout.CENTER);

    return panel;
  }

  /** Хэрэглэгчийн удирдлагын таб */
  private JPanel createUserManagementPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(LIGHT_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    // Цагаан дэвсгэртэй хүснэгтийн панел
    JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
    tableContainer.setBackground(WHITE);
    tableContainer.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)));

    // Толгой + хайлтын хэсэг
    JPanel topArea = new JPanel(new BorderLayout(0, 10));
    topArea.setBackground(WHITE);

    JPanel headerRow = new JPanel(new BorderLayout());
    headerRow.setBackground(WHITE);
    JLabel headerLabel = new JLabel("Хэрэглэгчийн удирдлага");
    headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    headerLabel.setForeground(DARK_BG);
    headerRow.add(headerLabel, BorderLayout.WEST);

    // Хайлтын мөр
    JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
    searchPanel.setBackground(WHITE);
    JLabel searchLabel = new JLabel("Хайх:");
    searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    JTextField userSearchField = createStyledTextField();
    JButton userSearchBtn = createModernButton("Хайх", PRIMARY_COLOR);
    JButton userShowAllBtn = createModernButton("Бүгдийг харах", new Color(52, 152, 219));
    JPanel searchBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    searchBtnPanel.setBackground(WHITE);
    searchBtnPanel.add(userSearchBtn);
    searchBtnPanel.add(userShowAllBtn);
    searchPanel.add(searchLabel, BorderLayout.WEST);
    searchPanel.add(userSearchField, BorderLayout.CENTER);
    searchPanel.add(searchBtnPanel, BorderLayout.EAST);

    topArea.add(headerRow, BorderLayout.NORTH);
    topArea.add(searchPanel, BorderLayout.SOUTH);

    // Хэрэглэгчийн хүснэгт
    String[] columnNames = { "ID", "Оюутны код", "Нэр", "Бүтэн нэр", "И-мэйл", "Үүрэг", "Бүртгүүлсэн" };
    DefaultTableModel userTableModel = new DefaultTableModel(columnNames, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    JTable userTable = new JTable(userTableModel);
    userTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    userTable.setRowHeight(30);
    userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    userTable.setSelectionBackground(new Color(52, 152, 219, 50));
    userTable.setSelectionForeground(DARK_BG);
    userTable.setShowVerticalLines(false);
    userTable.setIntercellSpacing(new Dimension(0, 1));

    // Толгойн стиль
    userTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    userTable.getTableHeader().setBackground(LIGHT_BG);
    userTable.getTableHeader().setForeground(Color.BLACK);
    userTable.getTableHeader().setReorderingAllowed(false);
    userTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
    userTable.getTableHeader().setOpaque(true);

    // Мөр бүрт өнгө солих
    userTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value,
          boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
          c.setBackground(row % 2 == 0 ? WHITE : LIGHT_BG);
        }
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return c;
      }
    });

    // Row sorter
    TableRowSorter<DefaultTableModel> userSorter = new TableRowSorter<>(userTableModel);
    userTable.setRowSorter(userSorter);

    // ID баганыг нуух
    userTable.getColumnModel().getColumn(0).setMinWidth(0);
    userTable.getColumnModel().getColumn(0).setMaxWidth(0);
    userTable.getColumnModel().getColumn(0).setPreferredWidth(0);

    JScrollPane scrollPane = new JScrollPane(userTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
    scrollPane.getViewport().setBackground(WHITE);

    // Хайлтын үйлдлүүд
    userSearchBtn.addActionListener(e -> {
      String text = userSearchField.getText().trim().toLowerCase();
      if (text.isEmpty()) {
        userSorter.setRowFilter(null);
      } else {
        userSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
      }
    });
    userSearchField.addActionListener(e -> userSearchBtn.doClick());
    userShowAllBtn.addActionListener(e -> {
      userSearchField.setText("");
      userSorter.setRowFilter(null);
    });

    // Товчнууд
    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    buttonsPanel.setBackground(WHITE);

    JButton refreshButton = createModernButton("Шинэчлэх", PRIMARY_COLOR);
    refreshButton.addActionListener(e -> loadUsers(userTableModel));

    JButton deleteUserButton = createModernButton("Устгах", DANGER_COLOR);
    deleteUserButton.addActionListener(e -> {
      int selectedRow = userTable.getSelectedRow();
      if (selectedRow == -1) {
        showWarning("Устгах хэрэглэгчээ сонгоно уу!");
        return;
      }
      int modelRow = userTable.convertRowIndexToModel(selectedRow);
      String userId = userTableModel.getValueAt(modelRow, 0).toString();
      String username = userTableModel.getValueAt(modelRow, 2).toString();

      int confirm = JOptionPane.showConfirmDialog(this,
          "\"" + username + "\" хэрэглэгчийг устгах уу?",
          "Баталгаажуулалт", JOptionPane.YES_NO_OPTION);

      if (confirm == JOptionPane.YES_OPTION) {
        deleteUser(userId, userTableModel);
      }
    });

    buttonsPanel.add(refreshButton);
    buttonsPanel.add(deleteUserButton);

    tableContainer.add(topArea, BorderLayout.NORTH);
    tableContainer.add(scrollPane, BorderLayout.CENTER);
    tableContainer.add(buttonsPanel, BorderLayout.SOUTH);

    panel.add(tableContainer, BorderLayout.CENTER);

    loadUsers(userTableModel);
    return panel;
  }

  /** Хэрэглэгчдийг ачаалах (UserService ашиглан) */
  private void loadUsers(DefaultTableModel userTableModel) {
    new SwingWorker<List<User>, Void>() {
      @Override
      protected List<User> doInBackground() throws Exception {
        statusLabel.setText("Хэрэглэгчдийг ачаалж байна...");
        return userService.getAllUsers();
      }

      @Override
      protected void done() {
        try {
          List<User> users = get();
          userTableModel.setRowCount(0);
          for (User user : users) {
            String roleText = user.getRole() == User.UserRole.ADMIN ? "Админ" : "Оюутан";
            userTableModel.addRow(new Object[] {
                user.getId(),
                user.getStudentCode(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                roleText,
                user.getCreatedAt()
            });
          }
          statusLabel.setText("Нийт " + users.size() + " хэрэглэгч");
        } catch (Exception e) {
          e.printStackTrace();
          statusLabel.setText("Хэрэглэгч ачаалахад алдаа гарлаа");
        }
      }
    }.execute();
  }

  /** Хэрэглэгч устгах (UserService ашиглан) */
  private void deleteUser(String userId, DefaultTableModel userTableModel) {
    new SwingWorker<Boolean, Void>() {
      @Override
      protected Boolean doInBackground() throws Exception {
        return userService.deleteUser(userId);
      }

      @Override
      protected void done() {
        try {
          if (get()) {
            showSuccess("Хэрэглэгч амжилттай устгагдлаа");
            loadUsers(userTableModel);
          } else {
            showError("Хэрэглэгч устгахад алдаа гарлаа");
          }
        } catch (Exception e) {
          showError("Алдаа: " + e.getMessage());
        }
      }
    }.execute();
  }

  /** Зээлийн удирдлагын таб */
  private JPanel createLoanManagementPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(LIGHT_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

    // Цагаан дэвсгэртэй хүснэгтийн панел
    JPanel tableContainer = new JPanel(new BorderLayout(0, 10));
    tableContainer.setBackground(WHITE);
    tableContainer.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)));

    // Толгой + хайлтын хэсэг
    JPanel topArea = new JPanel(new BorderLayout(0, 10));
    topArea.setBackground(WHITE);

    JPanel headerRow = new JPanel(new BorderLayout());
    headerRow.setBackground(WHITE);
    JLabel headerLabel = new JLabel("Зээлийн удирдлага");
    headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    headerLabel.setForeground(DARK_BG);
    headerRow.add(headerLabel, BorderLayout.WEST);

    // Хайлтын мөр
    JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
    searchPanel.setBackground(WHITE);
    JLabel searchLabel = new JLabel("Хайх:");
    searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
    JTextField loanSearchField = createStyledTextField();
    JButton loanSearchBtn = createModernButton("Хайх", PRIMARY_COLOR);
    JButton loanShowAllBtn = createModernButton("Бүгдийг харах", new Color(52, 152, 219));
    JPanel searchBtnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    searchBtnPanel.setBackground(WHITE);
    searchBtnPanel.add(loanSearchBtn);
    searchBtnPanel.add(loanShowAllBtn);
    searchPanel.add(searchLabel, BorderLayout.WEST);
    searchPanel.add(loanSearchField, BorderLayout.CENTER);
    searchPanel.add(searchBtnPanel, BorderLayout.EAST);

    topArea.add(headerRow, BorderLayout.NORTH);
    topArea.add(searchPanel, BorderLayout.SOUTH);

    // Зээлийн хүснэгт
    String[] columns = { "ID", "Оюутан", "Номын нэр", "Авсан огноо", "Хугацаа", "Буцаасан", "Төлөв" };
    loanTableModel = new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    loanTable = new JTable(loanTableModel);
    loanTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    loanTable.setRowHeight(30);
    loanTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    loanTable.setSelectionBackground(new Color(52, 152, 219, 50));
    loanTable.setSelectionForeground(DARK_BG);
    loanTable.setShowVerticalLines(false);
    loanTable.setIntercellSpacing(new Dimension(0, 1));

    // Толгойн стиль
    loanTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    loanTable.getTableHeader().setBackground(LIGHT_BG);
    loanTable.getTableHeader().setForeground(Color.BLACK);
    loanTable.getTableHeader().setReorderingAllowed(false);
    loanTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
    loanTable.getTableHeader().setOpaque(true);

    // Мөр бүрт өнгө солих (Төлөв баганад өнгө тусгай)
    loanTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value,
          boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
          c.setBackground(row % 2 == 0 ? WHITE : LIGHT_BG);
          c.setForeground(Color.BLACK);
          // Төлөв баганыг өнгөтэй, тод болгох
          int modelCol = table.convertColumnIndexToModel(column);
          if (modelCol == 6 && value != null) {
            String status = value.toString();
            if (status.equals("Зээлсэн")) {
              c.setForeground(WARNING_COLOR);
            } else if (status.equals("Буцаасан")) {
              c.setForeground(SUCCESS_COLOR);
            } else if (status.equals("Хугацаа хэтэрсэн")) {
              c.setForeground(DANGER_COLOR);
            }
            setFont(getFont().deriveFont(Font.BOLD));
          }
        }
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return c;
      }
    });

    // Row sorter
    TableRowSorter<DefaultTableModel> loanSorter = new TableRowSorter<>(loanTableModel);
    loanTable.setRowSorter(loanSorter);

    // ID баганыг нуух
    loanTable.getColumnModel().getColumn(0).setMinWidth(0);
    loanTable.getColumnModel().getColumn(0).setMaxWidth(0);
    loanTable.getColumnModel().getColumn(0).setPreferredWidth(0);

    JScrollPane scrollPane = new JScrollPane(loanTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
    scrollPane.getViewport().setBackground(WHITE);

    // Хайлтын үйлдлүүд
    loanSearchBtn.addActionListener(e -> {
      String text = loanSearchField.getText().trim().toLowerCase();
      if (text.isEmpty()) {
        loanSorter.setRowFilter(null);
      } else {
        loanSorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
      }
    });
    loanSearchField.addActionListener(e -> loanSearchBtn.doClick());
    loanShowAllBtn.addActionListener(e -> {
      loanSearchField.setText("");
      loanSorter.setRowFilter(null);
    });

    // Товчнууд
    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    buttonsPanel.setBackground(WHITE);

    JButton allLoansBtn = createModernButton("Бүх зээл", PRIMARY_COLOR);
    allLoansBtn.addActionListener(e -> loadAllLoans());

    JButton activeLoansBtn = createModernButton("Идэвхтэй", WARNING_COLOR);
    activeLoansBtn.addActionListener(e -> loadActiveLoans());

    JButton overdueLoansBtn = createModernButton("Хугацаа хэтэрсэн", DANGER_COLOR);
    overdueLoansBtn.addActionListener(e -> loadOverdueLoans());

    JButton returnBtn = createModernButton("Буцаах", SUCCESS_COLOR);
    returnBtn.addActionListener(e -> {
      int selectedRow = loanTable.getSelectedRow();
      if (selectedRow == -1) {
        showWarning("Буцаах зээлийг сонгоно уу!");
        return;
      }
      int modelRow = loanTable.convertRowIndexToModel(selectedRow);
      String loanId = loanTableModel.getValueAt(modelRow, 0).toString();
      String status = loanTableModel.getValueAt(modelRow, 6).toString();
      if (status.equals("Буцаасан")) {
        showWarning("Энэ ном аль хэдийн буцаагдсан!");
        return;
      }
      returnLoan(loanId);
    });

    buttonsPanel.add(allLoansBtn);
    buttonsPanel.add(activeLoansBtn);
    buttonsPanel.add(overdueLoansBtn);
    buttonsPanel.add(returnBtn);

    tableContainer.add(topArea, BorderLayout.NORTH);
    tableContainer.add(scrollPane, BorderLayout.CENTER);
    tableContainer.add(buttonsPanel, BorderLayout.SOUTH);

    panel.add(tableContainer, BorderLayout.CENTER);

    loadAllLoans();
    return panel;
  }

  /** Бүх зээлүүд */
  private void loadAllLoans() {
    new SwingWorker<List<BookLoan>, Void>() {
      @Override
      protected List<BookLoan> doInBackground() throws Exception {
        statusLabel.setText("Зээлүүдийг ачаалж байна...");
        return loanService.getAllLoans();
      }

      @Override
      protected void done() {
        try {
          loadLoansToTable(get());
        } catch (Exception e) {
          statusLabel.setText("Зээл ачаалахад алдаа");
        }
      }
    }.execute();
  }

  /** Идэвхтэй зээлүүд */
  private void loadActiveLoans() {
    new SwingWorker<List<BookLoan>, Void>() {
      @Override
      protected List<BookLoan> doInBackground() throws Exception {
        return loanService.getActiveLoans();
      }

      @Override
      protected void done() {
        try {
          loadLoansToTable(get());
        } catch (Exception e) {
          statusLabel.setText("Алдаа");
        }
      }
    }.execute();
  }

  /** Хугацаа хэтэрсэн зээлүүд */
  private void loadOverdueLoans() {
    new SwingWorker<List<BookLoan>, Void>() {
      @Override
      protected List<BookLoan> doInBackground() throws Exception {
        return loanService.getOverdueLoans();
      }

      @Override
      protected void done() {
        try {
          loadLoansToTable(get());
        } catch (Exception e) {
          statusLabel.setText("Алдаа");
        }
      }
    }.execute();
  }

  /** Зээлүүдийг хүснэгтэд ачаалах */
  private void loadLoansToTable(List<BookLoan> loans) {
    loanTableModel.setRowCount(0);
    for (BookLoan loan : loans) {
      String statusText;
      switch (loan.getStatus()) {
        case "BORROWED":
          statusText = "Зээлсэн";
          break;
        case "RETURNED":
          statusText = "Буцаасан";
          break;
        case "OVERDUE":
          statusText = "Хугацаа хэтэрсэн";
          break;
        default:
          statusText = loan.getStatus();
      }
      loanTableModel.addRow(new Object[] {
          loan.getId(),
          loan.getUserName(),
          loan.getBookTitle(),
          loan.getBorrowDate(),
          loan.getDueDate(),
          loan.getReturnDate() != null ? loan.getReturnDate() : "-",
          statusText
      });
    }
    statusLabel.setText("Нийт " + loans.size() + " зээл");
  }

  /** Ном буцаах */
  private void returnLoan(String loanId) {
    new SwingWorker<Boolean, Void>() {
      @Override
      protected Boolean doInBackground() throws Exception {
        return loanService.returnBook(loanId);
      }

      @Override
      protected void done() {
        try {
          if (get()) {
            showSuccess("Ном амжилттай буцаагдлаа!");
            loadAllLoans();
          } else {
            showError("Буцаахад алдаа гарлаа");
          }
        } catch (Exception e) {
          showError("Алдаа: " + e.getMessage());
        }
      }
    }.execute();
  }

  /** Статистик таб */
  private JPanel createStatsPanel() {
    JPanel panel = new JPanel(new BorderLayout(15, 15));
    panel.setBackground(LIGHT_BG);
    panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

    JLabel headerLabel = new JLabel("Системийн статистик");
    headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
    headerLabel.setForeground(DARK_BG);

    // Статистик картууд
    JPanel cardsPanel = new JPanel(new GridLayout(2, 3, 20, 20));
    cardsPanel.setBackground(LIGHT_BG);

    JLabel totalBooksCard = createStatCard("Нийт номнууд", "0", PRIMARY_COLOR);
    JLabel totalUsersCard = createStatCard("Нийт хэрэглэгчид", "0", new Color(142, 68, 173));
    JLabel totalLoansCard = createStatCard("Нийт зээл", "0", WARNING_COLOR);
    JLabel activeLoansCard = createStatCard("Идэвхтэй зээл", "0", new Color(52, 152, 219));
    JLabel returnedLoansCard = createStatCard("Буцаасан зээл", "0", SUCCESS_COLOR);
    JLabel overdueLoansCard = createStatCard("Хугацаа хэтэрсэн", "0", DANGER_COLOR);

    cardsPanel.add(totalBooksCard);
    cardsPanel.add(totalUsersCard);
    cardsPanel.add(totalLoansCard);
    cardsPanel.add(activeLoansCard);
    cardsPanel.add(returnedLoansCard);
    cardsPanel.add(overdueLoansCard);

    // Шинэчлэх товч
    JButton refreshBtn = createModernButton("Статистик шинэчлэх", PRIMARY_COLOR);
    refreshBtn.addActionListener(e -> {
      new SwingWorker<Map<String, Object>, Void>() {
        @Override
        protected Map<String, Object> doInBackground() throws Exception {
          return loanService.getStats();
        }

        @Override
        protected void done() {
          try {
            Map<String, Object> stats = get();
            totalBooksCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Нийт номнууд</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("totalBooks") + "</div></div></html>");
            totalUsersCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Нийт хэрэглэгчид</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("totalUsers") + "</div></div></html>");
            totalLoansCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Нийт зээл</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("totalLoans") + "</div></div></html>");
            activeLoansCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Идэвхтэй зээл</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("activeLoans") + "</div></div></html>");
            returnedLoansCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Буцаасан зээл</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("returnedLoans") + "</div></div></html>");
            overdueLoansCard.setText("<html><div style='text-align:center;padding:15px'>"
                + "<div style='font-size:12px;color:gray'>Хугацаа хэтэрсэн</div>"
                + "<div style='font-size:28px;font-weight:bold'>" + stats.get("overdueLoans") + "</div></div></html>");
            statusLabel.setText("Статистик шинэчлэгдлээ");
          } catch (Exception e) {
            showError("Статистик авахад алдаа: " + e.getMessage());
          }
        }
      }.execute();
    });

    JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    refreshPanel.setBackground(LIGHT_BG);
    refreshPanel.add(refreshBtn);

    JPanel topPanel = new JPanel(new BorderLayout());
    topPanel.setBackground(LIGHT_BG);
    topPanel.add(headerLabel, BorderLayout.NORTH);
    topPanel.add(Box.createVerticalStrut(20), BorderLayout.CENTER);

    panel.add(topPanel, BorderLayout.NORTH);
    panel.add(cardsPanel, BorderLayout.CENTER);
    panel.add(refreshPanel, BorderLayout.SOUTH);

    // Автомат ачаалах
    SwingUtilities.invokeLater(() -> refreshBtn.doClick());

    return panel;
  }

  /** Статистик карт */
  private JLabel createStatCard(String title, String value, Color color) {
    JLabel card = new JLabel("<html><div style='text-align:center;padding:15px'>"
        + "<div style='font-size:12px;color:gray'>" + title + "</div>"
        + "<div style='font-size:28px;font-weight:bold'>" + value + "</div></div></html>");
    card.setHorizontalAlignment(SwingConstants.CENTER);
    card.setOpaque(true);
    card.setBackground(WHITE);
    card.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(3, 0, 0, 0, color),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)));
    card.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    return card;
  }

  private JPanel createStatusBar() {
    JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
    statusBar.setBackground(DARK_BG);
    statusBar.setBorder(BorderFactory.createMatteBorder(2, 0, 0, 0, PRIMARY_COLOR));

    statusLabel = new JLabel("Бэлэн");
    statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    statusLabel.setForeground(WHITE);

    idLabel = new JLabel("ID: -");
    idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
    idLabel.setForeground(new Color(189, 195, 199));

    statusBar.add(new JLabel("●") {
      {
        setForeground(SUCCESS_COLOR);
      }
    });
    statusBar.add(statusLabel);
    statusBar.add(new JLabel("|") {
      {
        setForeground(new Color(127, 140, 141));
      }
    });
    statusBar.add(idLabel);

    return statusBar;
  }

  private JPanel createModernFormPanel() {
    JPanel outerPanel = new JPanel(new BorderLayout(0, 10));
    outerPanel.setBackground(WHITE);
    outerPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
        BorderFactory.createEmptyBorder(20, 20, 20, 20)));

    // Header
    JLabel headerLabel = new JLabel("Номын мэдээлэл");
    headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
    headerLabel.setForeground(DARK_BG);

    // Form fields
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setBackground(WHITE);

    titleField = createStyledTextField();
    authorField = createStyledTextField();
    isbnField = createStyledTextField();
    yearField = createStyledTextField();
    languageField = createStyledTextField();
    stockField = createStyledTextField();
    subjectField = createStyledTextField();
    imageUrlField = createStyledTextField();
    descriptionField = createStyledTextField();

    formPanel.add(createFormRow("Гарчиг:", titleField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Зохиогч:", authorField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("ISBN:", isbnField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Он:", yearField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Хэл:", languageField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Нөөц:", stockField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Сэдэв:", subjectField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Зураг URL:", imageUrlField));
    formPanel.add(Box.createVerticalStrut(8));
    formPanel.add(createFormRow("Тайлбар:", descriptionField));

    // Buttons
    JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    buttonPanel.setBackground(WHITE);
    buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));

    addButton = createModernButton("Нэмэх", SUCCESS_COLOR);
    updateButton = createModernButton("Засах", PRIMARY_COLOR);
    deleteButton = createModernButton("Устгах", DANGER_COLOR);
    clearButton = createModernButton("Цэвэрлэх", new Color(149, 165, 166));

    addButton.addActionListener(e -> addBook());
    updateButton.addActionListener(e -> updateBook());
    deleteButton.addActionListener(e -> deleteBook());
    clearButton.addActionListener(e -> clearForm());

    buttonPanel.add(addButton);
    buttonPanel.add(updateButton);
    buttonPanel.add(deleteButton);
    buttonPanel.add(clearButton);

    // Make form scrollable for fullscreen compatibility
    JScrollPane formScrollPane = new JScrollPane(formPanel);
    formScrollPane.setBorder(null);
    formScrollPane.setBackground(WHITE);
    formScrollPane.getViewport().setBackground(WHITE);

    outerPanel.add(headerLabel, BorderLayout.NORTH);
    outerPanel.add(formScrollPane, BorderLayout.CENTER);
    outerPanel.add(buttonPanel, BorderLayout.SOUTH);

    return outerPanel;
  }

  private JTextField createStyledTextField() {
    JTextField field = new JTextField();
    field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    field.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
        BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    return field;
  }

  private JPanel createFormRow(String label, JTextField field) {
    JPanel row = new JPanel(new BorderLayout(10, 0));
    row.setBackground(WHITE);
    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

    JLabel lbl = new JLabel(label);
    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    lbl.setPreferredSize(new Dimension(100, 30));
    lbl.setForeground(new Color(52, 73, 94));

    row.add(lbl, BorderLayout.WEST);
    row.add(field, BorderLayout.CENTER);

    return row;
  }

  private JButton createModernButton(String text, Color color) {
    JButton button = new JButton(text);
    button.setFont(new Font("Segoe UI", Font.BOLD, 12));
    button.setBackground(color);
    button.setForeground(WHITE);
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

    button.addMouseListener(new MouseAdapter() {
      public void mouseEntered(MouseEvent e) {
        button.setBackground(color.darker());
      }

      public void mouseExited(MouseEvent e) {
        button.setBackground(color);
      }
    });

    return button;
  }

  private JPanel createModernTablePanel() {
    JPanel panel = new JPanel(new BorderLayout(0, 10));
    panel.setBackground(WHITE);
    panel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
        BorderFactory.createEmptyBorder(15, 15, 15, 15)));

    // Search panel
    JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
    searchPanel.setBackground(WHITE);

    JLabel searchLabel = new JLabel("Хайх:");
    searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

    searchField = createStyledTextField();
    searchField.addActionListener(e -> searchBooks());

    searchButton = createModernButton("Хайх", PRIMARY_COLOR);
    searchButton.addActionListener(e -> searchBooks());

    JButton showAllButton = createModernButton("Бүгдийг харах", new Color(52, 152, 219));
    showAllButton.addActionListener(e -> loadBooks());

    JPanel searchButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
    searchButtonPanel.setBackground(WHITE);
    searchButtonPanel.add(searchButton);
    searchButtonPanel.add(showAllButton);

    searchPanel.add(searchLabel, BorderLayout.WEST);
    searchPanel.add(searchField, BorderLayout.CENTER);
    searchPanel.add(searchButtonPanel, BorderLayout.EAST);

    // Table
    String[] columns = { "ID", "Гарчиг", "Зохиогч", "ISBN", "Он", "Хэл", "Нөөц", "Сэдэв", "Зураг URL", "Тайлбар" };
    tableModel = new DefaultTableModel(columns, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    bookTable = new JTable(tableModel);
    bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    bookTable.setRowHeight(30);
    bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    bookTable.setSelectionBackground(new Color(52, 152, 219, 50));
    bookTable.setSelectionForeground(DARK_BG);
    bookTable.setShowVerticalLines(false);
    bookTable.setIntercellSpacing(new Dimension(0, 1));

    // Header styling
    bookTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
    bookTable.getTableHeader().setBackground(LIGHT_BG);
    bookTable.getTableHeader().setForeground(Color.BLACK);
    bookTable.getTableHeader().setReorderingAllowed(false);
    bookTable.getTableHeader().setPreferredSize(new Dimension(0, 35));
    bookTable.getTableHeader().setOpaque(true);

    // Alternate row colors
    bookTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value,
          boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        if (!isSelected) {
          c.setBackground(row % 2 == 0 ? WHITE : LIGHT_BG);
        }
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return c;
      }
    });

    // Add row sorter
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
    bookTable.setRowSorter(sorter);

    // Add mouse listener to select row
    bookTable.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow >= 0) {
          int modelRow = bookTable.convertRowIndexToModel(selectedRow);

          // ID-г аюулгүй parse хийх
          Object idValue = tableModel.getValueAt(modelRow, 0);
          if (idValue != null && !idValue.toString().equals("N/A")) {
            selectedBookId = idValue.toString();
            idLabel.setText("ID: " + selectedBookId);
          } else {
            selectedBookId = null;
            idLabel.setText("ID: -");
          }

          titleField.setText(String.valueOf(tableModel.getValueAt(modelRow, 1)));
          authorField.setText(String.valueOf(tableModel.getValueAt(modelRow, 2)));
          isbnField.setText(String.valueOf(tableModel.getValueAt(modelRow, 3)));
          yearField.setText(String.valueOf(tableModel.getValueAt(modelRow, 4)));
          languageField.setText(String.valueOf(tableModel.getValueAt(modelRow, 5)));
          stockField.setText(String.valueOf(tableModel.getValueAt(modelRow, 6)));
          subjectField.setText(String.valueOf(tableModel.getValueAt(modelRow, 7)));
          imageUrlField.setText(String.valueOf(tableModel.getValueAt(modelRow, 8)));
          descriptionField.setText(String.valueOf(tableModel.getValueAt(modelRow, 9)));
          statusLabel.setText("Ном сонгогдлоо: " + tableModel.getValueAt(modelRow, 1));
        }
      }
    });

    JScrollPane scrollPane = new JScrollPane(bookTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199), 1));
    scrollPane.getViewport().setBackground(WHITE);

    panel.add(searchPanel, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);

    return panel;
  }

  private void searchBooks() {
    String searchText = searchField.getText().trim();
    if (searchText.isEmpty()) {
      loadBooks();
      return;
    }

    statusLabel.setText("Хайж байна...");
    try {
      List<Book> books = bookService.searchByTitle(searchText);
      loadBooksToTable(books);
      statusLabel.setText(books.size() + " ном олдлоо");
    } catch (Exception ex) {
      statusLabel.setText("Алдаа: " + ex.getMessage());
      ex.printStackTrace();
    }
  }

  private void loadBooks() {
    statusLabel.setText("Уншиж байна...");
    new SwingWorker<List<Book>, Void>() {
      @Override
      protected List<Book> doInBackground() throws Exception {
        return bookService.getAllBooks();
      }

      @Override
      protected void done() {
        try {
          List<Book> books = get();
          loadBooksToTable(books);
          updateStatistics(books);
          statusLabel.setText(books.size() + " ном амжилттай татагдлаа");
        } catch (Exception ex) {
          statusLabel.setText("✗ Алдаа гарлаа");
          showError("Алдаа гарлаа: " + ex.getMessage());
        }
      }
    }.execute();
  }

  private void loadBooksToTable(List<Book> books) {
    tableModel.setRowCount(0);
    for (Book book : books) {
      Object[] row = {
          book.getId() != null ? book.getId() : "N/A",
          book.getTitle(),
          book.getAuthor(),
          book.getIsbn(),
          book.getPublishYear(),
          book.getLanguage(),
          book.getStock(),
          book.getSubject(),
          book.getImageUrl() != null ? book.getImageUrl() : "",
          book.getDescription() != null ? book.getDescription() : ""
      };
      tableModel.addRow(row);
    }
  }

  private void updateStatistics(List<Book> books) {
    int totalBooks = books.size();
    int totalStock = 0;

    for (Book book : books) {
      totalStock += book.getStock();
    }

    totalBooksLabel.setText("Нийт: " + totalBooks);
    stockLabel.setText("Нөөц: " + totalStock);
  }

  private void addBook() {
    if (!validateForm())
      return;

    statusLabel.setText("Нэмж байна...");
    new SwingWorker<Boolean, Void>() {
      @Override
      protected Boolean doInBackground() throws Exception {
        Book book = new Book(
            titleField.getText().trim(),
            authorField.getText().trim(),
            isbnField.getText().trim(),
            Integer.parseInt(yearField.getText().trim()),
            languageField.getText().trim(),
            Integer.parseInt(stockField.getText().trim()),
            subjectField.getText().trim(),
            imageUrlField.getText().trim(),
            descriptionField.getText().trim());

        return bookService.addBook(book);
      }

      @Override
      protected void done() {
        try {
          if (get()) {
            showSuccess("Ном амжилттай нэмэгдлээ!");
            clearForm();
            loadBooks();
          } else {
            showError("Алдаа гарлаа!");
            statusLabel.setText("✗ Нэмэлт амжилтгүй");
          }
        } catch (Exception ex) {
          showError("Алдаа: " + ex.getMessage());
          statusLabel.setText("✗ Алдаа гарлаа");
        }
      }
    }.execute();
  }

  private void updateBook() {
    if (selectedBookId == null) {
      showWarning("Номыг сонгоно уу!");
      return;
    }
    if (!validateForm())
      return;

    statusLabel.setText("Засаж байна...");
    new SwingWorker<Boolean, Void>() {
      @Override
      protected Boolean doInBackground() throws Exception {
        Book book = new Book(
            titleField.getText().trim(),
            authorField.getText().trim(),
            isbnField.getText().trim(),
            Integer.parseInt(yearField.getText().trim()),
            languageField.getText().trim(),
            Integer.parseInt(stockField.getText().trim()),
            subjectField.getText().trim(),
            imageUrlField.getText().trim(),
            descriptionField.getText().trim());
        book.setId(selectedBookId);

        return bookService.updateBook(book);
      }

      @Override
      protected void done() {
        try {
          if (get()) {
            showSuccess("Ном амжилттай засагдлаа!");
            clearForm();
            loadBooks();
          } else {
            showError("Засварлалт амжилтгүй!");
            statusLabel.setText("✗ Засах алдаа");
          }
        } catch (Exception ex) {
          showError("Алдаа: " + ex.getMessage());
          statusLabel.setText("✗ Алдаа гарлаа");
        }
      }
    }.execute();
  }

  private void deleteBook() {
    if (selectedBookId == null) {
      showWarning("Номыг сонгоно уу!");
      return;
    }

    int confirm = JOptionPane.showConfirmDialog(this,
        "Та энэ номыг устгахдаа итгэлтэй байна уу?",
        "Баталгаажуулах",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);

    if (confirm != JOptionPane.YES_OPTION)
      return;

    statusLabel.setText("Устгаж байна...");
    final String idToDelete = selectedBookId;

    new SwingWorker<Boolean, Void>() {
      @Override
      protected Boolean doInBackground() throws Exception {
        return bookService.deleteBook(idToDelete);
      }

      @Override
      protected void done() {
        try {
          if (get()) {
            showSuccess("Ном амжилттай устгагдлаа!");
            clearForm();
            loadBooks();
          } else {
            showError("Устгалт амжилтгүй!");
            statusLabel.setText("✗ Устгах алдаа");
          }
        } catch (Exception ex) {
          showError("Алдаа: " + ex.getMessage());
          statusLabel.setText("✗ Алдаа гарлаа");
        }
      }
    }.execute();
  }

  private boolean validateForm() {
    String title = titleField.getText() != null ? titleField.getText().trim() : "";
    String author = authorField.getText() != null ? authorField.getText().trim() : "";
    String isbn = isbnField.getText() != null ? isbnField.getText().trim() : "";
    String year = yearField.getText() != null ? yearField.getText().trim() : "";
    String language = languageField.getText() != null ? languageField.getText().trim() : "";
    String stock = stockField.getText() != null ? stockField.getText().trim() : "";
    String subject = subjectField.getText() != null ? subjectField.getText().trim() : "";

    if (title.isEmpty() || author.isEmpty() || isbn.isEmpty() ||
        year.isEmpty() || language.isEmpty() || stock.isEmpty() || subject.isEmpty()) {
      showWarning("Бүх талбарыг бөглөнө үү!");
      return false;
    }

    try {
      int yearVal = Integer.parseInt(year);
      int stockVal = Integer.parseInt(stock);

      if (yearVal < 1000 || yearVal > 2100) {
        showWarning("Он 1000-2100 хооронд байх ёстой!");
        return false;
      }

      if (stockVal < 0) {
        showWarning("Нөөц 0-ээс их байх ёстой!");
        return false;
      }
    } catch (NumberFormatException e) {
      showError("Он болон Нөөц тоо байх ёстой!");
      return false;
    }

    return true;
  }

  private void clearForm() {
    selectedBookId = null;
    idLabel.setText("ID: -");
    titleField.setText("");
    authorField.setText("");
    isbnField.setText("");
    yearField.setText("");
    languageField.setText("");
    stockField.setText("");
    subjectField.setText("");
    imageUrlField.setText("");
    descriptionField.setText("");
    bookTable.clearSelection();
    statusLabel.setText("Бэлэн");
  }

  private void showSuccess(String message) {
    JOptionPane.showMessageDialog(this, message, "Амжилттай",
        JOptionPane.INFORMATION_MESSAGE);
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Алдаа",
        JOptionPane.ERROR_MESSAGE);
  }

  private void showWarning(String message) {
    JOptionPane.showMessageDialog(this, message, "Анхааруулга",
        JOptionPane.WARNING_MESSAGE);
  }

  public static void main(String[] args) {
    SwingUtilities.invokeLater(() -> {
      try {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
      } catch (Exception e) {
        e.printStackTrace();
      }
      new LibraryAdminApp().setVisible(true);
    });
  }
}
