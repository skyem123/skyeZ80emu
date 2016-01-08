package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.extended;

import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

/**
 * Created by gamemanj on 08/01/16.
 */
public class BlockIO extends Instruction {
	public BlockIO(InstructionDecoder instructionDecoder) {
		super(instructionDecoder);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		throw new UnsupportedOperationException("Block Operations are unsupported");
	}
}
