package uk.co.skyem.projects.z80emu.instructionGroups;

import uk.co.skyem.projects.z80emu.InstructionDecoder;

public interface IOpcodeHandler {
	// abstract static is not allowed...
	static void runOpcode(InstructionDecoder.DecodedInstruction decodedInstruction) {}
}
