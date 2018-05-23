package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.extended;

import uk.co.skyem.projects.emuZ80.cpu.Flags;
import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.Register;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

/**
 * Sometimes you
 * Just need to
 * Level everything with the ground to
 * Make room for all the things you wanted somehow
 * Created by gamemanj on 08/01/16.
 */
public class ExtendedInstruction extends Instruction {
	public final Instruction unprefixed;
	public final Instruction specialLoads;
	public final Instruction blockIO;
	public final Instruction indirectIO;

	public ExtendedInstruction(InstructionDecoder instructionDecoder, Instruction unprefixedInstruction) {
		super(instructionDecoder);
		unprefixed = unprefixedInstruction;
		specialLoads = new SpecialLoad(instructionDecoder);
		blockIO = new BlockIO(instructionDecoder);
		indirectIO = new IndirectIO(instructionDecoder);
	}

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		switch (splitInstruction.x) {
			// actual instructions
			case 1:
				switch (splitInstruction.z) {
					case 0:
					case 1:
						return indirectIO.runOpcode(splitInstruction);
					case 2:
						Register.Register16 regp1 = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction);
						if (splitInstruction.q) {
							// ADC HL, rp[p]
							instructionDecoder.alu.add16Register(regp1, instructionDecoder.getRegisterPair(InstructionDecoder.registerPairTable1[splitInstruction.p], splitInstruction), instructionDecoder.alu.flags.getFlag(Flags.CARRY), 0xFF);
						} else {
							// SBC HL, rp[p]
							instructionDecoder.alu.sub16Register(regp1, instructionDecoder.getRegisterPair(InstructionDecoder.registerPairTable1[splitInstruction.p], splitInstruction), instructionDecoder.alu.flags.getFlag(Flags.CARRY), 0xFF);
						}
						break;
					case 3:
						regp1 = instructionDecoder.getRegisterPair(InstructionDecoder.registerPairTable1[splitInstruction.p], splitInstruction);
						short addr = splitInstruction.getShortInc();
						if (!splitInstruction.q) {
							// LD (nn), rp[p]
							instructionDecoder.alu.memRouter.putWord(addr, regp1.getData());
						} else {
							// LD rp[p], (nn)
							regp1.setData(instructionDecoder.alu.memRouter.getWord(addr));
						}
						break;
					case 6:
						// IM [y]
						byte[] actualModes = {
								// 0/1 == 3
								0, 3, 1, 2, 0, 3, 1, 2
						};
						instructionDecoder.setInterruptMode(actualModes[splitInstruction.y]);
						break;
					case 7:
						// special loads!
						return specialLoads.runOpcode(splitInstruction);
					default:
						throw new UnsupportedOperationException("Extended Instruction X 1 Z " + splitInstruction.z + " NYI");
				}
				break;
			case 2:
				if (splitInstruction.z <= 3)
					if (splitInstruction.y >= 4)
						// all the block IO instructions that are really really complicated go here
						return blockIO.runOpcode(splitInstruction);
				// If X == 2, then it's either a block IO instruction (see above) or a NONI.

				// NONI followed by NOP - only matters if you're using T-State level emulation.
				// I'll settle for something that runs the output of SDCC :)
			case 0:
			case 3:
				break;
			default:
				throw new UnsupportedOperationException("Extended Instruction X = " + splitInstruction.x + " NYI");
		}
		return splitInstruction.position;
	}
}
