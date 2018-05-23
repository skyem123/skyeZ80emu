package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.extended;

import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

/**
 * Created by gamemanj on 08/01/16.
 */
public class SpecialLoad extends Instruction {
	public SpecialLoad(InstructionDecoder id) {
		super(id);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		switch (splitInstruction.y) {
			case 0:
				// LD I, A
				instructionDecoder.getRegister(InstructionDecoder.Register.I, splitInstruction).setData(instructionDecoder.getRegister(InstructionDecoder.Register.A, splitInstruction));
				break;
			default:
				throw new UnsupportedOperationException("Special Load (ED/X=1,Z=7,Y=" + splitInstruction.y + ") not supported");
		}
		return splitInstruction.position;
	}
}
