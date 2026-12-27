package ui;

import exception.*;
import java.awt.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.LMSDataManager;

public class MainWindow {
    private CardLayout cardLayout;
    private JFrame mainFrame;
    private JPanel topBar;
    private JPanel contentPanel;
    private JLabel headerUserLabel;

    private LMSDataManager dataManager;
    private User loggedInUser;

    // Bảng màu đồng bộ cho dễ nhìn
    private static final Color PRIMARY_COLOR = new Color(31, 78, 121);
    private static final Color PRIMARY_BTN = new Color(46, 117, 182);
    private static final Color SUCCESS_BTN = new Color(34, 139, 34);
    private static final Color DANGER_BTN = new Color(192, 0, 0);
    private static final Color BG_LIGHT = new Color(245, 247, 250);

    // Thành phần màn hình Đăng nhập
    private JTextField txtLoginUser;
    private JPasswordField txtLoginPass;
    private JLabel lblLoginError;

    // Thành phần UI của Admin
    private DefaultTableModel userTableModel;
    private JTable userTable;
    private JTextArea logTextArea;

    // Thành phần UI của Giảng viên
    private JComboBox<Course> lecCourseCombo;
    private DefaultTableModel lessonTableModel;
    private DefaultTableModel assignmentTableModel;
    private DefaultTableModel submissionTableModel;
    private JComboBox<Submission> gradeSubCombo;

    // Thành phần UI của Sinh viên
    private JComboBox<Course> stuCourseCombo;
    private JComboBox<Assignment> stuAssignmentCombo;
    private DefaultTableModel stuGradesTableModel;
    private DefaultListModel<String> notificationListModel;

    public MainWindow() {
        this.dataManager = LMSDataManager.getInstance();
        initComponents();
    }

    public void initComponents() {
        mainFrame = new JFrame("Hệ thống Quản lý Khóa học Trực tuyến (LMS) - Nhóm 8");
        mainFrame.setSize(1200, 760);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout(0, 0));

        // 1. Thanh điều hướng trên cùng (Chỉ hiện sau khi đăng nhập)
        topBar = new JPanel(new BorderLayout());
        topBar.setBackground(PRIMARY_COLOR);
        topBar.setBorder(new EmptyBorder(12, 20, 12, 20));

        headerUserLabel = new JLabel("CỔNG THÔNG TIN ĐÀO TẠO TRỰC TUYẾN - LMS");
        headerUserLabel.setForeground(Color.WHITE);
        headerUserLabel.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(headerUserLabel, BorderLayout.WEST);

        JButton btnLogout = createStyledButton("Đăng xuất", DANGER_BTN);
        btnLogout.addActionListener(e -> handleLogout());
        topBar.add(btnLogout, BorderLayout.EAST);

        topBar.setVisible(false);
        mainFrame.add(topBar, BorderLayout.NORTH);

        // 2. Khu vực chính dùng CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_LIGHT);

        contentPanel.add(createLoginPanel(), "LOGIN_PORTAL");
        contentPanel.add(createAdminPanel(), "ADMIN_PORTAL");
        contentPanel.add(createLecturerPanel(), "LECTURER_PORTAL");
        contentPanel.add(createStudentPanel(), "STUDENT_PORTAL");

        mainFrame.add(contentPanel, BorderLayout.CENTER);

