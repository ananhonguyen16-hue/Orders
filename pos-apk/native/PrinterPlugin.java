package vn.pos.app;

import android.util.Base64;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

@CapacitorPlugin(name = "Printer")
public class PrinterPlugin extends Plugin {
  @PluginMethod
  public void printTcp(final PluginCall call) {
    final String host = call.getString("host");
    final int port = call.getInt("port", 9100);
    final String b64 = call.getString("data");
    if (host == null || b64 == null) { call.reject("Thiếu địa chỉ IP hoặc dữ liệu"); return; }
    final byte[] data = Base64.decode(b64, Base64.DEFAULT);
    new Thread(() -> {
      try (Socket s = new Socket()) {
        s.connect(new InetSocketAddress(host, port), 5000);
        OutputStream o = s.getOutputStream();
        o.write(data);
        o.flush();
        Thread.sleep(400);
        call.resolve();
      } catch (Exception e) {
        call.reject("Không kết nối được máy in: " + e.getMessage());
      }
    }).start();
  }
}
