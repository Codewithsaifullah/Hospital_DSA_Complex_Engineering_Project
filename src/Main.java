import javax.swing.*;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Intelligent Hospital Emergency and Resource Management System
 * DSA Complex Engineering Project - Java Swing
 * Team: 25CSE04, 25CSE09, 25CSE27
 * Assigned by: Professor Dr. Irfana Memon
 *
 * Academic simulation only. All seeded patient records are fictional.
 */
public class Main extends JFrame {
    static final Color NAVY = new Color(15, 38, 72), BLUE = new Color(27, 91, 170), PALE = new Color(241, 246, 253);
    static final Color BLUE_DARK = new Color(14, 61, 126), SKY = new Color(224, 238, 255), INK = new Color(35, 49, 68);
    static final String FILE = "data/patients.csv";
    static final String APP_USER = "admin@hospital.com", APP_PASS = "Hospital@2026";

    static class Patient {
        String id, name, gender, phone, symptoms, severity, status, doctor, bed;
        int age;
        long arrival;

        Patient(String id, String n, int a, String g, String ph, String sy, String sev, String st, String d, String b,
                long ar) {
            this.id = id;
            name = n;
            age = a;
            gender = g;
            phone = ph;
            symptoms = sy;
            severity = sev;
            status = st;
            doctor = d;
            bed = b;
            arrival = ar;
        }

        int priority() {
            return severity.equals("CRITICAL") ? 1 : severity.equals("HIGH") ? 2 : severity.equals("MEDIUM") ? 3 : 4;
        }
    }

    // Custom singly linked list: master patient collection.
    static class PatientList {
        static class Node {
            Patient p;
            Node next;

            Node(Patient p) {
                this.p = p;
            }
        }

        Node head;
        int size;

        void add(Patient p) {
            Node n = new Node(p);
            if (head == null)
                head = n;
            else {
                Node c = head;
                while (c.next != null)
                    c = c.next;
                c.next = n;
            }
            size++;
        }

        Patient find(String id) {
            for (Node c = head; c != null; c = c.next)
                if (c.p.id.equalsIgnoreCase(id))
                    return c.p;
            return null;
        }

        boolean remove(String id) {
            Node prev = null, c = head;
            while (c != null) {
                if (c.p.id.equalsIgnoreCase(id)) {
                    if (prev == null)
                        head = c.next;
                    else
                        prev.next = c.next;
                    size--;
                    return true;
                }
                prev = c;
                c = c.next;
            }
            return false;
        }

        Patient[] array() {
            Patient[] a = new Patient[size];
            int i = 0;
            for (Node c = head; c != null; c = c.next)
                a[i++] = c.p;
            return a;
        }
    }

    // Custom binary min-heap: severity first, arrival sequence as tie-break.
    static class MinHeap {
        Patient[] a = new Patient[16];
        int n;

        boolean before(Patient x, Patient y) {
            return x.priority() < y.priority() || (x.priority() == y.priority() && x.arrival < y.arrival);
        }

        void add(Patient p) {
            if (n == a.length)
                a = Arrays.copyOf(a, a.length * 2);
            a[n] = p;
            up(n++);
        }

        void up(int i) {
            while (i > 0) {
                int p = (i - 1) / 2;
                if (!before(a[i], a[p]))
                    break;
                swap(i, p);
                i = p;
            }
        }

        void down(int i) {
            while (true) {
                int l = i * 2 + 1, r = l + 1, s = i;
                if (l < n && before(a[l], a[s]))
                    s = l;
                if (r < n && before(a[r], a[s]))
                    s = r;
                if (s == i)
                    break;
                swap(i, s);
                i = s;
            }
        }

        void swap(int i, int j) {
            Patient t = a[i];
            a[i] = a[j];
            a[j] = t;
        }

        Patient poll() {
            if (n == 0)
                return null;
            Patient p = a[0];
            a[0] = a[--n];
            if (n > 0)
                down(0);
            return p;
        }

        boolean empty() {
            return n == 0;
        }
    }

    // Custom hash table with separate chaining: patient ID index.
    static class IdHash {
        static class Entry {
            String k;
            Patient v;
            Entry next;

            Entry(String k, Patient v) {
                this.k = k;
                this.v = v;
            }
        }

        Entry[] b = new Entry[101];

        int ix(String k) {
            return (k.toUpperCase().hashCode() & 0x7fffffff) % b.length;
        }

        void put(Patient p) {
            String k = p.id.toUpperCase();
            int i = ix(k);
            for (Entry e = b[i]; e != null; e = e.next)
                if (e.k.equals(k)) {
                    e.v = p;
                    return;
                }
            Entry e = new Entry(k, p);
            e.next = b[i];
            b[i] = e;
        }

        Patient get(String k) {
            if (k == null)
                return null;
            for (Entry e = b[ix(k)]; e != null; e = e.next)
                if (e.k.equalsIgnoreCase(k))
                    return e.v;
            return null;
        }

        void clear() {
            b = new Entry[101];
        }
    }

    // Custom BST name index.
    static class NameBST {
        static class Node {
            Patient p;
            Node l, r;

            Node(Patient p) {
                this.p = p;
            }
        }

        Node root;

        void add(Patient p) {
            root = add(root, p);
        }

        Node add(Node n, Patient p) {
            if (n == null)
                return new Node(p);
            int c = p.name.compareToIgnoreCase(n.p.name);
            if (c < 0)
                n.l = add(n.l, p);
            else if (c > 0)
                n.r = add(n.r, p);
            else
                n.p = p;
            return n;
        }

        Patient find(String name) {
            Node n = root;
            while (n != null) {
                int c = name.compareToIgnoreCase(n.p.name);
                if (c == 0)
                    return n.p;
                n = c < 0 ? n.l : n.r;
            }
            return null;
        }
    }

    // Custom linked FIFO queue.
    static class LinkedQueue<T> {
        static class Node<T> {
            T v;
            Node<T> n;

