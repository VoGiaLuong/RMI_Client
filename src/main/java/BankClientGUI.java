import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class BankClientGUI extends JFrame {

    // đổi IP này thành IP của máy server trong LAN
    private static final String SERVER_HOST = "10.50.137.178"; // TODO: sửa lại
    private static final int SERVER_PORT = 1099;
    private static final String SERVICE_NAME = "BankService";

    private BankService bankService;
    private String currentAccount;

    private JTextField txtAccount;
    private JPasswordField txtPin;
    private JLabel lblStatus;
    private JLabel lblBalance;
    private JTextField txtAmount;
    private JTextField txtTargetAcc;
    private JTextArea txtNotifications;

    private ClientCallback callback;

    public BankClientGUI() {
        super("RMI eBanking - VKU");

        initComponents();
        connectToServer();
    }

    private void connectToServer() {
        try {
            Registry registry = LocateRegistry.getRegistry(SERVER_HOST, SERVER_PORT);
            bankService = (BankService) registry.lookup(SERVICE_NAME);
            lblStatus.setText("Đã kết nối server " + SERVER_HOST + ":" + SERVER_PORT);
        } catch (Exception e) {
            lblStatus.setText("Không kết nối được server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        // layout chính
        setLayout(new BorderLayout(10, 10));

        // ==== Panel Login ====
        JPanel pnlLogin = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtAccount = new JTextField(10);
        txtPin = new JPasswordField(10);
        JButton btnLogin = new JButton("Đăng nhập");

        gbc.gridx = 0; gbc.gridy = 0;
        pnlLogin.add(new JLabel("Số tài khoản:"), gbc);
        gbc.gridx = 1;
        pnlLogin.add(txtAccount, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pnlLogin.add(new JLabel("PIN:"), gbc);
        gbc.gridx = 1;
        pnlLogin.add(txtPin, gbc);

        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 2;
        pnlLogin.add(btnLogin, gbc);

        lblStatus = new JLabel("Chưa kết nối server");
        lblStatus.setForeground(Color.BLUE);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        pnlLogin.add(lblStatus, gbc);

        add(pnlLogin, BorderLayout.NORTH);

        // ==== Panel center: Thông tin tài khoản & thao tác ====
        JPanel pnlCenter = new JPanel(new BorderLayout(5,5));

        JPanel pnlInfo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlInfo.add(new JLabel("Số dư:"));
        lblBalance = new JLabel("0");
        lblBalance.setFont(lblBalance.getFont().deriveFont(Font.BOLD));
        pnlInfo.add(lblBalance);
        pnlCenter.add(pnlInfo, BorderLayout.NORTH);

        JPanel pnlActions = new JPanel(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(3,3,3,3);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        txtAmount = new JTextField(10);
        txtTargetAcc = new JTextField(10);

        JButton btnQuery = new JButton("Vấn tin");
        JButton btnDeposit = new JButton("Nạp tiền");
        JButton btnWithdraw = new JButton("Rút tiền");
        JButton btnTransfer = new JButton("Chuyển khoản");

        int row = 0;
        gbc2.gridx = 0; gbc2.gridy = row;
        pnlActions.add(new JLabel("Số tiền:"), gbc2);
        gbc2.gridx = 1;
        pnlActions.add(txtAmount, gbc2);

        row++;
        gbc2.gridx = 0; gbc2.gridy = row;
        pnlActions.add(new JLabel("TK nhận:"), gbc2);
        gbc2.gridx = 1;
        pnlActions.add(txtTargetAcc, gbc2);

        row++;
        gbc2.gridx = 0; gbc2.gridy = row;
        pnlActions.add(btnQuery, gbc2);
        gbc2.gridx = 1;
        pnlActions.add(btnDeposit, gbc2);
        gbc2.gridx = 2;
        pnlActions.add(btnWithdraw, gbc2);
        gbc2.gridx = 3;
        pnlActions.add(btnTransfer, gbc2);

        pnlCenter.add(pnlActions, BorderLayout.CENTER);

        add(pnlCenter, BorderLayout.CENTER);

        // ==== Panel Notifications ====
        txtNotifications = new JTextArea();
        txtNotifications.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtNotifications);
        scroll.setBorder(BorderFactory.createTitledBorder("Thông báo / Lịch sử"));

        add(scroll, BorderLayout.SOUTH);

        // ==== Sự kiện nút ====
        btnLogin.addActionListener(e -> onLogin());
        btnQuery.addActionListener(e -> onQueryBalance());
        btnDeposit.addActionListener(e -> onDeposit());
        btnWithdraw.addActionListener(e -> onWithdraw());
        btnTransfer.addActionListener(e -> onTransfer());
    }

    private void onLogin() {
        if (bankService == null) {
            JOptionPane.showMessageDialog(this, "Chưa kết nối được server");
            return;
        }
        String acc = txtAccount.getText().trim();
        String pin = new String(txtPin.getPassword()).trim();
        if (acc.isEmpty() || pin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập số tài khoản và PIN");
            return;
        }
        try {
            boolean ok = bankService.login(acc, pin);
            if (ok) {
                currentAccount = acc;
                lblStatus.setText("Đăng nhập thành công: " + acc);

                // đăng ký callback
                if (callback == null) {
                    callback = new ClientCallbackImpl();
                }
                bankService.registerCallback(currentAccount, callback);

                appendMessage("Đã đăng nhập tài khoản " + acc);
                onQueryBalance(); // load số dư
            } else {
                JOptionPane.showMessageDialog(this, "Sai tài khoản hoặc PIN");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi login: " + ex.getMessage());
        }
    }

    private void onQueryBalance() {
        if (!ensureLoggedIn()) return;
        try {
            double bal = bankService.getBalance(currentAccount);
            lblBalance.setText(String.valueOf(bal));
            appendMessage("Số dư hiện tại: " + bal);
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi vấn tin: " + ex.getMessage());
        }
    }

    private void onDeposit() {
        if (!ensureLoggedIn()) return;
        double amt = parseAmount();
        if (amt <= 0) return;
        try {
            String result = bankService.deposit(currentAccount, amt);
            appendMessage(result);
            onQueryBalance();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi nạp tiền: " + ex.getMessage());
        }
    }

    private void onWithdraw() {
        if (!ensureLoggedIn()) return;
        double amt = parseAmount();
        if (amt <= 0) return;
        try {
            String result = bankService.withdraw(currentAccount, amt);
            appendMessage(result);
            onQueryBalance();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi rút tiền: " + ex.getMessage());
        }
    }

    private void onTransfer() {
        if (!ensureLoggedIn()) return;
        double amt = parseAmount();
        if (amt <= 0) return;
        String target = txtTargetAcc.getText().trim();
        if (target.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập tài khoản nhận");
            return;
        }
        try {
            String result = bankService.transfer(currentAccount, target, amt);
            appendMessage(result);
            onQueryBalance();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi chuyển khoản: " + ex.getMessage());
        }
    }

    private boolean ensureLoggedIn() {
        if (currentAccount == null) {
            JOptionPane.showMessageDialog(this, "Hãy đăng nhập trước");
            return false;
        }
        return true;
    }

    private double parseAmount() {
        try {
            return Double.parseDouble(txtAmount.getText().trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số tiền không hợp lệ");
            return -1;
        }
    }

    private void appendMessage(String msg) {
        txtNotifications.append(msg + "\n");
    }

    // Implementation callback
    private class ClientCallbackImpl extends java.rmi.server.UnicastRemoteObject implements ClientCallback {

        protected ClientCallbackImpl() throws RemoteException {
            super();
        }

        @Override
        public void onNotification(String message) throws RemoteException {
            // RMI callback chạy trên thread khác → cập nhật Swing bằng invokeLater
            SwingUtilities.invokeLater(() -> appendMessage("[SERVER] " + message));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BankClientGUI gui = new BankClientGUI();
            gui.setVisible(true);
        });
    }
}
