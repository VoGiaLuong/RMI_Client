import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ClientCallback extends Remote {
    // Server gửi thông báo về client khi có chuyển khoản
    void onNotification(String message) throws RemoteException;
}