        // Mở app mặc định vào màn hình Đăng nhập
        cardLayout.show(contentPanel, "LOGIN_PORTAL");
    }

    public void showWindow() {
        mainFrame.setVisible(true);
    }

    // ==================== MÀN HÌNH 0: ĐĂNG NHẬP ====================
    private JPanel createLoginPanel() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(new Color(210, 218, 226), 1, true),
                new EmptyBorder(32, 38, 32, 38)));
        card.setPreferredSize(new Dimension(420, 390));

        JLabel title = new JLabel("LMS ĐĂNG NHẬP");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Hệ thống Quản lý Khóa học Trực tuyến");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(100, 110, 120));
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 6, 8));
        formPanel.setBackground(Color.WHITE);
        formPanel.setMaximumSize(new Dimension(340, 145));

        JLabel lblUser = new JLabel("Tên đăng nhập (Username):");
        lblUser.setFont(new Font("Arial", Font.BOLD, 12));
        txtLoginUser = new JTextField();
        txtLoginUser.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel lblPass = new JLabel("Mật khẩu (Password):");
        lblPass.setFont(new Font("Arial", Font.BOLD, 12));
        txtLoginPass = new JPasswordField();
        txtLoginPass.setFont(new Font("Arial", Font.PLAIN, 14));

        // Nhấn Enter ở ô mật khẩu để đăng nhập nhanh
        txtLoginPass.addActionListener(e -> handleLogin());

        formPanel.add(lblUser);
        formPanel.add(txtLoginUser);
        formPanel.add(lblPass);
        formPanel.add(txtLoginPass);

        lblLoginError = new JLabel(" ");
        lblLoginError.setFont(new Font("Arial", Font.PLAIN, 12));
        lblLoginError.setForeground(DANGER_BTN);
        lblLoginError.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnLogin = createStyledButton("Đăng nhập", PRIMARY_BTN);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setMaximumSize(new Dimension(340, 40));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        JLabel lblTip = new JLabel("Mẹo: Mật khẩu mặc định khi Admin tạo mới là 123456");
        lblTip.setFont(new Font("Arial", Font.ITALIC, 11));
        lblTip.setForeground(Color.GRAY);
        lblTip.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(title);
        card.add(Box.createVerticalStrut(6));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(formPanel);
        card.add(Box.createVerticalStrut(10));
        card.add(lblLoginError);
        card.add(Box.createVerticalStrut(10));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(18));
        card.add(lblTip);

        wrapper.add(card);
        return wrapper;
    }

    private void handleLogin() {
        String username = txtLoginUser.getText().trim();
        String password = new String(txtLoginPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblLoginError.setText("Vui lòng nhập đầy đủ username và mật khẩu!");
            return;
        }

        User matched = null;
        for (User u : dataManager.getUsers()) {
            // Đổi u.getPassword() nếu class User của bạn đặt tên hàm kiểm tra khác
            if (u.getUsername().equalsIgnoreCase(username) && u.getPassword().equals(password)) {
                matched = u;
                break;
            }
        }

        if (matched == null) {
            lblLoginError.setText("Sai tên đăng nhập hoặc mật khẩu!");
            return;
        }

        loggedInUser = matched;
        lblLoginError.setText(" ");
        txtLoginPass.setText("");

        // Xóa session cũ trước khi gán session mới
        dataManager.setCurrentAdmin(null);
        dataManager.setCurrentLecturer(null);
        dataManager.setCurrentStudent(null);

        String targetPortal;
        if (matched instanceof Admin) {
            dataManager.setCurrentAdmin((Admin) matched);
            targetPortal = "ADMIN_PORTAL";
        } else if (matched instanceof Lecturer) {
            dataManager.setCurrentLecturer((Lecturer) matched);
            targetPortal = "LECTURER_PORTAL";
        } else {
            dataManager.setCurrentStudent((Student) matched);
            targetPortal = "STUDENT_PORTAL";
        }

        renderUserHeader(matched);
        topBar.setVisible(true);
        refreshAllViews();
        cardLayout.show(contentPanel, targetPortal);
    }

    private void handleLogout() {
        loggedInUser = null;
        dataManager.setCurrentAdmin(null);
        dataManager.setCurrentLecturer(null);
        dataManager.setCurrentStudent(null);

        topBar.setVisible(false);
        txtLoginUser.setText("");
        txtLoginPass.setText("");
        lblLoginError.setText(" ");
        cardLayout.show(contentPanel, "LOGIN_PORTAL");
    }

    public void renderUserHeader(User user) {
        if (user == null)
            return;
        headerUserLabel.setText("Đang đăng nhập: " + user.getFullName() + " (" + user.getRole() + ")");
        user.displayDashboard();
    }

    // ==================== MÀN HÌNH 1: CỔNG ADMIN ====================
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 12, 12, 12));

        userTableModel = new DefaultTableModel(new Object[] { "Mã User", "Username", "Họ và Tên", "Email", "Vai trò" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.setRowHeight(24);
        JScrollPane tableScroll = new JScrollPane(userTable);
        tableScroll.setBorder(new TitledBorder("Danh sách Tài khoản Hệ thống"));

        JPanel formPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        addPanel.setBorder(new TitledBorder("Thao tác Quản trị Tài khoản"));

        JTextField txtId = new JTextField(5);
        JTextField txtUser = new JTextField(9);
        JTextField txtName = new JTextField(13);
        JTextField txtEmail = new JTextField(13);
        JComboBox<String> roleCombo = new JComboBox<>(new String[] { "STUDENT", "LECTURER", "ADMIN" });

        JButton btnAddUser = createStyledButton("Thêm Tài khoản", PRIMARY_BTN);
        JButton btnDeleteUser = createStyledButton("Xóa Tài khoản", DANGER_BTN);

        addPanel.add(new JLabel("Mã ID:"));
        addPanel.add(txtId);
        addPanel.add(new JLabel("Username:"));
        addPanel.add(txtUser);
        addPanel.add(new JLabel("Họ tên:"));
        addPanel.add(txtName);
        addPanel.add(new JLabel("Email:"));
        addPanel.add(txtEmail);
        addPanel.add(new JLabel("Quyền:"));
        addPanel.add(roleCombo);
        addPanel.add(btnAddUser);
        addPanel.add(btnDeleteUser);

        btnAddUser.addActionListener(e -> {
            Admin admin = dataManager.getCurrentAdmin();
            if (admin == null)
                return;

            String id = txtId.getText().trim();
            String uName = txtUser.getText().trim();
            String fName = txtName.getText().trim();
            String email = txtEmail.getText().trim();
            String role = (String) roleCombo.getSelectedItem();

            if (id.isEmpty() || uName.isEmpty() || fName.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập đầy đủ Mã ID, Username và Họ tên!", "Cảnh báo",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            for (User existing : dataManager.getUsers()) {
                if (existing.getUserId().equalsIgnoreCase(id)) {
                    JOptionPane.showMessageDialog(mainFrame, "Mã ID '" + id + "' đã tồn tại! Vui lòng nhập mã khác.",
                            "Trùng mã ID", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            User newUser;
            if ("ADMIN".equals(role)) {
                newUser = new Admin(id, uName, "123456", fName, email);
            } else if ("LECTURER".equals(role)) {
                newUser = new Lecturer(id, uName, "123456", fName, email, "CNTT");
            } else {
                newUser = new Student(id, uName, "123456", fName, email);
            }

            admin.manageUserAccount();
            admin.assignRole(newUser, role);
            dataManager.getUsers().add(newUser);
            dataManager.addLog("Admin đã thêm tài khoản " + uName + " với vai trò " + role);
            refreshAllViews();

            txtId.setText("");
            txtUser.setText("");
            txtName.setText("");
            txtEmail.setText("");
            JOptionPane.showMessageDialog(mainFrame, "Đã thêm tài khoản thành công!");
        });

        btnDeleteUser.addActionListener(e -> {
            Admin admin = dataManager.getCurrentAdmin();
            if (admin == null)
                return;

            int selectedRow = userTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Vui lòng click chọn 1 tài khoản trên bảng danh sách trước khi bấm Xóa!", "Chưa chọn tài khoản",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String targetUserId = (String) userTableModel.getValueAt(selectedRow, 0);
            String targetFullName = (String) userTableModel.getValueAt(selectedRow, 2);

            if (admin.getUserId().equalsIgnoreCase(targetUserId)) {
                JOptionPane.showMessageDialog(mainFrame, "Không thể xóa tài khoản Admin đang đăng nhập!",
                        "Từ chối xóa", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    mainFrame,
                    "Bạn có chắc chắn muốn xóa tài khoản " + targetFullName + " khỏi hệ thống?",
                    "Xác nhận xóa tài khoản",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                admin.manageUserAccount();
                boolean deleted = dataManager.deleteUserById(targetUserId);
                if (deleted) {
                    refreshAllViews();
                    JOptionPane.showMessageDialog(mainFrame, "Đã xóa tài khoản " + targetFullName + " thành công!");
                } else {
                    JOptionPane.showMessageDialog(mainFrame, "Xóa tài khoản thất bại!", "Lỗi",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        logTextArea = new JTextArea(6, 50);
        logTextArea.setEditable(false);
        logTextArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(logTextArea);
        logScroll.setBorder(new TitledBorder("Nhật ký Hoạt động Hệ thống"));

        formPanel.add(addPanel);
        formPanel.add(logScroll);

        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(formPanel, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== MÀN HÌNH 2: CỔNG GIẢNG VIÊN ====================
    private JPanel createLecturerPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 12, 12, 12));

        JPanel courseHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        courseHeader.setBorder(new TitledBorder("1. Quản lý Khóa học"));

        lecCourseCombo = new JComboBox<>();
        lecCourseCombo.setPreferredSize(new Dimension(260, 28));
        lecCourseCombo.addActionListener(e -> refreshLecturerTables());

        JTextField txtCourseId = new JTextField(7);
        JTextField txtCourseTitle = new JTextField(18);
        JButton btnCreateCourse = createStyledButton("Tạo Khóa học Mới", PRIMARY_BTN);

        courseHeader.add(new JLabel("Khóa học đang chọn:"));
        courseHeader.add(lecCourseCombo);
        courseHeader.add(new JLabel(" | Mã môn mới:"));
        courseHeader.add(txtCourseId);
        courseHeader.add(new JLabel("Tên môn mới:"));
        courseHeader.add(txtCourseTitle);
        courseHeader.add(btnCreateCourse);

        btnCreateCourse.addActionListener(e -> {
            Lecturer lec = dataManager.getCurrentLecturer();
            if (lec == null)
                return;
            String cid = txtCourseId.getText().trim();
            String ctitle = txtCourseTitle.getText().trim();
            if (cid.isEmpty() || ctitle.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập Mã môn và Tên môn!", "Lỗi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Course c = lec.createCourse(cid, ctitle);
            dataManager.getCourses().add(c);
            dataManager.addLog("Giảng viên " + lec.getFullName() + " đã tạo khóa học: " + ctitle);
            txtCourseId.setText("");
            txtCourseTitle.setText("");
            refreshAllViews();
            lecCourseCombo.setSelectedItem(c);
            JOptionPane.showMessageDialog(mainFrame, "Đã tạo khóa học thành công!");
        });

        panel.add(courseHeader, BorderLayout.NORTH);

        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 10, 10));
        JPanel leftCol = new JPanel(new GridLayout(2, 1, 5, 10));

        // Khung Quản lý Bài học
        JPanel lessonBox = new JPanel(new BorderLayout(5, 5));
        lessonBox.setBorder(new TitledBorder("2. Quản lý Bài học"));
        lessonTableModel = new DefaultTableModel(
                new Object[] { "Mã Bài", "Loại", "Tiêu đề", "Thời lượng", "Nội dung hoặc URL" }, 0);
        lessonBox.add(new JScrollPane(new JTable(lessonTableModel)), BorderLayout.CENTER);

        JPanel addLessonForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JComboBox<String> lessonTypeCombo = new JComboBox<>(new String[] { "VIDEO", "TEXT", "INTERACTIVE" });
        JTextField txtLessonTitle = new JTextField(12);
        JTextField txtLessonUrl = new JTextField(12);
        JButton btnAddLesson = createStyledButton("Đăng Bài học", PRIMARY_BTN);

        addLessonForm.add(new JLabel("Loại:"));
        addLessonForm.add(lessonTypeCombo);
        addLessonForm.add(new JLabel("Tiêu đề:"));
        addLessonForm.add(txtLessonTitle);
        addLessonForm.add(new JLabel("Nội dung/URL:"));
        addLessonForm.add(txtLessonUrl);
        addLessonForm.add(btnAddLesson);
        lessonBox.add(addLessonForm, BorderLayout.SOUTH);

        btnAddLesson.addActionListener(e -> {
            Lecturer lec = dataManager.getCurrentLecturer();
            Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
            if (selectedCourse == null || lec == null)
                return;
            String type = (String) lessonTypeCombo.getSelectedItem();
            String title = txtLessonTitle.getText().trim();
            String url = txtLessonUrl.getText().trim();
            if (title.isEmpty() || url.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập đầy đủ Tiêu đề và Nội dung/URL bài học!");
                return;
            }
            lec.createLesson(selectedCourse, type, title, url);
            dataManager.addLog("Giảng viên đã đăng bài học " + title);
            txtLessonTitle.setText("");
            txtLessonUrl.setText("");
            refreshAllViews();
            JOptionPane.showMessageDialog(mainFrame, "Đã đăng bài học thành công và gửi thông báo tới sinh viên!");
        });

        // Khung Giao Bài tập
        JPanel assignBox = new JPanel(new BorderLayout(5, 5));
        assignBox.setBorder(new TitledBorder("3. Giao Bài tập"));
        assignmentTableModel = new DefaultTableModel(new Object[] { "Mã BT", "Loại", "Tiêu đề Bài tập", "Hạn nộp" }, 0);
        assignBox.add(new JScrollPane(new JTable(assignmentTableModel)), BorderLayout.CENTER);

        JPanel addAssignForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        JComboBox<String> assignTypeCombo = new JComboBox<>(new String[] { "ESSAY", "QUIZ" });
        JTextField txtAssignTitle = new JTextField(14);
        JTextField txtDays = new JTextField("2", 4);
        JButton btnAddAssign = createStyledButton("Giao Bài tập", PRIMARY_BTN);

        addAssignForm.add(new JLabel("Loại:"));
        addAssignForm.add(assignTypeCombo);
        addAssignForm.add(new JLabel("Tiêu đề:"));
        addAssignForm.add(txtAssignTitle);
        addAssignForm.add(new JLabel("Hạn nộp (ngày):"));
        addAssignForm.add(txtDays);
        addAssignForm.add(btnAddAssign);
        assignBox.add(addAssignForm, BorderLayout.SOUTH);

        btnAddAssign.addActionListener(e -> {
            Lecturer lec = dataManager.getCurrentLecturer();
            Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
            if (selectedCourse == null || lec == null)
                return;
            String type = (String) assignTypeCombo.getSelectedItem();
            String title = txtAssignTitle.getText().trim();
            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập tiêu đề bài tập!");
                return;
            }
            try {
                int days = Integer.parseInt(txtDays.getText().trim());
                Date dueDate = new Date(System.currentTimeMillis() + days * 86400000L);
                lec.createAssignment(selectedCourse, type, title, dueDate);
                dataManager.addLog("Giảng viên đã giao bài tập " + title);
                txtAssignTitle.setText("");
                refreshAllViews();
                JOptionPane.showMessageDialog(mainFrame, "Đã giao bài tập mới và phát thông báo tới sinh viên!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(mainFrame, "Số ngày hạn nộp phải là một số nguyên!", "Lỗi định dạng",
                        JOptionPane.ERROR_MESSAGE);
            } catch (InvalidDueDateException ex) {
                JOptionPane.showMessageDialog(mainFrame, "Bạn không thể để hạn bài tập là một ngày đã qua!");
            }
        });

        leftCol.add(lessonBox);
        leftCol.add(assignBox);

        // Khung Chấm điểm Bài nộp
        JPanel rightCol = new JPanel(new BorderLayout(5, 10));
        rightCol.setBorder(new TitledBorder("4. Chấm điểm Bài nộp (theo khóa học đang chọn)"));

        submissionTableModel = new DefaultTableModel(
                new Object[] { "Mã Nộp", "Sinh viên", "Bài tập", "Nội dung làm bài", "Trạng thái", "Điểm", "Nhận xét" },
                0);
        rightCol.add(new JScrollPane(new JTable(submissionTableModel)), BorderLayout.CENTER);

        JPanel gradeForm = new JPanel(new GridLayout(4, 1, 5, 5));
        gradeForm.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        gradeSubCombo = new JComboBox<>();
        gradeSubCombo.setPreferredSize(new Dimension(350, 26));
        row1.add(new JLabel("Chọn bài nộp cần chấm:"));
        row1.add(gradeSubCombo);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtScore = new JTextField(8);
        row2.add(new JLabel("Nhập Điểm số (0.0 - 10.0):"));
        row2.add(txtScore);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtFeedback = new JTextField(28);
        row3.add(new JLabel("Nhận xét của Giảng viên:"));
        row3.add(txtFeedback);

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnGrade = createStyledButton("Lưu Điểm & Gửi Thông báo cho Sinh viên", PRIMARY_BTN);
        row4.add(btnGrade);

        btnGrade.addActionListener(e -> {
            Lecturer lec = dataManager.getCurrentLecturer();
            Submission sub = (Submission) gradeSubCombo.getSelectedItem();
            Course course = (Course) lecCourseCombo.getSelectedItem();
            if (sub == null || course == null || lec == null) {
                JOptionPane.showMessageDialog(mainFrame, "Chưa có bài nộp nào trong khóa học này để chấm!");
                return;
            }
            try {
                double score = Double.parseDouble(txtScore.getText().trim());
                String fb = txtFeedback.getText().trim();
                if (fb.isEmpty())
                    fb = "Đã chấm điểm";

                lec.gradeSubmission(course, sub, score, fb);
                dataManager.addLog("Giảng viên đã chấm điểm bài nộp " + sub.getSubmissionId() + ": " + score + " điểm");
                refreshAllViews();
                JOptionPane.showMessageDialog(mainFrame, "Chấm điểm thành công! Đã gửi thông báo tới sinh viên.",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(mainFrame, "Điểm số phải là một số thực hợp lệ!", "Lỗi định dạng",
                        JOptionPane.ERROR_MESSAGE);
            } catch (InvalidScoreException ex) {
                JOptionPane.showMessageDialog(mainFrame, ex.getMessage(), "Lỗi thang điểm", JOptionPane.ERROR_MESSAGE);
            }
        });

        gradeForm.add(row1);
        gradeForm.add(row2);
        gradeForm.add(row3);
        gradeForm.add(row4);
        rightCol.add(gradeForm, BorderLayout.SOUTH);

        centerSplit.add(leftCol);
        centerSplit.add(rightCol);
        panel.add(centerSplit, BorderLayout.CENTER);

        return panel;
    }

    // ==================== MÀN HÌNH 3: CỔNG SINH VIÊN ====================
    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 12, 12, 12));

        JPanel topEnroll = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topEnroll.setBorder(new TitledBorder("1. Đăng ký Khóa học"));

        stuCourseCombo = new JComboBox<>();
        stuCourseCombo.setPreferredSize(new Dimension(280, 28));
        JButton btnEnroll = createStyledButton("Đăng ký Tham gia Khóa học", PRIMARY_BTN);

        topEnroll.add(new JLabel("Chọn khóa học:"));
        topEnroll.add(stuCourseCombo);
        topEnroll.add(btnEnroll);

        btnEnroll.addActionListener(e -> {
            Course c = (Course) stuCourseCombo.getSelectedItem();
            Student st = dataManager.getCurrentStudent();
            if (c == null || st == null)
                return;
            boolean ok = st.enrollCourse(c);
            if (ok) {
                dataManager.addLog("Sinh viên " + st.getFullName() + " đã đăng ký khóa học " + c.getTitle());
                refreshAllViews();
                JOptionPane.showMessageDialog(mainFrame,
                        "Đăng ký khóa học thành công! Bạn sẽ nhận thông báo từ khóa học này.");
            } else {
                JOptionPane.showMessageDialog(mainFrame, "Bạn đã đăng ký khóa học này trước đó rồi!", "Thông báo",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        panel.add(topEnroll, BorderLayout.NORTH);

        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 10, 10));
        JPanel leftCol = new JPanel(new GridLayout(2, 1, 5, 10));

        // 2. Khung Nộp bài tập
        JPanel submitBox = new JPanel(new BorderLayout(5, 5));
        submitBox.setBorder(new TitledBorder("2. Nộp Bài tập"));

        JPanel selAssignPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        stuAssignmentCombo = new JComboBox<>();
        stuAssignmentCombo.setPreferredSize(new Dimension(420, 28));
        selAssignPanel.add(new JLabel("Chọn bài tập:"));
        selAssignPanel.add(stuAssignmentCombo);
        submitBox.add(selAssignPanel, BorderLayout.NORTH);

        JTextArea txtSubContent = new JTextArea("Nội dung bài làm của sinh viên...");
        txtSubContent.setLineWrap(true);
        txtSubContent.setWrapStyleWord(true);
        submitBox.add(new JScrollPane(txtSubContent), BorderLayout.CENTER);

        JButton btnSubmit = createStyledButton("Gửi Bài Nộp", SUCCESS_BTN);
        submitBox.add(btnSubmit, BorderLayout.SOUTH);

        btnSubmit.addActionListener(e -> {
            Assignment asn = (Assignment) stuAssignmentCombo.getSelectedItem();
            Student st = dataManager.getCurrentStudent();
            if (asn == null || st == null) {
                JOptionPane.showMessageDialog(mainFrame, "Chưa có bài tập nào! Hãy đảm bảo bạn đã đăng ký khóa học.");
                return;
            }
            String content = txtSubContent.getText().trim();
            if (content.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập nội dung bài làm trước khi nộp!");
                return;
            }
            try {
                Submission sub = st.submitAssignment(asn, content);
                dataManager.getSubmissions().add(sub);
                dataManager.addLog("Sinh viên " + st.getFullName() + " đã nộp bài cho '" + asn.getTitle() + "'");
                refreshAllViews();
                JOptionPane.showMessageDialog(mainFrame, "Nộp bài tập thành công! Mã bài nộp: " + sub.getSubmissionId(),
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (LateSubmissionException ex) {
                JOptionPane.showMessageDialog(mainFrame, ex.getMessage(), "Lỗi nộp bài quá hạn",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        // 3. Khung Bảng điểm
        JPanel gradesBox = new JPanel(new BorderLayout(5, 5));
        gradesBox.setBorder(new TitledBorder("3. Bảng điểm Cá nhân"));
        stuGradesTableModel = new DefaultTableModel(
                new Object[] { "Mã Bài nộp", "Tên Bài tập", "Trạng thái", "Điểm số", "Nhận xét của Giảng viên" }, 0);
        gradesBox.add(new JScrollPane(new JTable(stuGradesTableModel)), BorderLayout.CENTER);

        leftCol.add(submitBox);
        leftCol.add(gradesBox);

        // 4. Khung Thông báo
        JPanel rightCol = new JPanel(new BorderLayout(5, 5));
        rightCol.setBorder(new TitledBorder("4. Hộp thư Thông báo"));

        notificationListModel = new DefaultListModel<>();
        JList<String> notifList = new JList<>(notificationListModel);
        notifList.setFont(new Font("Arial", Font.PLAIN, 13));
        rightCol.add(new JScrollPane(notifList), BorderLayout.CENTER);

        JLabel lblHint = new JLabel(
                "Mọi bài học, bài tập mới hoặc kết quả chấm điểm từ Giảng viên sẽ tự động hiển thị tại đây.");
        lblHint.setBorder(new EmptyBorder(5, 5, 5, 5));
        rightCol.add(lblHint, BorderLayout.SOUTH);

        centerSplit.add(leftCol);
        centerSplit.add(rightCol);
        panel.add(centerSplit, BorderLayout.CENTER);

        return panel;
    }

    // ==================== LÀM MỚI DỮ LIỆU ====================
    private void refreshAllViews() {
        if (loggedInUser instanceof Admin && userTableModel != null) {
            userTableModel.setRowCount(0);
            for (User u : dataManager.getUsers()) {
                userTableModel.addRow(
                        new Object[] { u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole() });
            }
            if (logTextArea != null) {
                StringBuilder sb = new StringBuilder();
                for (String log : dataManager.getSystemLogs()) {
                    sb.append(log).append("\n");
                }
                logTextArea.setText(sb.toString());
            }
        }

        Course currentSelected = (lecCourseCombo != null) ? (Course) lecCourseCombo.getSelectedItem() : null;
        if (lecCourseCombo != null) {
            lecCourseCombo.removeAllItems();
            for (Course c : dataManager.getCourses()) {
                lecCourseCombo.addItem(c);
            }
            if (currentSelected != null) {
                lecCourseCombo.setSelectedItem(currentSelected);
            }
        }

        if (stuCourseCombo != null) {
            stuCourseCombo.removeAllItems();
            for (Course c : dataManager.getCourses()) {
                stuCourseCombo.addItem(c);
            }
        }

        refreshLecturerTables();
        refreshStudentTables();
    }

    private void refreshLecturerTables() {
        if (lessonTableModel == null || assignmentTableModel == null || submissionTableModel == null)
            return;
        lessonTableModel.setRowCount(0);
        assignmentTableModel.setRowCount(0);
        submissionTableModel.setRowCount(0);
        gradeSubCombo.removeAllItems();

        Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
        if (selectedCourse == null)
            return;

        for (Lesson l : selectedCourse.getLessons()) {
            lessonTableModel.addRow(new Object[] { l.getLessonId(), l.getLessonType(), l.getTitle(),
                    l.getDuration() + " phút", l.getResourceInfo() });
        }
        for (Assignment a : selectedCourse.getAssignments()) {
            assignmentTableModel.addRow(new Object[] { a.getAssignmentId(), a.getAssignmentType(), a.getTitle(),
                    a.getFormattedDueDate() });
        }

        // Chỉ hiển thị bài nộp thuộc khóa học đang chọn
        for (Submission s : dataManager.getSubmissions()) {
            if (selectedCourse.getAssignments().contains(s.getAssignment())) {
                String scoreStr = (s.getStatus() == SubmissionStatus.GRADED) ? String.valueOf(s.getScore())
                        : "Chưa chấm";
                submissionTableModel.addRow(new Object[] {
                        s.getSubmissionId(), s.getStudent().getFullName(), s.getAssignment().getTitle(),
                        s.getContent(), s.getStatus(), scoreStr, s.getFeedback()
                });
                gradeSubCombo.addItem(s);
            }
        }
    }

    private void refreshStudentTables() {
        if (stuAssignmentCombo == null || stuGradesTableModel == null || notificationListModel == null)
            return;

        stuAssignmentCombo.removeAllItems();
        stuGradesTableModel.setRowCount(0);
        notificationListModel.clear();

        Student st = dataManager.getCurrentStudent();
        if (st == null)
            return;

        for (Course c : st.getEnrolledCourses()) {
            for (Assignment a : c.getAssignments()) {
                stuAssignmentCombo.addItem(a);
            }
        }

        for (Submission s : st.getGradesList()) {
            String scoreStr = (s.getStatus() == SubmissionStatus.GRADED) ? String.valueOf(s.getScore()) : "Chưa chấm";
            stuGradesTableModel.addRow(new Object[] {
                    s.getSubmissionId(), s.getAssignment().getTitle(), s.getStatus(), scoreStr, s.getFeedback()
            });
        }

        for (String msg : st.getNotifications()) {
            notificationListModel.addElement(msg);
        }
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }
}