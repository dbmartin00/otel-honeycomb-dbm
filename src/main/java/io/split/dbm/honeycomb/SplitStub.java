package io.split.dbm.honeycomb;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Stand-in for the Split SDK client, which this demo no longer has access to.
 *
 * Every flag is "on" unless flags.properties (in the directory the server is
 * launched from) says otherwise. The file is re-read on every call, so editing
 * it flips a flag for the next connection without restarting the server.
 */
public class SplitStub {
	static final String FLAGS_FILE = "flags.properties";
	static final String DEFAULT_TREATMENT = "on";

	public String getTreatment(String key, String flag) {
		Properties flags = new Properties();
		File file = new File(FLAGS_FILE);
		if (file.isFile()) {
			try (InputStream in = new FileInputStream(file)) {
				flags.load(in);
			} catch (IOException e) {
				System.out.println("could not read " + FLAGS_FILE + ", using defaults: " + e);
			}
		}
		return flags.getProperty(flag, DEFAULT_TREATMENT).trim();
	}
}
