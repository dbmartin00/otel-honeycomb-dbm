package io.split.dbm.honeycomb;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ThreadedEchoServer {

    ServerSocket serverSocket = null;

	public void
	start(int port) {
        Socket socket = null;

        try {
            serverSocket = new ServerSocket(port);
        } catch (IOException e) {
            e.printStackTrace();

        }
        while (true) {
            try {
                socket = serverSocket.accept();
            } catch (IOException e) {
                System.out.println("I/O error: " + e);
            }
            try {
				new EchoThread(socket).start();
			} catch (Exception e) {
				e.printStackTrace();
			}
        }
    }
}

