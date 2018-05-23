package uk.co.skyem.projects.emuZ80.cpu;

import org.junit.Test;
import uk.co.skyem.projects.emuZ80.util.buffer.AbstractByteBuffer;
import uk.co.skyem.projects.emuZ80.util.buffer.IByteHandler;

import java.io.FileInputStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * WARNING! This tests lots of the CPU by running a testing program.
 * It also requires certain files to be present, and correct!
 * Specifically, if you break calculator.zam, this will fail. Badly.
 * Created by gamemanj on 07/01/16.
 */
public class FullSystemTest {
	@Test
	public void rpnCalculatorTest() {
		String input = "";
		String output = "";
		input += "12?\n";
		output += "12.KS\n";
		input += "12 24+?\n";
		output += "K\n36.KS\n";
		input += "13 12?\n";
		output += "12.K\n";
		input += "?\n";
		output += "13.KS\n";
		input += "2\n";
		int v = 2;
		for (int i = 0; i < 16; i++) {
			for (int j = 0; j < 16; j++) {
				input += i + " " + j + "\n";
				v += i;
				v += j;
				v &= 0xFF;
			}
		}
		for (int i = 0; i < 16; i++)
			for (int j = 0; j < 16; j++) {
				input += "++\n";
				output += "K\nK\n";
			}
		input += "?\n";
		output += v + ".KS\n";
		final String finalInput = input;
		final String finalOutput = output;
		final byte[] rdata = new byte[65536];
		try {
			FileInputStream fis = new FileInputStream("calculator.bin");
			fis.read(rdata);
			fis.close();
		} catch (Exception e) {
			throw new RuntimeException(e); // missing file :(
		}
		Core core = new Core(new AbstractByteBuffer() {
			@Override
			public void putByte(int position, byte data) {
				rdata[position] = data;
			}

			@Override
			public byte getByte(int position) {
				return rdata[position];
			}
		}, new AbstractByteBuffer() {
			public int inputPosition = 0;
			public int outputPosition = 0;

			@Override
			public void putByte(int position, byte data) {
				int pos = outputPosition++;

				assertThat((char) data).describedAs("OutPos " + pos).isEqualTo(finalOutput.charAt(pos));
			}

			@Override
			public byte getByte(int position) {
				if (inputPosition == finalInput.length())
					return '#';
				return (byte) finalInput.charAt(inputPosition++);
			}
		});
		for (int i = 0; i < 65536; i++) {
			core.step();
			if (core.halted())
				return;
			assertThat(i).isLessThan(65535); // timeout!
		}
	}
}
