package ui;

import exception.*;
import java.awt.*;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.*;
import service.LMSDataManager;

public class MainWindow {
    private CardLayout cardLayout;
    private JFrame mainFrame;
    private JPanel contentPanel;
    private JLabel headerUserLabel;

    private LMSDataManager dataManager;

    // Hộp chọn chuyển đổi model.User nhanh trên thanh Top Bar
    private JComboBox<User> userSwitchCombo;
    private boolean isUpdatingUserCombo = false;

    // Thành phần UI của model.Admin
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
        refreshAllViews();
    }

    public void initComponents() {
        mainFrame = new JFrame("Hệ thống Quản lý Khóa học Trực tuyến (LMS) - Nhóm 8");
        mainFrame.setSize(1200, 760);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout(10, 10));

        // 1. Thanh điều hướng trên cùng (Top Navigation Bar)
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(31, 78, 121));
        topBar.setBorder(new EmptyBorder(10, 15, 10, 15));

        headerUserLabel = new JLabel("CỔNG THÔNG TIN ĐÀO TẠO TRỰC TUYẾN - LMS NHÓM 8");
        headerUserLabel.setForeground(Color.WHITE);
        headerUserLabel.setFont(new Font("Arial", Font.BOLD, 15));
        topBar.add(headerUserLabel, BorderLayout.WEST);

        JPanel navButtonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navButtonsPanel.setOpaque(false);

        // Hộp chọn Đổi model.User
        JLabel lblSwitch = new JLabel("Đổi User:");
        lblSwitch.setForeground(Color.WHITE);
        lblSwitch.setFont(new Font("Arial", Font.BOLD, 12));

        userSwitchCombo = new JComboBox<>();
        userSwitchCombo.setPreferredSize(new Dimension(240, 28));
        userSwitchCombo.addActionListener(e -> {
            if (isUpdatingUserCombo)
                return;
            User selected = (User) userSwitchCombo.getSelectedItem();
            if (selected == null)
                return;

            if (selected instanceof Admin) {
                dataManager.setCurrentAdmin((Admin) selected);
                renderUserHeader(selected);
                switchPanel("ADMIN_PORTAL");
            } else if (selected instanceof Lecturer) {
                dataManager.setCurrentLecturer((Lecturer) selected);
                renderUserHeader(selected);
                switchPanel("LECTURER_PORTAL");
            } else if (selected instanceof Student) {
                dataManager.setCurrentStudent((Student) selected);
                renderUserHeader(selected);
                switchPanel("STUDENT_PORTAL");
            }
        });

        JButton btnAdmin = createNavButton("1. Cổng Admin");
        JButton btnLecturer = createNavButton("2. Cổng Giảng viên");
        JButton btnStudent = createNavButton("3. Cổng Sinh viên");

        btnAdmin.addActionListener(e -> {
            if (dataManager.getCurrentAdmin() != null)
                renderUserHeader(dataManager.getCurrentAdmin());
            switchPanel("ADMIN_PORTAL");
        });
        btnLecturer.addActionListener(e -> {
            if (dataManager.getCurrentLecturer() == null) {
                JOptionPane.showMessageDialog(mainFrame, "Hiện không có tài khoản Giảng viên nào trong hệ thống!");
                return;
            }
            renderUserHeader(dataManager.getCurrentLecturer());
            switchPanel("LECTURER_PORTAL");
        });
        btnStudent.addActionListener(e -> {
            if (dataManager.getCurrentStudent() == null) {
                JOptionPane.showMessageDialog(mainFrame, "Hiện không có tài khoản Sinh viên nào trong hệ thống!");
                return;
            }
            renderUserHeader(dataManager.getCurrentStudent());
            switchPanel("STUDENT_PORTAL");
        });

        navButtonsPanel.add(lblSwitch);
        navButtonsPanel.add(userSwitchCombo);
        navButtonsPanel.add(btnAdmin);
        navButtonsPanel.add(btnLecturer);
        navButtonsPanel.add(btnStudent);
        topBar.add(navButtonsPanel, BorderLayout.EAST);

        mainFrame.add(topBar, BorderLayout.NORTH);

        // 2. Khu vực chính dùng CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBorder(new EmptyBorder(5, 10, 10, 10));

        contentPanel.add(createAdminPanel(), "ADMIN_PORTAL");
        contentPanel.add(createLecturerPanel(), "LECTURER_PORTAL");
        contentPanel.add(createStudentPanel(), "STUDENT_PORTAL");

        mainFrame.add(contentPanel, BorderLayout.CENTER);

        renderUserHeader(dataManager.getCurrentAdmin());
        switchPanel("ADMIN_PORTAL");
    }

    public void switchPanel(String panelName) {
        refreshAllViews();
        cardLayout.show(contentPanel, panelName);
    }

    public void renderUserHeader(User user) {
        if (user == null)
            return;
        headerUserLabel.setText("Đang đăng nhập: " + user.getFullName() + " - " + user.getRole());
        user.displayDashboard();
    }

    public void showWindow() {
        mainFrame.setVisible(true);
    }

    // ==================== MÀN HÌNH 1: CỔNG ADMIN (THÊM / XÓA / PHÂN QUYỀN)
    // ====================
    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        userTableModel = new DefaultTableModel(new Object[] { "Mã User", "Username", "Họ và Tên", "Email", "Vai trò" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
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

        JButton btnAddUser = new JButton("Thêm Tài khoản");
        btnAddUser.setFont(new Font("Arial", Font.BOLD, 12));
        btnAddUser.setBackground(new Color(46, 117, 182));
        btnAddUser.setForeground(Color.WHITE);
        btnAddUser.setOpaque(true);
        btnAddUser.setContentAreaFilled(true);
        btnAddUser.setBorderPainted(false);

        JButton btnDeleteUser = new JButton("Xóa Tài khoản");
        btnDeleteUser.setFont(new Font("Arial", Font.BOLD, 12));
        btnDeleteUser.setBackground(new Color(192, 0, 0));
        btnDeleteUser.setForeground(Color.WHITE);
        btnDeleteUser.setOpaque(true);
        btnDeleteUser.setContentAreaFilled(true);
        btnDeleteUser.setBorderPainted(false);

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
                Lecturer l = new Lecturer(id, uName, "123456", fName, email, "CNTT");
                if (dataManager.getCurrentLecturer() == null)
                    dataManager.setCurrentLecturer(l);
                newUser = l;
            } else {
                Student s = new Student(id, uName, "123456", fName, email);
                if (dataManager.getCurrentStudent() == null)
                    dataManager.setCurrentStudent(s);
                newUser = s;
            }

            dataManager.getCurrentAdmin().manageUserAccount();
            dataManager.getCurrentAdmin().assignRole(newUser, role);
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
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow < 0) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Vui lòng click chọn 1 tài khoản trên bảng danh sách trước khi bấm Xóa!", "Chưa chọn tài khoản",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String targetUserId = (String) userTableModel.getValueAt(selectedRow, 0);
            String targetFullName = (String) userTableModel.getValueAt(selectedRow, 2);

            if (dataManager.getCurrentAdmin() != null
                    && dataManager.getCurrentAdmin().getUserId().equalsIgnoreCase(targetUserId)) {
                JOptionPane.showMessageDialog(mainFrame, "Không thể xóa tài khoản Admin đang đăng nhập quản trị!",
                        "Từ chối xóa", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    mainFrame,
                    "Bạn có chắc chắn muốn xóa tài khoản " + targetFullName + " khỏi hệ thống?",
                    "Xác nhận xóa tài khoản",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dataManager.getCurrentAdmin().manageUserAccount();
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

        JPanel courseHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        courseHeader.setBorder(new TitledBorder("1. Quản lý Khóa học"));

        lecCourseCombo = new JComboBox<>();
        lecCourseCombo.setPreferredSize(new Dimension(260, 28));
        lecCourseCombo.addActionListener(e -> refreshLecturerTables());

        JTextField txtCourseId = new JTextField(7);
        JTextField txtCourseTitle = new JTextField(18);
        JButton btnCreateCourse = new JButton("Tạo Khóa học Mới");

        courseHeader.add(new JLabel("Khóa học đang chọn:"));
        courseHeader.add(lecCourseCombo);
        courseHeader.add(new JLabel(" | Mã môn mới:"));
        courseHeader.add(txtCourseId);
        courseHeader.add(new JLabel("Tên môn mới:"));
        courseHeader.add(txtCourseTitle);
        courseHeader.add(btnCreateCourse);

        btnCreateCourse.addActionListener(e -> {
            if (dataManager.getCurrentLecturer() == null)
                return;
            String cid = txtCourseId.getText().trim();
            String ctitle = txtCourseTitle.getText().trim();
            if (cid.isEmpty() || ctitle.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập Mã môn và Tên môn!", "Lỗi",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Course c = dataManager.getCurrentLecturer().createCourse(cid, ctitle);
            dataManager.getCourses().add(c);
            if (dataManager.getCurrentStudent() != null) {
                dataManager.getCurrentStudent().enrollCourse(c);
            }
            dataManager.addLog(
                    "Giảng viên " + dataManager.getCurrentLecturer().getFullName() + " đã tạo khóa học: " + ctitle);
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
        JButton btnAddLesson = new JButton("Đăng Bài học");

        addLessonForm.add(new JLabel("Loại:"));
        addLessonForm.add(lessonTypeCombo);
        addLessonForm.add(new JLabel("Tiêu đề:"));
        addLessonForm.add(txtLessonTitle);
        addLessonForm.add(new JLabel("Nội dung/URL:"));
        addLessonForm.add(txtLessonUrl);
        addLessonForm.add(btnAddLesson);
        lessonBox.add(addLessonForm, BorderLayout.SOUTH);

        btnAddLesson.addActionListener(e -> {
            Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
            if (selectedCourse == null || dataManager.getCurrentLecturer() == null)
                return;
            String type = (String) lessonTypeCombo.getSelectedItem();
            String title = txtLessonTitle.getText().trim();
            String url = txtLessonUrl.getText().trim();
            if (title.isEmpty() || url.isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Vui lòng nhập đầy đủ Tiêu đề và Nội dung/URL bài học!");
                return;
            }
            dataManager.getCurrentLecturer().createLesson(selectedCourse, type, title, url);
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
        JButton btnAddAssign = new JButton("Giao Bài tập");

        addAssignForm.add(new JLabel("Loại:"));
        addAssignForm.add(assignTypeCombo);
        addAssignForm.add(new JLabel("Tiêu đề:"));
        addAssignForm.add(txtAssignTitle);
        addAssignForm.add(new JLabel("Hạn nộp sau số ngày:"));
        addAssignForm.add(txtDays);
        addAssignForm.add(btnAddAssign);
        assignBox.add(addAssignForm, BorderLayout.SOUTH);

        btnAddAssign.addActionListener(e -> {
            Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
            if (selectedCourse == null || dataManager.getCurrentLecturer() == null)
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
                dataManager.getCurrentLecturer().createAssignment(selectedCourse, type, title, dueDate);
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
        rightCol.setBorder(new TitledBorder("4. Chấm điểm Bài nộp"));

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
        row2.add(new JLabel("Nhập Điểm số từ 0.0 đến 10.0:"));
        row2.add(txtScore);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField txtFeedback = new JTextField(28);
        row3.add(new JLabel("Nhận xét của Giảng viên:"));
        row3.add(txtFeedback);

        JPanel row4 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnGrade = new JButton("Lưu Điểm & Gửi Thông báo cho Sinh viên");
        btnGrade.setFont(new Font("Arial", Font.BOLD, 12));
        btnGrade.setBackground(new Color(46, 117, 182));
        btnGrade.setForeground(Color.WHITE);
        btnGrade.setOpaque(true);
        btnGrade.setContentAreaFilled(true);
        btnGrade.setBorderPainted(false);
        row4.add(btnGrade);

        btnGrade.addActionListener(e -> {
            Submission sub = (Submission) gradeSubCombo.getSelectedItem();
            Course course = (Course) lecCourseCombo.getSelectedItem();
            if (sub == null || course == null || dataManager.getCurrentLecturer() == null) {
                JOptionPane.showMessageDialog(mainFrame, "Chưa có bài nộp nào để chấm!");
                return;
            }
            try {
                double score = Double.parseDouble(txtScore.getText().trim());
                String fb = txtFeedback.getText().trim();
                if (fb.isEmpty())
                    fb = "Đã chấm điểm";

                dataManager.getCurrentLecturer().gradeSubmission(course, sub, score, fb);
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

        // 1. Khung Đăng ký khóa học
        JPanel topEnroll = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topEnroll.setBorder(new TitledBorder("1. Đăng ký Khóa học"));

        stuCourseCombo = new JComboBox<>();
        stuCourseCombo.setPreferredSize(new Dimension(280, 28));
        JButton btnEnroll = new JButton("Đăng ký Tham gia Khóa học");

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

        // Nút Gửi bài nộp
        JButton btnSubmit = new JButton("Gửi Bài Nộp");
        btnSubmit.setFont(new Font("Arial", Font.BOLD, 12));
        btnSubmit.setBackground(new Color(34, 139, 34));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setOpaque(true);
        btnSubmit.setContentAreaFilled(true);
        btnSubmit.setBorderPainted(false);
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
                "💡 Mọi bài học, bài tập mới hoặc kết quả chấm điểm từ Giảng viên sẽ tự động hiển thị tại đây.");
        lblHint.setBorder(new EmptyBorder(5, 5, 5, 5));
        rightCol.add(lblHint, BorderLayout.SOUTH);

        centerSplit.add(leftCol);
        centerSplit.add(rightCol);
        panel.add(centerSplit, BorderLayout.CENTER);

        return panel;
    }

    // ==================== LÀM MỚI DỮ LIỆU TRÊN TOÀN BỘ GIAO DIỆN
    // ====================
    private void refreshAllViews() {
        // Cập nhật hộp chọn Đổi model.User
        if (userSwitchCombo != null) {
            isUpdatingUserCombo = true;
            User currentSelectedUser = (User) userSwitchCombo.getSelectedItem();
            userSwitchCombo.removeAllItems();
            for (User u : dataManager.getUsers()) {
                userSwitchCombo.addItem(u);
            }
            if (currentSelectedUser != null && dataManager.getUsers().contains(currentSelectedUser)) {
                userSwitchCombo.setSelectedItem(currentSelectedUser);
            }
            isUpdatingUserCombo = false;
        }

        // Cập nhật bảng model.User và System Logs của model.Admin
        if (userTableModel != null) {
            userTableModel.setRowCount(0);
            for (User u : dataManager.getUsers()) {
                userTableModel.addRow(
                        new Object[] { u.getUserId(), u.getUsername(), u.getFullName(), u.getEmail(), u.getRole() });
            }
        }
        if (logTextArea != null) {
            StringBuilder sb = new StringBuilder();
            for (String log : dataManager.getSystemLogs()) {
                sb.append(log).append("\n");
            }
            logTextArea.setText(sb.toString());
        }

        // Cập nhật danh sách khóa học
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

        Course selectedCourse = (Course) lecCourseCombo.getSelectedItem();
        if (selectedCourse != null) {
            for (Lesson l : selectedCourse.getLessons()) {
                lessonTableModel.addRow(new Object[] { l.getLessonId(), l.getLessonType(), l.getTitle(),
                        l.getDuration() + " phút", l.getResourceInfo() });
            }
            for (Assignment a : selectedCourse.getAssignments()) {
                assignmentTableModel.addRow(new Object[] { a.getAssignmentId(), a.getAssignmentType(), a.getTitle(),
                        a.getFormattedDueDate() });
            }
        }

        submissionTableModel.setRowCount(0);
        gradeSubCombo.removeAllItems();
        for (Submission s : dataManager.getSubmissions()) {
            String scoreStr = (s.getStatus() == SubmissionStatus.GRADED) ? String.valueOf(s.getScore()) : "Chưa chấm";
            submissionTableModel.addRow(new Object[] {
                    s.getSubmissionId(), s.getStudent().getFullName(), s.getAssignment().getTitle(),
                    s.getContent(), s.getStatus(), scoreStr, s.getFeedback()
            });
            gradeSubCombo.addItem(s);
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

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(31, 78, 121));
        return btn;
    }
}