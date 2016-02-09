package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.extended;

import uk.co.skyem.projects.emuZ80.cpu.Flags;
import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.Register;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

/**
 * Created on 15/01/16.
 */
public class IndirectIO extends Instruction {
	public IndirectIO(InstructionDecoder instructionDecoder) {
		super(instructionDecoder);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		boolean out = splitInstruction.z == 1;
		if (!out)
			if (splitInstruction.z != 0)
				throw new UnsupportedOperationException("Indirect IO should not be handling any other cases than ED/X=1/Z=0-1");
		// There are undocumented instructions that don't write or read from a data register.
		Register.Register8 target = null;
		if (splitInstruction.y != 6)
			target = instructionDecoder.getRegister(InstructionDecoder.registerTable[splitInstruction.y], splitInstruction);
		if (out) {
			// OUT (C)
			byte data = 0; // 0 because, well, see "out (c), 0"
			if (target != null)
				data = target.getData();
			instructionDecoder.alu.ioRouter.putByte(instructionDecoder.getIOAddress_EXT(), data);
		} else {
			// IN (C)
			byte data = instructionDecoder.alu.ioRouter.getByte(instructionDecoder.getIOAddress_EXT());

			if (target != null)
				target.setData(data);

			instructionDecoder.alu.flags.setFlag(Flags.ADD_SUB, false);
			instructionDecoder.alu.flags.setFlag(Flags.PARITY_OVERFLOW, instructionDecoder.alu.getParity(data));
			instructionDecoder.alu.flags.setFlag(Flags.HALF_CARRY, false);
			instructionDecoder.alu.flags.setFlag(Flags.ZERO, data == 0);
			instructionDecoder.alu.flags.setFlag(Flags.SIGN, data < 0);
		}
		return splitInstruction.position;
	}
}
