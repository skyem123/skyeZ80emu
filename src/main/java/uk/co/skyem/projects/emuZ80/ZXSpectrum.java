package uk.co.skyem.projects.emuZ80;

import uk.co.skyem.projects.emuZ80.asm.Assembler;
import uk.co.skyem.projects.emuZ80.bus.Memory;
import uk.co.skyem.projects.emuZ80.bus.SimpleIO;
import uk.co.skyem.projects.emuZ80.cpu.Core;
import uk.co.skyem.projects.emuZ80.cpu.Flags;
import uk.co.skyem.projects.emuZ80.cpu.MemoryRouter;
import uk.co.skyem.projects.emuZ80.util.Console;
import uk.co.skyem.projects.emuZ80.util.buffer.AbstractByteBuffer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import java.io.FileInputStream;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ZXSpectrum {

	public static String toHexString(byte data) {
		return Integer.toHexString(Byte.toUnsignedInt(data));
	}

	public static String toHexString(short data) {
		return Integer.toHexString(Short.toUnsignedInt(data));
	}

	public static String toHexString(int data) {
		return Integer.toHexString(data);
	}

	public static void main(String[] args) throws Exception {
		Logger logger = Logger.getGlobal();
		// cool, but loading fonts takes time
		//Console.init("skyeZ80emu");

		int runningOpcodes = 0;
		System.out.println("Exception-throwing ops are:");
		for (int op = 0; op < 0x100; op++) {
			Memory memory = new Memory(1, 0);
			Core cpuCore = new Core(memory, new Memory(1, 0));
			memory.putByte(0, (byte) op);
			try {
				cpuCore.step();
				runningOpcodes++;
			} catch (Exception e) {
				// opcode is not running
				System.out.print(toHexString(op) + " ");
			}
		}
		int runningExtOpcodes = 0;
		System.out.println();
		System.out.println("Exception-throwing EXTops are:");
		for (int op = 0; op < 0x100; op++) {
			Memory memory = new Memory(2, 0);
			Core cpuCore = new Core(memory, new Memory(1, 0));
			memory.putByte(0, (byte) 0xED);
			memory.putByte(1, (byte) op);
			try {
				cpuCore.step();
				runningExtOpcodes++;
			} catch (Exception e) {
				// opcode is not running
				System.out.print("ED." + toHexString(op) + " ");
			}
		}

		System.out.println();
		System.out.println("Self-test complete, " + runningOpcodes + " of 256 opcodes that do not throw exceptions. (Including unimplemented prefixes) Please run tests for further detail.");
		System.out.println("Implemented EXTops: " + runningExtOpcodes + ". IX and IY prefixes have already been implemented, and BIT counts as an instruction");

		// The assembler doesn't work, so for now...
		FileInputStream fis = new FileInputStream("/usr/share/fuse/48.rom"); //"calculator.bin");
		Memory memory = new Memory(65536, 0);
		int len = fis.available();
		for (int i = 0; i < len; i++)
			memory.putByte(i, (byte) fis.read());
		fis.close();

		final Random r = new Random();
		final int[] allKeys = new int[8];
		for (int i = 0; i < 8; i++)
			allKeys[i] = 0x1f;

		Core cpuCore = new Core(new AbstractByteBuffer() {
			@Override
			public void putByte(int position, byte data) {
				if (position < 0x4000) {
					System.out.println("Attempted access to " + position + ".");
					//System.exit(0);
					return;
				}
				memory.putByte(position, data);
			}

			@Override
			public byte getByte(int position) {
				return memory.getByte(position);
			}
		}, new AbstractByteBuffer() {
			@Override
			public void putByte(int position, byte data) {
			}

			@Override
			public byte getByte(int position) {
				int data = 0xE0;
				data |= matrixLine(allKeys, (position & 0xFF00) >> 8);
				//System.out.println(data);
				return (byte) data;
			}
		});

		JFrame jf = new JFrame();
		jf.setSize(256, 256);
		jf.setVisible(true);
		jf.addKeyListener(new KeyListener() {
			@Override
			public void keyTyped(KeyEvent keyEvent) {
			}

			@Override
			public void keyPressed(KeyEvent keyEvent) {
				modKey(keyEvent, true);
			}

			@Override
			public void keyReleased(KeyEvent keyEvent) {
				modKey(keyEvent, false);
			}

			private void modKey(KeyEvent keyEvent, boolean b) {
				switch (keyEvent.getKeyCode()) {
					case KeyEvent.VK_SHIFT:
						modKey2(0, 0, b);
						break;
					case KeyEvent.VK_Z:
						modKey2(1, 0, b);
						break;
					case KeyEvent.VK_X:
						modKey2(2, 0, b);
						break;
					case KeyEvent.VK_C:
						modKey2(3, 0, b);
						break;
					case KeyEvent.VK_V:
						modKey2(4, 0, b);
						break;

					case KeyEvent.VK_A:
						modKey2(0, 1, b);
						break;
					case KeyEvent.VK_S:
						modKey2(1, 1, b);
						break;
					case KeyEvent.VK_D:
						modKey2(2, 1, b);
						break;
					case KeyEvent.VK_F:
						modKey2(3, 1, b);
						break;
					case KeyEvent.VK_G:
						modKey2(4, 1, b);
						break;

					case KeyEvent.VK_Q:
						modKey2(0, 2, b);
						break;
					case KeyEvent.VK_W:
						modKey2(1, 2, b);
						break;
					case KeyEvent.VK_E:
						modKey2(2, 2, b);
						break;
					case KeyEvent.VK_R:
						modKey2(3, 2, b);
						break;
					case KeyEvent.VK_T:
						modKey2(4, 2, b);
						break;

					case KeyEvent.VK_1:
						modKey2(0, 3, b);
						break;
					case KeyEvent.VK_2:
						modKey2(1, 3, b);
						break;
					case KeyEvent.VK_3:
						modKey2(2, 3, b);
						break;
					case KeyEvent.VK_4:
						modKey2(3, 3, b);
						break;
					case KeyEvent.VK_5:
						modKey2(4, 3, b);
						break;

					case KeyEvent.VK_0:
						modKey2(0, 4, b);
						break;
					case KeyEvent.VK_9:
						modKey2(1, 4, b);
						break;
					case KeyEvent.VK_8:
						modKey2(2, 4, b);
						break;
					case KeyEvent.VK_7:
						modKey2(3, 4, b);
						break;
					case KeyEvent.VK_6:
						modKey2(4, 4, b);
						break;

					case KeyEvent.VK_P:
						modKey2(0, 5, b);
						break;
					case KeyEvent.VK_O:
						modKey2(1, 5, b);
						break;
					case KeyEvent.VK_I:
						modKey2(2, 5, b);
						break;
					case KeyEvent.VK_U:
						modKey2(3, 5, b);
						break;
					case KeyEvent.VK_Y:
						modKey2(4, 5, b);
						break;

					case KeyEvent.VK_ENTER:
						modKey2(0, 6, b);
						break;
					case KeyEvent.VK_L:
						modKey2(1, 6, b);
						break;
					case KeyEvent.VK_K:
						modKey2(2, 6, b);
						break;
					case KeyEvent.VK_J:
						modKey2(3, 6, b);
						break;
					case KeyEvent.VK_H:
						modKey2(4, 6, b);
						break;

					case KeyEvent.VK_SPACE:
						modKey2(0, 7, b);
						break;
					case KeyEvent.VK_CONTROL:
						modKey2(1, 7, b);
						break;
					case KeyEvent.VK_M:
						modKey2(2, 7, b);
						break;
					case KeyEvent.VK_N:
						modKey2(3, 7, b);
						break;
					case KeyEvent.VK_B:
						modKey2(4, 7, b);
						break;

					// FAKE KEYS
					case KeyEvent.VK_BACK_SPACE:
						modKey2(0, 0, b); // SHIFT
						modKey2(0, 4, b); // 0
						break;
				}
			}

			private void modKey2(int i, int i1, boolean b) {
				int iFlag = 1 << i;
				if (!b) {
					allKeys[i1] |= iFlag;
				} else {
					allKeys[i1] &= ~iFlag;
				}
			}
		});
		Graphics g = jf.getGraphics();
		BufferedImage drawImage = new BufferedImage(256, 192, BufferedImage.TYPE_INT_ARGB);
		boolean trace = false;
		while (true) {
			for (int i = 0; i < 32768; i++) {
				try {
					if (trace) {
						System.out.println("Step @ x" + toHexString(cpuCore.registers.programCounter.getData()) + " : A = " + cpuCore.registers.REG_A.getData() + " : SP = " + cpuCore.registers.stackPointer.getData() + " (" + toHexString(memory.getWord(Short.toUnsignedInt(cpuCore.registers.stackPointer.getData()))) + ")");
						System.out.println("HL = " + cpuCore.registers.REG_HL.getData());
					}
					cpuCore.step();
				} catch (Exception e) {
					System.err.println("Step @ x" + toHexString(cpuCore.registers.programCounter.getData()) + " : A = " + cpuCore.registers.REG_A.getData() + " : SP = " + cpuCore.registers.stackPointer.getData());
					throw e;
				}
				if (cpuCore.halted()) {
					System.out.println("HALT @ x" + (cpuCore.registers.programCounter.getData() - 1) + " : A = " + cpuCore.registers.REG_A.getData());
					System.out.println("SP = " + cpuCore.registers.stackPointer.getData());
					MemoryRouter memRouter = new MemoryRouter(memory);
					System.out.println("(SP) = " + memRouter.getWord(cpuCore.registers.stackPointer.getData()));
					System.out.println("(SP)L = " + memRouter.getByte(cpuCore.registers.stackPointer.getData()));
					System.out.println("(SP)H = " + memRouter.getByte((short) (cpuCore.registers.stackPointer.getData() + 1)));
					listFlag(Flags.ADD_SUB, "ADD/SUB", cpuCore.registers.flags.getData());
					listFlag(Flags.CARRY, "CARRY", cpuCore.registers.flags.getData());
					listFlag(Flags.HALF_CARRY, "HALF_CARRY", cpuCore.registers.flags.getData());
					listFlag(Flags.PARITY_OVERFLOW, "PARITY_OVERFLOW", cpuCore.registers.flags.getData());
					listFlag(Flags.SIGN, "SIGN", cpuCore.registers.flags.getData());
					listFlag(Flags.X_3, "X_3", cpuCore.registers.flags.getData());
					listFlag(Flags.X_5, "X_5", cpuCore.registers.flags.getData());
					listFlag(Flags.ZERO, "ZERO", cpuCore.registers.flags.getData());
					System.in.read();
					cpuCore.unhalt();
				}
			}
			for (int y = 0; y < 192; y++) {
				int lineRoot = getLineRoot(y);
				for (int x = 0; x < 256; x++) {
					int bit = 128 >> (x & 7);
					int ch = memory.getByte(lineRoot + (x >> 3));
					drawImage.setRGB(x, y, ((ch & bit) != 0) ? 0xFFFFFFFF : 0xFF000000);
				}
			}
			cpuCore.interrupt((byte) 0xFF);
			if (cpuCore.registers.IFF1) {
				//trace = true;
				//System.out.println("INT(" + toHexString(cpuCore.registers.REG_I.getData()) + ") @ x" + toHexString(cpuCore.registers.programCounter.getData()) + " : A = " + cpuCore.registers.REG_A.getData() + " : SP = " + cpuCore.registers.stackPointer.getData() + " (" + toHexString(memory.getWord(Short.toUnsignedInt(cpuCore.registers.stackPointer.getData()))) + ")");
			}
			g.drawImage(drawImage, 8, 24, null);
			Thread.sleep(20);
		}
	}

	static int matrixLine(int[] allData, int upper) {
		int r = 0x1f;
		for (int i = 0; i < 8; i++)
			if ((upper & (1 << i)) == 0)
				r &= allData[i];
		return r;
	}


	private static int getLineRoot(int y) {
		// screen is divided into 3 64-line chunks
		int chunkor = y & 0xC0;
		int subline = y & 0x07;
		int majline = y & 0x38;
		int line = chunkor | (subline << 3) | (majline >> 3);
		return 0x4000 + (line * 32);
	}

	private static void listFlag(int flags, String name, byte data) {
		if ((data & flags) == flags) {
			name += " +";
		} else {
			name += " -";
		}
		System.out.println(name);
	}

}
