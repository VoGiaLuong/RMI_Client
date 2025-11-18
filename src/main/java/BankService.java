import java.rmi.Remote;
import java.rmi.RemoteException;

public interface BankService extends Remote {

    boolean login(String accountNo, String pin) throws RemoteException;

    double getBalance(String accountNo) throws RemoteException;

    String deposit(String accountNo, double amount) throws RemoteException;

    String withdraw(String accountNo, double amount) throws RemoteException;

    String transfer(String fromAcc, String toAcc, double amount) throws RemoteException;

    // đăng ký / huỷ callback cho 1 tài khoản
    void registerCallback(String accountNo, ClientCallback callback) throws RemoteException;

    void unregisterCallback(String accountNo) throws RemoteException;
}
