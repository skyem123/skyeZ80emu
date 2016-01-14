package uk.co.skyem.projects.emuZ80.cpu.instructionGroups.unprefixed;

import uk.co.skyem.projects.emuZ80.cpu.InstructionDecoder;
import uk.co.skyem.projects.emuZ80.cpu.Register;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.BitInstruction;
import uk.co.skyem.projects.emuZ80.cpu.instructionGroups.Instruction;

public class UnprefixedInstruction extends Instruction {

	public UnprefixedInstruction(InstructionDecoder instructionDecoder) {
		super(instructionDecoder);
	}

	// x == 0
	MiscInstruction miscInstruction = new MiscInstruction(instructionDecoder);
	LoadAdd16 loadAdd16 = new LoadAdd16(instructionDecoder);
	IndirectLoad indirectLoad = new IndirectLoad(instructionDecoder);
	IncrementDecrement8LDI incrementDecrement = new IncrementDecrement8LDI(instructionDecoder);
	MiscOP miscOP = new MiscOP(instructionDecoder);

	// x == 1
	Load8Halt load8Halt = new Load8Halt(instructionDecoder);
	// x == 2
	ALURegister aluRegister = new ALURegister(instructionDecoder);
	// x == 3
	ALUImmediate aluImmediate = new ALUImmediate(instructionDecoder);
	BitInstruction bitInstruction = new BitInstruction(instructionDecoder);

	@Override
	public short runOpcode(InstructionDecoder.SplitInstruction splitInstruction) {
		switch (splitInstruction.x) {
			case 0:
				switch (splitInstruction.z) {
					case 0:
						return miscInstruction.runOpcode(splitInstruction);
					case 1:
						return loadAdd16.runOpcode(splitInstruction);
					case 2:
						return indirectLoad.runOpcode(splitInstruction);
					case 3:
					case 4:
					case 5:
					case 6:
						return incrementDecrement.runOpcode(splitInstruction);
					case 7:
						return miscOP.runOpcode(splitInstruction);
					default:
						throw new UnsupportedOperationException("We should never be here.");
				}
			case 1:
				return load8Halt.runOpcode(splitInstruction);
			case 2:
				return aluRegister.runOpcode(splitInstruction);
			case 3:
				switch (splitInstruction.z) {
					case 0:
						// RET (condition).
						InstructionDecoder.Condition condition = instructionDecoder.conditionTable[splitInstruction.y];
						if (instructionDecoder.alu.flags.getFlag(condition.flagVal) == condition.expectedResult)
							return instructionDecoder.popWord();
						break;
					case 1:
						if (!splitInstruction.q) {
							// POP rp2[p]
							instructionDecoder.getRegisterPair(InstructionDecoder.registerPairTable2[splitInstruction.p], splitInstruction).setData(instructionDecoder.popWord());
						} else {
							switch (splitInstruction.p) {
								case 0:
									return instructionDecoder.popWord();
								case 1:
									instructionDecoder.specialExceptionEXX();
									break;
								case 2:
									return instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction).getData();
								case 3:
									Register.Register16 hl = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction);
									instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.SP, splitInstruction).setData(hl);
									break;
								default:
									throw new UnsupportedOperationException("Unprefixed / x=3, z=1, p=" + splitInstruction.p + " NYI");
							}
						}
						break;
					case 2:
						// JP (condition),nn
						condition = instructionDecoder.conditionTable[splitInstruction.y];
						short target = splitInstruction.getShortInc();
						if (instructionDecoder.alu.flags.getFlag(condition.flagVal) == condition.expectedResult)
							return target;
						break;
					case 3:
						switch (splitInstruction.y) {
							case 0:
								// JP nn
								return splitInstruction.getShortInc();
							case 1:
								return bitInstruction.runOpcode(splitInstruction);
							case 2:
								// OUT A, (n)
								// the non-extended instructions don't alter flags
								Register.Register8 reg = instructionDecoder.getRegister(InstructionDecoder.Register.A, splitInstruction);
								instructionDecoder.alu.ioRouter.putByte(instructionDecoder.getIOAddress_A(splitInstruction.getByteInc()), reg.getData());
								break;
							case 3:
								// IN A, (n)
								// the non-extended instructions don't alter flags
								reg = instructionDecoder.getRegister(InstructionDecoder.Register.A, splitInstruction);
								reg.setData(instructionDecoder.alu.ioRouter.getByte(instructionDecoder.getIOAddress_A(splitInstruction.getByteInc())));
								break;
							case 4:
								// EX (SP), HL
								Register.Register16 mainPair = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction);
								short stackPointer = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.SP, splitInstruction).getData();
								short mainValue = mainPair.getData();
								mainPair.setData(instructionDecoder.alu.memRouter.getWord(stackPointer));
								instructionDecoder.alu.memRouter.putWord(stackPointer, mainValue);
								break;
							case 5:
								// EX DE, HL
								mainPair = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.HL, splitInstruction);
								Register.Register16 exPair = instructionDecoder.getRegisterPair(InstructionDecoder.RegisterPair.DE, splitInstruction);
								mainValue = mainPair.getData();
								mainPair.setData(exPair);
								exPair.setData(mainValue);
								break;
							case 6:
								// DI
								instructionDecoder.specialExceptionDEI(false);
								break;
							case 7:
								// EI
								instructionDecoder.specialExceptionDEI(true);
								break;
							default:
								throw new UnsupportedOperationException("Unprefixed / x=3, z=3, y=" + splitInstruction.y + " NYI");
						}
						break;
					case 4:
						short targ = splitInstruction.getShortInc();
						instructionDecoder.pushWord(splitInstruction.position);
						return targ;
					case 5:
						if (!splitInstruction.q) {
							// PUSH rp2[p]
							instructionDecoder.pushWord(instructionDecoder.getRegisterPair(InstructionDecoder.registerPairTable2[splitInstruction.p], splitInstruction).getData());
						} else {
							switch (splitInstruction.p) {
								case 0:
									// CALL nn
									targ = splitInstruction.getShortInc();
									instructionDecoder.pushWord(splitInstruction.position);
									return targ;
								default:
									throw new UnsupportedOperationException("Unprefixed / x=3, z=5, p=" + splitInstruction.p + " NYI");
							}
						}
						break; // NOTE: Remove comment once there's an instruction that doesn't return or throw
					case 6:
						// ALU Immediate
						return aluImmediate.runOpcode(splitInstruction);
					case 7:
						// RST (some number)
						instructionDecoder.pushWord(splitInstruction.position);
						return (short) (splitInstruction.y << 3);
					default:
						throw new UnsupportedOperationException("Unprefixed / x=3, z=" + splitInstruction.z + " NYI");
				}
				break;
			default:
				throw new UnsupportedOperationException("We should never be here.");
		}
		return splitInstruction.position;
	}
}