            Node(T v) {
                this.v = v;
            }
        }

        Node<T> f, r;
        int size;

        void offer(T v) {
            Node<T> x = new Node<T>(v);
            if (r == null)
                f = r = x;
            else {
                r.n = x;
                r = x;
            }
            size++;
        }

        T poll() {
            if (f == null)
                return null;
            T v = f.v;
            f = f.n;
            if (f == null)
                r = null;
            size--;
            return v;
        }
    }

    PatientList patients = new PatientList();
    IdHash idIndex = new IdHash();
    NameBST nameIndex = new NameBST();
    long nextArrival = 1;
    DefaultTableModel model;
    JTable table;
    JTextField id, name, age, phone, symptoms, search;
    JComboBox<String> gender, severity;
    JLabel total, waiting, critical, availableBeds;
    String[] doctors = { "D101 - Dr. Ayesha", "D102 - Dr. Hamza", "D103 - Dr. Sara", "D104 - Dr. Bilal" };
    boolean[] doctorBusy = new boolean[4];
    boolean[] bedBusy = new boolean[12];

    public Main() {
        super("Hospital Emergency & Resource Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1080, 680));
        setLocationRelativeTo(null);
        load();
        build();
        refresh();
    }

    static void showLogin() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    static class LoginFrame extends JFrame {
        JTextField username = new JTextField("admin@hospital.com", 22);
        JPasswordField password = new JPasswordField(22);
        JLabel message = new JLabel("Secure staff portal access");

        LoginFrame() {
            super("Hospital Care | Staff Login");
            setDefaultCloseOperation(EXIT_ON_CLOSE);
            setSize(900, 590);
            setResizable(false);
            setLocationRelativeTo(null);
            JPanel base = new JPanel(new GridLayout(1, 2));
            base.setBackground(Color.WHITE);
            JPanel brand = new JPanel(new GridBagLayout()) {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D x = (Graphics2D) g.create();
                    x.setPaint(new GradientPaint(0, 0, new Color(12, 37, 76), getWidth(), getHeight(),
                            new Color(35, 111, 190)));
                    x.fillRect(0, 0, getWidth(), getHeight());
                    x.dispose();
                }
            };
            brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
            brand.setBorder(BorderFactory.createEmptyBorder(65, 42, 45, 35));
            JLabel mark = new JLabel("✚  HOSPITAL CARE");
            mark.setForeground(Color.WHITE);
            mark.setFont(new Font("Segoe UI", Font.BOLD, 27));
            JLabel title = new JLabel("<html><b>Emergency &<br>Resource Management</b></html>");
            title.setForeground(Color.WHITE);
            title.setFont(new Font("Segoe UI", Font.BOLD, 29));
            JLabel desc = new JLabel(
                    "<html><font color='#DCEBFF'>Integrated patient records<br>Emergency prioritization<br>Resource coordination</font></html>");
            desc.setFont(new Font("Segoe UI", Font.PLAIN, 16));
            brand.add(mark);
            brand.add(Box.createVerticalStrut(65));
            brand.add(title);
            brand.add(Box.createVerticalStrut(22));
            brand.add(desc);
            brand.add(Box.createVerticalGlue());
            JLabel department = new JLabel("COMPUTER SYSTEMS ENGINEERING");
            department.setForeground(new Color(210, 228, 250));
            department.setFont(new Font("Segoe UI", Font.BOLD, 10));
            brand.add(department);
            JPanel form = new JPanel();
            form.setBackground(Color.WHITE);
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setBorder(BorderFactory.createEmptyBorder(68, 52, 45, 52));
            JLabel welcome = new JLabel("Welcome back");
            welcome.setFont(new Font("Segoe UI", Font.BOLD, 29));
            welcome.setForeground(NAVY);
            JLabel sub = new JLabel("Sign in to continue to the hospital portal");
            sub.setForeground(new Color(105, 120, 140));
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            styleInput(username);
            styleInput(password);
            form.add(welcome);
            form.add(Box.createVerticalStrut(9));
            form.add(sub);
            form.add(Box.createVerticalStrut(35));
            form.add(fieldLabel("EMAIL / USERNAME"));
            form.add(Box.createVerticalStrut(8));
            form.add(username);
            form.add(Box.createVerticalStrut(20));
            form.add(fieldLabel("PASSWORD"));
            form.add(Box.createVerticalStrut(8));
            form.add(password);
            form.add(Box.createVerticalStrut(18));
            message.setForeground(new Color(100, 115, 135));
            message.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            form.add(message);
            form.add(Box.createVerticalStrut(14));
            JButton login = styledButton("  SIGN IN  →  ");
            login.setAlignmentX(Component.LEFT_ALIGNMENT);
            login.addActionListener(e -> authenticate());
            form.add(login);
            form.add(Box.createVerticalStrut(16));
            JLabel hint = new JLabel("<html><font color='#718096'>Authorized staff access only</font></html>");
            form.add(hint);
            form.add(Box.createVerticalGlue());
            JLabel copyright = new JLabel(
                    "<html><div style='text-align:center'>© 2026 ALL RIGHTS RESERVED<br><b>25CSE04  •  25CSE09  •  25CSE27</b><br>DSA | 25 Batch | QUEST Nawabshah</div></html>",
                    SwingConstants.CENTER);
            copyright.setForeground(new Color(85, 105, 132));
            copyright.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            copyright.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(Box.createVerticalStrut(18));
            form.add(copyright);
            base.add(brand);
            base.add(form);
            setContentPane(base);
            getRootPane().setDefaultButton(login);
        }

        JLabel fieldLabel(String text) {
            JLabel l = new JLabel(text);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(new Color(75, 91, 112));
            return l;
        }

        void styleInput(JTextField f) {
            f.setMaximumSize(new Dimension(330, 43));
            f.setPreferredSize(new Dimension(330, 43));
            f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(205, 218, 235)),
                    BorderFactory.createEmptyBorder(9, 12, 9, 12)));
            f.setBackground(new Color(249, 251, 254));
        }

        void authenticate() {
            String u = username.getText().trim();
            String p = new String(password.getPassword());
            if (APP_USER.equalsIgnoreCase(u) && APP_PASS.equals(p)) {
                dispose();
                Main app = new Main();
                app.setVisible(true);
            } else {
                message.setText("Incorrect username or password. Please try again.");
                message.setForeground(new Color(190, 55, 55));
                password.setText("");
            }
        }
    }

    static JButton styledButton(String text) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                ButtonModel m = getModel();
                boolean hot = m.isRollover(), down = m.isPressed();
                Color top = down ? new Color(7, 43, 91) : (hot ? new Color(38, 125, 220) : new Color(38, 103, 181));
                Color bottom = down ? new Color(10, 57, 112) : (hot ? new Color(12, 75, 153) : new Color(20, 76, 143));
                int y = down ? 3 : hot ? 1 : 2;
                g2.setColor(new Color(10, 35, 70, hot ? 65 : 38));
                g2.fillRoundRect(1, 5, getWidth() - 2, getHeight() - 6, 15, 15);
                g2.setPaint(new GradientPaint(0, y, top, 0, getHeight(), bottom));
                g2.fillRoundRect(1, y, getWidth() - 3, getHeight() - 7, 14, 14);
                if (hot) {
                    g2.setColor(new Color(255, 255, 255, 85));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(2, y + 1, getWidth() - 5, getHeight() - 10, 13, 13);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(BLUE);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(11, 19, 14, 19));
        b.setRolloverEnabled(true);
        b.setPreferredSize(new Dimension(Math.max(138, b.getPreferredSize().width + 24), 44));
        b.setToolTipText(text.replaceAll("[^A-Za-z ]", "").trim());
        return b;
    }

    JPanel page(String title, String sub) {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(PALE);
        p.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JLabel h = new JLabel("<html><b style='font-size:23px;color:#122D53'>" + title
                + "</b><br><span style='color:#64748b'>" + sub + "</span></html>");
        p.add(h, BorderLayout.NORTH);
        return p;
    }

    JButton btn(String s) {
        return styledButton(s);
    }

    void build() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PALE);
        setContentPane(root);
        JPanel side = new JPanel();
        side.setBackground(NAVY);
        side.setPreferredSize(new Dimension(225, 0));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel(
                "<html><b>✚ HOSPITAL<br>CARE SYSTEM</b><br><small>EMERGENCY & RESOURCE PORTAL</small></html>");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 10));
        side.add(logo);
        JLabel foot = new JLabel(
                "<html><font color='white'>Computer Systems Engineering<br>Offline academic demo</font></html>");
        foot.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 10));
        side.add(Box.createVerticalGlue());
        side.add(foot);
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setOpaque(true);
        tabs.setBackground(PALE);
        tabs.setForeground(NAVY);
        tabs.setBorder(BorderFactory.createEmptyBorder(7, 9, 0, 9));
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setUI(new BasicTabbedPaneUI() {
            protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(10, 15, 10, 15);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(1, 1, 1, 1);
            }

            protected void paintTabBackground(Graphics g, int placement, int index, int x, int y, int w, int h,
                    boolean selected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean over = index == getRolloverTab();
                Color c = selected ? new Color(24, 88, 160)
                        : (over ? new Color(207, 227, 250) : new Color(235, 243, 252));
                g2.setColor(c);
                g2.fillRoundRect(x + 2, y + 2, w - 4, h - 3, 13, 13);
                if (selected) {
                    g2.setColor(new Color(75, 157, 245));
                    g2.fillRoundRect(x + 9, y + h - 5, w - 18, 3, 4, 4);
                } else if (over) {
                    g2.setColor(new Color(75, 139, 210));
                    g2.drawRoundRect(x + 2, y + 2, w - 5, h - 4, 13, 13);
                }
                g2.dispose();
            }

            protected void paintText(Graphics g, int placement, Font font, FontMetrics metrics, int index, String title,
                    Rectangle textRect, boolean selected) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setFont(font);
                boolean over = index == getRolloverTab();
                g2.setColor(selected ? Color.WHITE : (over ? new Color(13, 74, 145) : new Color(35, 58, 88)));
                super.paintText(g2, placement, font, metrics, index, title, textRect, selected);
                g2.dispose();
            }
        });
        UIManager.put("TabbedPane.contentAreaColor", PALE);
        UIManager.put("TabbedPane.selected", new Color(24, 88, 160));
        UIManager.put("TabbedPane.focus", new Color(24, 88, 160));
        UIManager.put("TabbedPane.darkShadow", new Color(190, 210, 235));
        UIManager.put("TabbedPane.light", Color.WHITE);
        UIManager.put("TabbedPane.highlight", Color.WHITE);
        tabs.addTab("⌂ Dashboard", dashboard());
        tabs.addTab("✚ Register Patient", register());
        tabs.addTab("▤ Patient Records", records());
        tabs.addTab("⚑ Emergency Queue", queue());
        tabs.addTab("♙ Resources", resources());
        tabs.addTab("⌘ DSA Analysis", analysis());
        tabs.addTab("ⓘ About", about());
        tabs.setSelectedIndex(0);
        JPanel shell = new JPanel(new BorderLayout());
        shell.setBackground(PALE);
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 229, 241)),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)));
        JLabel topTitle = new JLabel("  HOSPITAL OPERATIONS  /  STAFF WORKSPACE");
        topTitle.setForeground(new Color(76, 95, 120));
        topTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        JButton logout = styledButton("↪  Logout");
        logout.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                showLogin();
            }
        });
        topbar.add(topTitle, BorderLayout.WEST);
        topbar.add(logout, BorderLayout.EAST);
        shell.add(topbar, BorderLayout.NORTH);
        shell.add(tabs, BorderLayout.CENTER);
        root.add(side, BorderLayout.WEST);
        root.add(shell, BorderLayout.CENTER);
    }

    void selectTabByTitle(String part) {
        for (Window w : Window.getWindows())
            if (w instanceof Main) {
                Main m = (Main) w;
                for (Component c : m.getContentPane().getComponents())
                    if (c instanceof JPanel) {
                        findTabs((Container) c, part);
                    }
            }
    }

    void findTabs(Container c, String part) {
        for (Component x : c.getComponents()) {
            if (x instanceof JTabbedPane) {
                JTabbedPane t = (JTabbedPane) x;
                for (int i = 0; i < t.getTabCount(); i++)
                    if (t.getTitleAt(i).contains(part)) {
                        t.setSelectedIndex(i);
                        return;
                    }
            }
            if (x instanceof Container)
                findTabs((Container) x, part);
        }
    }

    JLabel stat(JPanel p, String title, String value, Color c) {
        JPanel x = new JPanel(new BorderLayout());
        x.setBackground(Color.WHITE);
        x.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, c),
                BorderFactory.createEmptyBorder(18, 14, 18, 14)));
        JLabel a = new JLabel(title), b = new JLabel(value);
        a.setForeground(Color.GRAY);
        b.setForeground(c);
        b.setFont(new Font("Segoe UI", Font.BOLD, 29));
        x.add(a, BorderLayout.NORTH);
        x.add(b, BorderLayout.CENTER);
        p.add(x);
        return b;
    }

    JPanel dashboard() {
        JPanel p = page("Hospital Operations Dashboard", "Patient flow • emergency priority • resource coordination");
        JPanel body = new JPanel(new BorderLayout(12, 12));
        body.setOpaque(false);
        JPanel cards = new JPanel(new GridLayout(1, 4, 12, 12));
        cards.setOpaque(false);
        total = stat(cards, "REGISTERED PATIENTS", "0", BLUE);
        waiting = stat(cards, "WAITING CASES", "0", new Color(190, 125, 25));
        critical = stat(cards, "CRITICAL CASES", "0", new Color(190, 55, 55));
        availableBeds = stat(cards, "AVAILABLE BEDS", "12", new Color(30, 140, 100));
        JTextArea info = new JTextArea(
                "WELCOME TO HOSPITAL EMERGENCY MANAGEMENT\n\nA unified workspace for patient registration, emergency case prioritization, treatment workflow and hospital resource coordination.\n\nQUICK WORKFLOW\n1. Register a patient and record case details.\n2. Review the emergency priority queue.\n3. Assign an available doctor and bed.\n4. Track patient status and update records.\n5. Complete treatment to release allocated resources.\n\nSYSTEM HIGHLIGHTS\n• Priority scheduling using a custom binary min-heap.\n• Fast patient ID retrieval through a hash table.\n• Structured patient records using a linked list.\n• Persistent storage through CSV file handling.");
        info.setEditable(false);
        info.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        info.setForeground(INK);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        actions.setOpaque(false);
        JButton registerNow = btn("✚  Register New Patient");
        registerNow.addActionListener(e -> selectTabByTitle("Register Patient"));
        JButton queueNow = btn("⚑  Open Emergency Queue");
        queueNow.addActionListener(e -> selectTabByTitle("Emergency Queue"));
        JButton recordsNow = btn("▤  View Patient Records");
        recordsNow.addActionListener(e -> selectTabByTitle("Patient Records"));
        actions.add(registerNow);
        actions.add(queueNow);
        actions.add(recordsNow);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.setOpaque(false);
        center.add(new JScrollPane(info), BorderLayout.CENTER);
        center.add(actions, BorderLayout.SOUTH);
        body.add(cards, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    JPanel register() {
        JPanel p = page("Patient Registration", "Add a patient record to the local CSV-backed system");
        JPanel f = new JPanel(new GridBagLayout());
        f.setBackground(Color.WHITE);
        f.setBorder(
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(215, 227, 242), 1, true),
                        BorderFactory.createEmptyBorder(25, 25, 25, 25)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(9, 9, 9, 9);
        g.fill = GridBagConstraints.HORIZONTAL;
        id = field();
        name = field();
        age = field();
        phone = field();
        symptoms = field();
        gender = new JComboBox<>(new String[] { "Female", "Male", "Other" });
        severity = new JComboBox<>(new String[] { "CRITICAL", "HIGH", "MEDIUM", "LOW" });
        String[] labels = { "Patient ID", "Full Name", "Age", "Gender", "Phone", "Symptoms / Notes", "Demo Severity" };
        JComponent[] comps = { id, name, age, gender, phone, symptoms, severity };
        for (int i = 0; i < labels.length; i++) {
            g.gridy = i;
            g.gridx = 0;
            g.weightx = 0;
            JLabel lab = new JLabel(labels[i]);
            lab.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lab.setForeground(NAVY);
            f.add(lab, g);
            g.gridx = 1;
            g.weightx = 1;
            f.add(comps[i], g);
        }
        JButton save = btn("Register Patient");
        save.addActionListener(e -> addPatient());
        g.gridx = 1;
        g.gridy = 7;
        f.add(save, g);
        JLabel note = new JLabel("Severity labels are academic demo categories, not medical advice.");
        note.setForeground(new Color(150, 90, 20));
        g.gridy = 8;
        f.add(note, g);
        p.add(f, BorderLayout.CENTER);
        return p;
    }

    JTextField field() {
        JTextField f = new JTextField(25);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setForeground(INK);
        f.setBackground(new Color(249, 252, 255));
        f.setCaretColor(BLUE);
        f.setBorder(
                BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(195, 213, 235), 1, true),
                        BorderFactory.createEmptyBorder(9, 11, 9, 11)));
        return f;
    }

    JPanel records() {
        JPanel p = page("Patient Records", "Search, inspect and update treatment status");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        search = field();
        search.setColumns(16);
        JButton s = btn("Search ID"), sn = btn("Search Name"), all = btn("Show All"), edit = btn("Edit Selected"),
                del = btn("Delete Selected"), done = btn("Mark Treated");
        s.addActionListener(e -> findPatient());
        sn.addActionListener(e -> findPatientByName());
        all.addActionListener(e -> showRows(patients.array()));
        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());
        done.addActionListener(e -> markTreated());
        top.add(new JLabel("Patient ID"));
        top.add(search);
        top.add(s);
        top.add(sn);
        top.add(all);
        top.add(edit);
        top.add(del);
        top.add(done);
        model = new DefaultTableModel(
                new String[] { "ID", "Name", "Age", "Gender", "Phone", "Severity", "Status", "Doctor", "Bed" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(27);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JPanel c = new JPanel(new BorderLayout(8, 8));
        c.setOpaque(false);
        c.add(top, BorderLayout.NORTH);
        c.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    JPanel queue() {
        JPanel p = page("Emergency Priority Queue",
                "Custom binary min-heap: severity first, arrival sequence breaks ties");
        JTextArea area = new JTextArea(queueText());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        JButton refresh = btn("Refresh Queue");
        refresh.addActionListener(e -> area.setText(queueText()));
        JPanel c = new JPanel(new BorderLayout(8, 8));
        c.setOpaque(false);
        c.add(refresh, BorderLayout.NORTH);
        c.add(new JScrollPane(area), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    JPanel resources() {
        JPanel p = page("Doctor & Bed Resources",
                "Assign the next waiting patient to an available demo doctor and bed");
        JTextArea area = new JTextArea(resourceText());
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        JButton assign = btn("Assign Next Priority Patient"), refresh = btn("Refresh Resources");
        assign.addActionListener(e -> {
            assignNext();
            area.setText(resourceText());
            refresh();
        });
        refresh.addActionListener(e -> area.setText(resourceText()));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(assign);
        buttons.add(refresh);
        JPanel c = new JPanel(new BorderLayout(8, 8));
        c.setOpaque(false);
        c.add(buttons, BorderLayout.NORTH);
        c.add(new JScrollPane(area), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    JPanel analysis() {
        JPanel p = page("DSA Implementation & Analysis",
                "Design rationale • algorithm selection • complexity • system integration");
        JTextArea t = new JTextArea("DSA DESIGN RATIONALE & IMPLEMENTATION\n\n" +
                "1. SINGLY LINKED LIST – MASTER PATIENT STORE\n" +
                "Each node stores a Patient object and a reference to the next node. It provides dynamic record storage without a fixed array capacity. Searching is O(n); append in this implementation is O(n).\n"
                +
                "Why selected: patient records can grow during operation and the structure demonstrates node-based dynamic memory organization.\n\n"
                +
                "2. BINARY MIN-HEAP – EMERGENCY PRIORITY SCHEDULING\n" +
                "The heap orders CRITICAL, HIGH, MEDIUM and LOW cases. Arrival sequence is the tie-breaker when severity is equal. Insert and remove-min are O(log n); peek is O(1).\n"
                +
                "Why selected: the application repeatedly needs the most urgent waiting case. A heap avoids sorting the full patient list for each next-patient selection.\n\n"
                +
                "3. HASH TABLE WITH SEPARATE CHAINING – PATIENT ID INDEX\n" +
                "A patient ID is converted to a bucket index. Collisions are handled using linked chains. Lookup is O(1) on average and O(n) in the worst case.\n"
                +
                "Why selected: IDs are unique keys and staff need direct retrieval by patient ID.\n\n" +
                "4. BINARY SEARCH TREE – NAME INDEX\n" +
                "Names are arranged using lexicographical comparison. Average search is O(log n) for a reasonably balanced tree; worst case is O(n) if skewed. This is an ordinary, non-self-balancing BST.\n"
                +
                "Why selected: it demonstrates ordered key lookup and tree-based indexing.\n\n" +
                "5. LINKED FIFO QUEUE – ARRIVAL ORDER\n" +
                "The linked queue maintains front and rear references. Enqueue and dequeue are O(1).\n" +
                "Why selected: it demonstrates first-come-first-served processing separately from severity-based priority scheduling.\n\n"
                +
                "ALGORITHMS\n" +
                "• Merge Sort: divide-and-conquer sorting; O(n log n) time and O(n) auxiliary space.\n" +
                "• Insertion Sort: used to order IDs for binary-search demonstration; O(n²) worst-case time.\n" +
                "• Linear Search: checks records sequentially; O(n).\n" +
                "• Binary Search: halves a sorted search range; O(log n), and requires sorted input.\n\n" +
                "INTEGRATION FLOW\n" +
                "CSV load → Patient objects → linked-list master store → rebuild hash/BST indexes → construct priority heap for waiting cases → GUI operations → persist changes to CSV.\n\n"
                +
                "WHY MULTIPLE STRUCTURES?\n" +
                "No single structure is optimal for every operation. The linked list manages dynamic records, heap schedules urgent cases, hash table accelerates ID lookup, BST demonstrates name indexing and linked queue preserves FIFO order. Their integration demonstrates selecting a structure according to an engineering requirement.\n\n"
                +
                "PERFORMANCE NOTE\n" +
                "The live timings below are machine-dependent illustrations, not a formal benchmark. Theoretical complexity explains how resource requirements grow with input size.\n\nLIVE DEMO\n");
        t.setEditable(false);
        t.setFont(new Font("Consolas", Font.PLAIN, 13));
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        JButton run = btn("▶  Run Sorting / Search Demo");
        run.addActionListener(e -> {
            Patient[] data = patients.array();
            long start = System.nanoTime();
            Patient[] sorted = mergeSort(data.clone());
            long merge = System.nanoTime() - start;
            start = System.nanoTime();
            Patient found = data.length == 0 ? null : linear(data, data[0].id);
            long linearTime = System.nanoTime() - start;
            Patient[] byId = data.clone();
            for (int i = 1; i < byId.length; i++) {
                Patient key = byId[i];
                int j = i - 1;
                while (j >= 0 && byId[j].id.compareToIgnoreCase(key.id) > 0) {
                    byId[j + 1] = byId[j];
                    j--;
                }
                byId[j + 1] = key;
            }
            start = System.nanoTime();
            Patient binary = null;
            if (byId.length > 0) {
                int lo = 0, hi = byId.length - 1;
                String key = byId[byId.length / 2].id;
                while (lo <= hi) {
                    int mid = (lo + hi) / 2;
                    int c = byId[mid].id.compareToIgnoreCase(key);
                    if (c == 0) {
                        binary = byId[mid];
                        break;
                    }
                    if (c < 0)
                        lo = mid + 1;
                    else
                        hi = mid - 1;
                }
            }
            long binaryTime = System.nanoTime() - start;
            t.append("\nCURRENT DATASET: " + data.length + " records\nMerge sort by name: " + merge
                    + " ns\nLinear search by ID: " + linearTime + " ns\nBinary search by ID: " + binaryTime
                    + " ns\nRecords found: " + (found != null && binary != null) + "\n");
        });
        JPanel c = new JPanel(new BorderLayout(8, 8));
        c.setOpaque(false);
        c.add(new JScrollPane(t), BorderLayout.CENTER);
        c.add(run, BorderLayout.SOUTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    JPanel about() {
        JPanel p = page("About the Project", "Project identity • academic details • development team");
        JPanel content = new JPanel(new BorderLayout(14, 14));
        content.setOpaque(false);
        JPanel hero = new JPanel(new BorderLayout(15, 10)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D x = (Graphics2D) g.create();
                x.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                x.setPaint(new GradientPaint(0, 0, new Color(13, 43, 84), getWidth(), getHeight(),
                        new Color(36, 111, 190)));
                x.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                x.setColor(new Color(255, 255, 255, 25));
                for (int i = 0; i < 8; i++)
                    x.fillOval(getWidth() - 180 + i * 23, 18 + i * 9, 95, 95);
                x.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        JLabel project = new JLabel("✚  HOSPITAL CARE");
        project.setForeground(Color.WHITE);
        project.setFont(new Font("Segoe UI", Font.BOLD, 27));
        JLabel sub = new JLabel("EMERGENCY & RESOURCE MANAGEMENT SYSTEM");
        sub.setForeground(new Color(218, 235, 255));
        sub.setFont(new Font("Segoe UI", Font.BOLD, 13));
        JLabel subject = new JLabel("DATA STRUCTURES & ALGORITHMS  |  COMPLEX ENGINEERING PROJECT");
        subject.setForeground(new Color(210, 230, 255));
        subject.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        heroText.add(project);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(sub);
        heroText.add(Box.createVerticalStrut(12));
        heroText.add(subject);
        JLabel emblem = new JLabel(
                "<html><div style='text-align:center;color:white;font-size:38px'>✚<br><span style='font-size:10px'>DSA</span></div></html>",
                SwingConstants.CENTER);
        emblem.setPreferredSize(new Dimension(110, 95));
        emblem.setBorder(BorderFactory.createLineBorder(new Color(180, 215, 255), 2, true));
        hero.add(heroText, BorderLayout.CENTER);
        hero.add(emblem, BorderLayout.EAST);
        JTextArea t = new JTextArea(
                "PROJECT TITLE\nIntelligent Hospital Emergency and Resource Management System using Data Structures and Algorithms\n\nSUBJECT\nData Structures and Algorithms (DSA) – Complex Engineering Problem\n\nASSIGNED BY\nProfessor Dr. Irfana Memon\n\nDEVELOPED BY\n25CSE04\n25CSE09\n25CSE27\n\nDEPARTMENT\nComputer Systems Engineering\n\nUNIVERSITY\nQuaid-e-Awam University of Engineering, Science & Technology (QUEST), Nawabshah, Sindh, Pakistan\n\nBATCH & SUBJECT\n25 Batch | Data Structures and Algorithms (DSA)\n\nTECHNOLOGY\nJava Swing • Manually Implemented Data Structures • CSV File Handling\n\nALL COPYRIGHTS RESERVED\n© 2026 | 25CSE04 • 25CSE09 • 25CSE27");
        t.setEditable(false);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        t.setForeground(INK);
        t.setBackground(Color.WHITE);
        t.setBorder(BorderFactory.createEmptyBorder(22, 25, 22, 25));
        JPanel infoCard = new JPanel(new BorderLayout());
        infoCard.setBackground(Color.WHITE);
        infoCard.setBorder(BorderFactory.createLineBorder(new Color(215, 227, 242), 1, true));
        infoCard.add(t, BorderLayout.CENTER);
        JLabel footer = new JLabel("DESIGNED & DEVELOPED BY TEAM 25CSE04  •  25CSE09  •  25CSE27",
                SwingConstants.CENTER);
        footer.setForeground(new Color(83, 105, 132));
        footer.setFont(new Font("Segoe UI", Font.BOLD, 11));
        content.add(hero, BorderLayout.NORTH);
        content.add(infoCard, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        p.add(content, BorderLayout.CENTER);
        return p;
    }

    void addPatient() {
        try {
            String pid = id.getText().trim().toUpperCase(), nm = name.getText().trim(), ph = phone.getText().trim(),
                    sy = symptoms.getText().trim();
            int ag = Integer.parseInt(age.getText().trim());
            if (pid.isEmpty() || nm.isEmpty() || ph.isEmpty() || sy.isEmpty())
                throw new Exception("Complete all fields.");
            if (ag < 0 || ag > 120)
                throw new Exception("Age must be 0 to 120.");
            if (idIndex.get(pid) != null)
                throw new Exception("Patient ID already exists.");
            Patient p = new Patient(pid, nm, ag, (String) gender.getSelectedItem(), ph, sy,
                    (String) severity.getSelectedItem(), "WAITING", "", "", nextArrival++);
            patients.add(p);
            index();
            save();
            refresh();
            JOptionPane.showMessageDialog(this, "Patient registered and saved.");
            id.setText("");
            name.setText("");
            age.setText("");
            phone.setText("");
            symptoms.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be numeric.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation", JOptionPane.WARNING_MESSAGE);
        }
    }

    void findPatient() {
        Patient p = idIndex.get(search.getText().trim());
        if (p == null)
            JOptionPane.showMessageDialog(this, "Patient ID not found.");
        else
            showRows(new Patient[] { p });
    }

    void findPatientByName() {
        Patient p = nameIndex.find(search.getText().trim());
        if (p == null)
            JOptionPane.showMessageDialog(this, "Patient name not found.");
        else
            showRows(new Patient[] { p });
    }

    Patient selectedPatient() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient row first.");
            return null;
        }
        return idIndex.get(String.valueOf(model.getValueAt(r, 0)));
    }

    void editSelected() {
        Patient p = selectedPatient();
        if (p == null)
            return;
        JTextField nm = new JTextField(p.name), ag = new JTextField(String.valueOf(p.age)),
                ph = new JTextField(p.phone), sy = new JTextField(p.symptoms);
        JComboBox<String> sev = new JComboBox<>(new String[] { "CRITICAL", "HIGH", "MEDIUM", "LOW" });
        sev.setSelectedItem(p.severity);
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Name"));
        form.add(nm);
        form.add(new JLabel("Age"));
        form.add(ag);
        form.add(new JLabel("Phone"));
        form.add(ph);
        form.add(new JLabel("Symptoms / Notes"));
        form.add(sy);
        form.add(new JLabel("Severity"));
        form.add(sev);
        if (JOptionPane.showConfirmDialog(this, form, "Edit Patient " + p.id,
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                int a = Integer.parseInt(ag.getText().trim());
                if (nm.getText().trim().isEmpty() || ph.getText().trim().isEmpty() || sy.getText().trim().isEmpty()
                        || a < 0 || a > 120)
                    throw new Exception("Enter valid non-empty values and age 0-120.");
                p.name = nm.getText().trim();
                p.age = a;
                p.phone = ph.getText().trim();
                p.symptoms = sy.getText().trim();
                p.severity = (String) sev.getSelectedItem();
                index();
                save();
                refresh();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid update: " + ex.getMessage());
            }
        }
    }

    void deleteSelected() {
        Patient p = selectedPatient();
        if (p == null)
            return;
        if (JOptionPane.showConfirmDialog(this, "Delete " + p.name + " (" + p.id + ")?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
            return;
        release(p);
        patients.remove(p.id);
        index();
        save();
        refresh();
    }

    void markTreated() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a patient row.");
            return;
        }
        Patient p = idIndex.get(String.valueOf(model.getValueAt(r, 0)));
        if (p != null) {
            release(p);
            p.status = "TREATED";
            save();
            refresh();
            JOptionPane.showMessageDialog(this, "Status updated to TREATED.");
        }
    }

    void assignNext() {
        MinHeap h = waitingHeap();
        Patient p = h.poll();
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No waiting patients.");
            return;
        }
        int d = -1, b = -1;
        for (int i = 0; i < doctorBusy.length; i++)
            if (!doctorBusy[i]) {
                d = i;
                break;
            }
        for (int i = 0; i < bedBusy.length; i++)
            if (!bedBusy[i]) {
                b = i;
                break;
            }
        if (d < 0 || b < 0) {
            JOptionPane.showMessageDialog(this, "No available doctor or bed. Patient remains waiting.");
            return;
        }
        doctorBusy[d] = true;
        bedBusy[b] = true;
        p.doctor = doctors[d];
        p.bed = "B" + String.format("%02d", b + 1);
        p.status = "IN TREATMENT";
        save();
        refresh();
        JOptionPane.showMessageDialog(this, p.name + " assigned to " + doctors[d] + " and " + p.bed + ".");
    }

    void release(Patient p) {
        if (!p.doctor.isEmpty()) {
            for (int i = 0; i < doctors.length; i++)
                if (doctors[i].equals(p.doctor))
                    doctorBusy[i] = false;
        }
        if (!p.bed.isEmpty()) {
            try {
                int i = Integer.parseInt(p.bed.substring(1)) - 1;
                if (i >= 0 && i < bedBusy.length)
                    bedBusy[i] = false;
            } catch (Exception ignored) {
            }
        }
        p.doctor = "";
        p.bed = "";
    }

    String resourceText() {
        StringBuilder s = new StringBuilder("DOCTORS\n");
        for (int i = 0; i < doctors.length; i++)
            s.append(doctors[i]).append(doctorBusy[i] ? "  [BUSY]" : "  [AVAILABLE]").append("\n");
        s.append("\nBEDS\n");
        for (int i = 0; i < bedBusy.length; i++)
            s.append("B").append(String.format("%02d", i + 1)).append(bedBusy[i] ? " [OCCUPIED]" : " [AVAILABLE]")
                    .append(i % 4 == 3 ? "\n" : "    ");
        return s.toString();
    }

    MinHeap waitingHeap() {
        MinHeap h = new MinHeap();
        for (Patient p : patients.array())
            if (p.status.equals("WAITING"))
                h.add(p);
        return h;
    }

    String queueText() {
        MinHeap h = waitingHeap();
        StringBuilder s = new StringBuilder(
                "SEVERITY   ARRIVAL   PATIENT ID   NAME\n------------------------------------------------\n");
        while (!h.empty()) {
            Patient p = h.poll();
            s.append(String.format("%-10s %-8d %-12s %s%n", p.severity, p.arrival, p.id, p.name));
        }
        if (patients.size == 0)
            s.append("No records available.");
        return s.toString();
    }

    void showRows(Patient[] a) {
        if (model == null)
            return;
        model.setRowCount(0);
        for (Patient p : a)
            model.addRow(
                    new Object[] { p.id, p.name, p.age, p.gender, p.phone, p.severity, p.status, p.doctor, p.bed });
    }

    void refresh() {
        if (model != null)
            showRows(patients.array());
        if (total != null) {
            int w = 0, c = 0, free = 0;
            for (Patient p : patients.array()) {
                if (p.status.equals("WAITING"))
                    w++;
                if (p.severity.equals("CRITICAL"))
                    c++;
            }
            for (boolean b : bedBusy)
                if (!b)
                    free++;
            total.setText("" + patients.size);
            waiting.setText("" + w);
            critical.setText("" + c);
            availableBeds.setText("" + free);
        }
    }

    void index() {
        idIndex.clear();
        nameIndex.root = null;
        for (Patient p : patients.array()) {
            idIndex.put(p);
            nameIndex.add(p);
        }
    }

    void load() {
        try {
            Files.createDirectories(Paths.get("data"));
            Path f = Paths.get(FILE);
            if (!Files.exists(f) || Files.size(f) == 0) {
                seed();
                save();
            } else {
                java.util.List<String> lines = Files.readAllLines(f);
                for (int i = 1; i < lines.size(); i++) {
                    String[] v = csv(lines.get(i));
                    if (v.length < 11)
                        continue;
                    try {
                        Patient p = new Patient(v[0], v[1], Integer.parseInt(v[2]), v[3], v[4], v[5], v[6], v[7], v[8],
                                v[9], Long.parseLong(v[10]));
                        patients.add(p);
                        nextArrival = Math.max(nextArrival, p.arrival + 1);
                        if (!p.doctor.isEmpty())
                            for (int j = 0; j < doctors.length; j++)
                                if (doctors[j].equals(p.doctor))
                                    doctorBusy[j] = true;
                        if (!p.bed.isEmpty()) {
                            int b = Integer.parseInt(p.bed.substring(1)) - 1;
                            if (b >= 0 && b < bedBusy.length)
                                bedBusy[b] = true;
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
            index();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Data load issue: " + e.getMessage());
        }
    }

    void seed() {
        String[][] d = {
                { "P1001", "Areeba Ahmed", "21", "Female", "03001234567", "Road accident - demo case", "CRITICAL" },
                { "P1002", "Hamza Ali", "34", "Male", "03011234567", "Chest discomfort - demo case", "HIGH" },
                { "P1003", "Sana Khan", "27", "Female", "03021234567", "High fever - demo case", "MEDIUM" },
                { "P1004", "Bilal Hussain", "42", "Male", "03031234567", "Minor injury - demo case", "LOW" },
                { "P1005", "Maham Raza", "19", "Female", "03041234567", "Breathing difficulty - demo case", "HIGH" } };
        for (String[] x : d)
            patients.add(new Patient(x[0], x[1], Integer.parseInt(x[2]), x[3], x[4], x[5], x[6], "WAITING", "", "",
                    nextArrival++));
        index();
    }

    void save() {
        try {
            Files.createDirectories(Paths.get("data"));
            Path tmp = Paths.get("data/patients.tmp");
            try (BufferedWriter w = Files.newBufferedWriter(tmp)) {
                w.write("id,name,age,gender,phone,symptoms,severity,status,doctor,bed,arrival\n");
                for (Patient p : patients.array()) {
                    String[] a = { p.id, p.name, "" + p.age, p.gender, p.phone, p.symptoms, p.severity, p.status,
                            p.doctor, p.bed, "" + p.arrival };
                    for (int i = 0; i < a.length; i++) {
                        if (i > 0)
                            w.write(",");
                        w.write("\"" + a[i].replace("\"", "\"\"") + "\"");
                    }
                    w.newLine();
                }
            }
            try {
                Files.move(tmp, Paths.get(FILE), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (Exception ex) {
                Files.move(tmp, Paths.get(FILE), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Save failed: " + e.getMessage());
        }
    }

    String[] csv(String line) {
        java.util.List<String> out = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        boolean q = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (q && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    b.append('"');
                    i++;
                } else
                    q = !q;
            } else if (c == ',' && !q) {
                out.add(b.toString());
                b.setLength(0);
            } else
                b.append(c);
        }
        out.add(b.toString());
        return out.toArray(new String[0]);
    }

    static Patient[] mergeSort(Patient[] a) {
        if (a.length < 2)
            return a;
        int m = a.length / 2;
        Patient[] l = mergeSort(Arrays.copyOfRange(a, 0, m)), r = mergeSort(Arrays.copyOfRange(a, m, a.length)),
                o = new Patient[a.length];
        int i = 0, j = 0, k = 0;
        while (i < l.length && j < r.length)
            o[k++] = l[i].name.compareToIgnoreCase(r[j].name) <= 0 ? l[i++] : r[j++];
        while (i < l.length)
            o[k++] = l[i++];
        while (j < r.length)
            o[k++] = r[j++];
        return o;
    }

    static Patient linear(Patient[] a, String id) {
        for (Patient p : a)
            if (p.id.equalsIgnoreCase(id))
                return p;
        return null;
    }

    static void insertionSortById(Patient[] a) {
        for (int i = 1; i < a.length; i++) {
            Patient key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].id.compareToIgnoreCase(key.id) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    static Patient binarySearch(Patient[] sorted, String id) {
        int lo = 0, hi = sorted.length - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int c = sorted[mid].id.compareToIgnoreCase(id);
            if (c == 0)
                return sorted[mid];
            if (c < 0)
                lo = mid + 1;
            else
                hi = mid - 1;
        }
        return null;
    }

    public static void main(String[] args) {
        showLogin();
    }
}
