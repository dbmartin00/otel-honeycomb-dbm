package io.split.dbm.honeycomb;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Map;
import java.util.TreeMap;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.api.trace.Tracer;
import io.opentelemetry.context.Scope;

public class EchoThread extends Thread {
	Socket socket;
	Tracer tracer;
	SplitStub client;
	
	public EchoThread(Socket clientSocket) throws Exception {
		this.socket = clientSocket;
		this.tracer = GlobalOpenTelemetry.getTracer("split-honey");
		this.client = new SplitStub();
	}

	public void run() {
		System.out.println("open span");
		Span span = tracer.spanBuilder("echo").startSpan();
		String USER_ID = "dmartin-opentel";		
		span.setAttribute("userid", USER_ID);
		
		String[] featureFlags = {"next_step", "multivariant_demo", "new_onboarding"};
		Map<String, String> flag2treatments = new TreeMap<String, String>();
		for(String flag : featureFlags) {
			String t = client.getTreatment("userid", flag);
			span.setAttribute("split." + flag, t);
			System.out.println("set span attribute: " + "split." + flag + "," + t);
			flag2treatments.put(flag, t);
		}
		
		try (Scope scope = span.makeCurrent()) {
			InputStream inp = null;
			BufferedReader brinp = null;
			DataOutputStream out = null;
			try {
				inp = socket.getInputStream();
				brinp = new BufferedReader(new InputStreamReader(inp));
				out = new DataOutputStream(socket.getOutputStream());
			} catch (IOException e) {
				return;
			}
			String line;
			while (true) {
				try {
					line = brinp.readLine();
					if ((line == null) || line.equalsIgnoreCase("QUIT")) {
						socket.close();
						return;
					} else {
						out.writeBytes(line + "\n\r");
						out.flush();
					}
					if(flag2treatments.get("next_step").equals("on")) {
						doSomeWork();
						Span span2 = tracer.spanBuilder("next_step").startSpan();
						Thread.sleep(2000);
						span2.end();
					} else if (flag2treatments.get("next_step").equals("off")) {
						doSomeWork();
					} else {
						throw new Exception("unexpected Split treatment: " + flag2treatments.get("next_step"));
					}
				} catch (Exception e) {
					e.printStackTrace();
					return;
				}
			}
		} catch (Throwable t) {
			span.setStatus(StatusCode.ERROR, t.getMessage());
		} finally {
			System.out.println("closing span");
			span.end();
		}

	}

	public void doSomeWork() throws Exception {
		Thread.sleep(1000);
	}
}
