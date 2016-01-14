package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.extended;

import uk.co.skyem.projects.emuZ80.cpu.Flags;
import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.Register;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

/**
 * Created on 08/01/16.
 */
public class BlockIO extends Instruction {
	public BlockIO(InstructionDecoder instructionDecoder) {
		super(instructionDecoder);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		// the block instructions have repeat and decrement flags
		boolean repeat = (splitInstruction.p & 1) != 0;
		boolean decrement = splitInstruction.q;
		if ((splitInstruction.p & 2) == 0)
			throw new UnsupportedOperationException("What happened here, then?");
		Register.Register16 hlp = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction);
		Register.Register16 bcp = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.BC, splitInstruction);
		Register.Register16 dep = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.DE, splitInstruction);
		instructionDecoder.alu.flags.setFlag(Flags.SIGN, splitInstruction.z == 0);
		switch (splitInstruction.z) {
			case 0:
				// LDI/LDIR/LDD/LDDR
				System.out.println(dep.getData() + ":" + hlp.getData());
				instructionDecoder.alu.memRouter.putByte(dep.getData(), instructionDecoder.alu.memRouter.getByte(hlp.getData()));
				if (decrement) {
					hlp.decrement();
					dep.decrement();
				} else {
					hlp.increment();
					dep.increment();
				}
				bcp.decrement();
				if (bcp.getData() == 0)
					instructionDecoder.alu.flags.setFlag(Flags.PARITY_OVERFLOW, false);
				instructionDecoder.alu.flags.setFlag(Flags.HALF_CARRY, false);
				repeat &= bcp.getData() != 0;
				break;
			default:
				throw new UnsupportedOperationException("Block Operation " + splitInstruction.z + " is unsupported");
		}
		if (repeat)
			return instructionDecoder.getProgramCounter();
		return splitInstruction.position;
	}
}
