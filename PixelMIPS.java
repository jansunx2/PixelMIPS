package mars.mips.instructions.customlangs;

import mars.*;
import mars.mips.instructions.*;
import mars.mips.hardware.*;
import mars.simulator.*;
import mars.util.*;

/**
 * Small MARS-LE prototype: base MIPS plus a bitmap extension.
 *
 * The bitmap is intentionally kept inside the custom instruction so the
 * assembly program only needs to reason about coordinates and registers.
 * fbshow flushes the framebuffer into MARS's memory-backed Bitmap Display.
 * 
 * Intended to be built and used in MARS-LE (https://github.com/johnaedelman/MARS-LE)
 */
public class PixelMIPS extends CustomAssembly {
    private static final int DISPLAY_WIDTH = 512;
    private static final int DISPLAY_HEIGHT = 256;
    private static final int PIXEL_SCALE = 4;
    private static final int MAX_WIDTH = DISPLAY_WIDTH / PIXEL_SCALE;
    private static final int MAX_HEIGHT = DISPLAY_HEIGHT / PIXEL_SCALE;
    private static int width = MAX_WIDTH;
    private static int height = MAX_HEIGHT;
    private static int originX = width / 2;
    private static int originY = height / 2;
    // MARS Bitmap Display setting: 0x10010000 (static data).
    private static final int BITMAP_BASE_ADDRESS = 0x10010000;
    private static final int BLANK = -1;
    private static final int[][] bitmap = new int[MAX_HEIGHT][MAX_WIDTH];
    private static int currentColor = 0x00000000;
    private static int backgroundColor = 0x00000000;
    private static int currentPattern = 0; // 0 solid, 1 checkerboard, 2 vertical stripes
    private static int rectangleWidth = 16;
    private static int rectangleHeight = 16;

    @Override
    public String getName() {
        return "PixelMIPS";
    }

    @Override
    public String getDescription() {
        return "Base MIPS with a small coordinate-aware bitmap extension";
                }

