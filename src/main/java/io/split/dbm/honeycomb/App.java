package io.split.dbm.honeycomb;

/**
 * Hello world!
 *
 */
public class App 
{
	public static void main( String[] args ) throws Exception
	{
		int port = 5009;
		System.out.println("Launching Threaded Echo Server on port " + port + "...");
		ThreadedEchoServer server=new ThreadedEchoServer();
		server.start(port);
	}
}