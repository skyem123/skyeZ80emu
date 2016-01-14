package uk.co.skyem.projects.emuZ80.cpu.instructionGroups;

import uk.co.skyem.projects.emuZ80.cpu.Flags;
import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.Register;

/**
 * Created on 14/01/16.
 */
public class BitInstruction extends Instruction {
	public BitInstruction(InstructionDecoder instructionDecoder) {
		super(instructionDecoder);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		// target: From - target2: To
		Register.Register8 target = null, target2 = null;
		// Always read from HL. Why? Because otherwise the automatic screwup detector gets a little trigger-happy.
		Register.Register8 hl = instructionDecoder.getRegister(InstructionDecoder.Register.HL, splitInstruction);

		byte subOp = splitInstruction.getByteInc();

		int regMode = subOp & 0x07;
		boolean extraFlag = (subOp & 0x08) != 0;

		// now subOp can be set to the actual subOp
		subOp = (byte) ((subOp & 0xF0) >> 4);

		InstructionDecoder.Register targ = InstructionDecoder.registerTable[regMode];

		boolean useTarget2 = false;
		if (splitInstruction.index == IndexPrefix.None) {
			if (targ == InstructionDecoder.Register.HL) {
				target = hl;
			} else {
				target = instructionDecoder.getRegister(targ, splitInstruction);
			}
		} else {
			// Target is always HL, but...
			target = hl;
			if (targ != InstructionDecoder.Register.HL) {
				// There are two targets.
				target2 = instructionDecoder.getRegister(targ, splitInstruction);
				useTarget2 = true;
			}
		}

		boolean opsThatCauseWrites[] = {
				true, true,//0
				true, true,//1
				true, true,//2
				true, true,//3
				false, false,//4
				false, false,//5
				false, false,//6
				false, false,//7
				true, true,//8
				true, true,//9
				true, true,//A
				true, true,//B
				true, true,//C
				true, true,//D
				true, true,//E
				true, true,//F
		};
		byte result = executeBitOp(subOp, extraFlag, target.getData());
		if (opsThatCauseWrites[(subOp << 1) + (extraFlag ? 1 : 0)]) {
			// NOTE: Is copy-to-both the correct behavior?
			target.setData(result);
			if (useTarget2)
				target2.setData(result);
		} else {
			if (target.getData() != result)
				throw new RuntimeException("Someone screwed up, op is making modifications to data when it doesn't write");
		}

		return splitInstruction.position;
	}

	private byte executeBitOp(byte subOp, boolean extraFlag, byte data) {
		int affectedBit = ((subOp & 3) << 1) | (extraFlag ? 1 : 0);
		switch (subOp) {
			// BIT (TODO: value of P/V)
			case 0x04:
			case 0x05:
			case 0x06:
			case 0x07:
				instructionDecoder.alu.flags.setFlag(Flags.SIGN, false);
				instructionDecoder.alu.flags.setFlag(Flags.HALF_CARRY, true);
				instructionDecoder.alu.flags.setFlag(Flags.ZERO, (data & (1 << affectedBit)) == 0);
				return data;
			// RES
			case 0x08:
			case 0x09:
			case 0x0A:
			case 0x0B:
				return (byte) (data & (~(1 << affectedBit)));
			// SET
			case 0x0C:
			case 0x0D:
			case 0x0E:
			case 0x0F:
				return (byte) (data | (1 << affectedBit));
			default:
				throw new UnsupportedOperationException("Unknown bitOp " + subOp);
		}
	}
}