    @Override
    protected void populate() {

        addCoreArithmeticInstructions();

        // fbinit $t0, $t1 -- create a bitmap using register dimensions.
        instructionList.add(
                new BasicInstruction("fbinit $t0,$t1",
                        "Create a logical bitmap: width in $t0, height in $t1 (maximum 128x64; each pixel renders 4x4)",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 110000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                width = clamp(RegisterFile.getValue(operands[0]), 1, MAX_WIDTH);
                                height = clamp(RegisterFile.getValue(operands[1]), 1, MAX_HEIGHT);
                                originX = width / 2;
                                originY = height / 2;
                                currentColor = 0x00000000;
                                backgroundColor = 0x00000000;
                                currentPattern = 0;
                                clearBitmap(BLANK);
                            }
                        }));

        // fborigin $t0, $t1 -- set the Cartesian (0,0) position.
        instructionList.add(
                new BasicInstruction("fborigin $t0,$t1",
                        "Set the Cartesian origin in bitmap coordinates",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 110001",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                originX = RegisterFile.getValue(operands[0]);
                                originY = RegisterFile.getValue(operands[1]);
                            }
                        }));

        // fbclear $t0 -- clear with a palette color. Zero means blank.
        instructionList.add(
                new BasicInstruction("fbclear $t0",
                        "Fill the bitmap with a palette color; zero makes pixels blank",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 fffff 00000 110010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int value = RegisterFile.getValue(operands[0]);
                                clearBitmap(value == 0 ? BLANK : colorFromValue(value));
                            }
                        }));

        // fbplot $t0, $t1, $t2 -- x, y, palette value. Coordinates are Cartesian.
        instructionList.add(
                new BasicInstruction("fbplot $t0,$t1,$t2",
                        "Plot one Cartesian pixel: x, y, palette value",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 110011",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int x = RegisterFile.getValue(operands[0]);
                                int y = RegisterFile.getValue(operands[1]);
                                int value = RegisterFile.getValue(operands[2]);
                                plotColor(x, y, colorForValue(value));
                            }
                        }));

        // fbcolor $t0 -- set the current palette drawing color.
        instructionList.add(
                new BasicInstruction("fbcolor $t0",
                        "Set drawing color using palette ID 0-14",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 fffff 00000 110101",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                currentColor = colorFromValue(RegisterFile.getValue(operands[0]));
                            }
                        }));

        // fbsize $t0,$t1 -- set the dimensions used by fbrect.
        instructionList.add(
                new BasicInstruction("fbsize $t0,$t1",
                        "Set rectangle width and height",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 110110",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                rectangleWidth = clamp(RegisterFile.getValue(operands[0]), 1, MAX_WIDTH);
                                rectangleHeight = clamp(RegisterFile.getValue(operands[1]), 1, MAX_HEIGHT);
                            }
                        }));

        // fbpattern $t0 -- choose the pattern used by filled rectangles.
        instructionList.add(
                new BasicInstruction("fbpattern $t0",
                        "Set rectangle pattern: 0 solid, 1 checkerboard, 2 vertical stripes",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 fffff 00000 111001",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                currentPattern = clamp(RegisterFile.getValue(operands[0]), 0, 2);
                            }
                        }));

        // fbrect $t0,$t1,$t2 -- draw at Cartesian x,y; mode 0 outline, 1 fill.
        instructionList.add(
                new BasicInstruction("fbrect $t0,$t1,$t2",
                        "Draw a rectangle using current color: x, y, mode (0 outline / 1 fill)",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 110111",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                drawRectangle(RegisterFile.getValue(operands[0]),
                                        RegisterFile.getValue(operands[1]),
                                        RegisterFile.getValue(operands[2]) != 0);
                            }
                        }));

        // fbpixel $t0,$t1 -- draw one pixel using current color.
        instructionList.add(
                new BasicInstruction("fbpixel $t0,$t1",
                        "Plot one Cartesian pixel using the current color",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 fffff sssss 00000 00000 111000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                plotColor(RegisterFile.getValue(operands[0]),
                                        RegisterFile.getValue(operands[1]), currentColor);
                            }
                        }));

        // fbbackground $t0 -- set the palette color used for blank pixels.
        instructionList.add(
                new BasicInstruction("fbbackground $t0",
                        "Set background using palette ID 0-14",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 fffff 00000 111010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                backgroundColor = colorFromValue(RegisterFile.getValue(operands[0]));
                            }
                        }));

        // fbshow $zero -- flush the framebuffer to MARS Bitmap Display memory.
        instructionList.add(
                new BasicInstruction("fbshow $zero",
                        "Flush the framebuffer to MARS Bitmap Display memory",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 00000 00000 fffff 00000 110100",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                flushBitmap(statement);
                            }
                        }));
    }

    /** Add the small integer core used by PixelMIPS examples. */
    private void addCoreArithmeticInstructions() {
        instructionList.add(
                new BasicInstruction("add $t0,$t1,$t2",
                        "Add two registers and store the result",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 100000",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) + RegisterFile.getValue(operands[2]));
                            }
                        }));

        instructionList.add(
                new BasicInstruction("addi $t0,$t1,-100",
                        "Add a signed 16-bit immediate to a register",
                        BasicInstructionFormat.I_FORMAT,
                        "001000 sssss fffff tttttttttttttttt",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int immediate = operands[2] << 16 >> 16;
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) + immediate);
                            }
                        }));

        instructionList.add(
                new BasicInstruction("sub $t0,$t1,$t2",
                        "Subtract the third register from the second",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 100010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) - RegisterFile.getValue(operands[2]));
                            }
                        }));

        instructionList.add(
                new BasicInstruction("and $t0,$t1,$t2",
                        "Bitwise AND two registers",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 100100",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) & RegisterFile.getValue(operands[2]));
                            }
                        }));

        instructionList.add(
                new BasicInstruction("or $t0,$t1,$t2",
                        "Bitwise OR two registers",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 100101",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) | RegisterFile.getValue(operands[2]));
                            }
                        }));

        instructionList.add(
                new BasicInstruction("xor $t0,$t1,$t2",
                        "Bitwise XOR two registers",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 100110",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                RegisterFile.updateRegister(operands[0],
                                        RegisterFile.getValue(operands[1]) ^ RegisterFile.getValue(operands[2]));
                            }
                        }));

        instructionList.add(
                new BasicInstruction("slt $t0,$t1,$t2",
                        "Set the destination to 1 when the first source is less than the second",
                        BasicInstructionFormat.R_FORMAT,
                        "000000 sssss ttttt fffff 00000 101010",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                int result = RegisterFile.getValue(operands[1]) < RegisterFile.getValue(operands[2]) ? 1 : 0;
                                RegisterFile.updateRegister(operands[0], result);
                            }
                        }));

        instructionList.add(
                new BasicInstruction("bne $t0,$t1,label",
                        "Branch to label when two registers are different",
                        BasicInstructionFormat.I_BRANCH_FORMAT,
                        "000101 sssss ttttt iiiiiiiiiiiiiiii",
                        new SimulationCode() {
                            public void simulate(ProgramStatement statement) throws ProcessingException {
                                int[] operands = statement.getOperands();
                                if (RegisterFile.getValue(operands[0]) != RegisterFile.getValue(operands[1])) {
                                    RegisterFile.setProgramCounter(operands[2]);
                                }
                            }
                        }));

    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(high, value));
    }

    private static void clearBitmap(int value) {
        for (int y = 0; y < MAX_HEIGHT; y++) {
            for (int x = 0; x < MAX_WIDTH; x++) {
                bitmap[y][x] = value;
            }
        }
    }

    private static void plotColor(int cartesianX, int cartesianY, int color) {
        int x = originX + cartesianX;
        int y = originY - cartesianY;
        if (x >= 0 && x < width && y >= 0 && y < height) {
            bitmap[y][x] = color;
        }
    }

    private static void drawRectangle(int cartesianX, int cartesianY, boolean filled) {
        for (int dy = 0; dy < rectangleHeight; dy++) {
            for (int dx = 0; dx < rectangleWidth; dx++) {
                boolean edge = dx == 0 || dy == 0
                        || dx == rectangleWidth - 1 || dy == rectangleHeight - 1;
                if (edge || (filled && patternMatches(dx, dy))) {
                    plotColor(cartesianX + dx, cartesianY + dy, currentColor);
                }
            }
        }
    }

    private static boolean patternMatches(int x, int y) {
        switch (currentPattern) {
            case 1: // checkerboard
                return (x + y) % 2 == 0;
            case 2: // vertical stripes
                return x % 2 == 0;
            default: // solid
                return true;
        }
    }

    private static void flushBitmap(ProgramStatement statement) throws ProcessingException {
        for (int displayY = 0; displayY < DISPLAY_HEIGHT; displayY++) {
            int logicalY = displayY / PIXEL_SCALE;
            for (int displayX = 0; displayX < DISPLAY_WIDTH; displayX++) {
                int logicalX = displayX / PIXEL_SCALE;
                int address = BITMAP_BASE_ADDRESS + ((displayY * DISPLAY_WIDTH + displayX) * 4);
                int pixel = (logicalX < width && logicalY < height)
                        ? bitmap[logicalY][logicalX]
                        : BLANK;
                int color = pixel == BLANK ? backgroundColor : pixel;
                try {
                    Globals.memory.setWord(address, color);
                } catch (AddressErrorException error) {
                    throw new ProcessingException(statement, error);
                }
            }
        }
    }

    private static int colorFromValue(int value) {
        return colorForValue(value);
    }

    private static int colorForValue(int value) {
        switch (value) {
            case 0:
                return 0x00000000; // black
            case 1:
                return 0x00FFFFFF; // axis: white
            case 2:
                return 0x00FF0000; // red
            case 3:
                return 0x0000FF00; // green
            case 4:
                return 0x000000FF; // blue
            case 5:
                return 0x00FFFF00; // yellow
            case 6:
                return 0x0000FFFF; // cyan
            case 7:
                return 0x00FF00FF; // magenta
            case 8:
                return 0x00FF8000; // orange
            case 9:
                return 0x00800080; // purple
            case 10:
                return 0x00808080; // gray
            case 11:
                return 0x00FF80C0; // pink
            case 12:
                return 0x00804000; // brown
            case 13:
                return 0x00008000; // dark green
            case 14:
                return 0x00000080; // dark blue
            default:
                return 0x00000000; // blank: black
        }
    }
}
