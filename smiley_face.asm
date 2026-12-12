# PixelMIPS example: simple smiley face
#
# Display setup:
#   1 x 1 units, 512 x 256 pixels, static-data base address.
# PixelMIPS renders each logical pixel as a 4 x 4 display block.

.text
.globl main

main:
    # 128 x 64 logical canvas, centered at Cartesian (0,0).
    addi    $t0, $zero, 128
    addi    $t1, $zero, 64
    fbinit  $t0, $t1
    addi    $t0, $zero, 64
    addi    $t1, $zero, 32
    fborigin $t0, $t1

    # Face:
    addi    $t0, $zero, 5
    fbcolor $t0
    addi    $t0, $zero, 40
    addi    $t1, $zero, 40
    fbsize  $t0, $t1
    addi    $t0, $zero, 20
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 20
    sub     $t1, $zero, $t1
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2

    # Eyes and mouth:
    addi    $t0, $zero, 2
    fbcolor $t0
    addi    $t0, $zero, 6
    addi    $t1, $zero, 8
    fbsize  $t0, $t1

    addi    $t0, $zero, 11
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 6
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2

    addi    $t0, $zero, 5
    fbrect  $t0, $t1, $t2

    addi    $t0, $zero, 20
    addi    $t1, $zero, 4
    fbsize  $t0, $t1
    addi    $t0, $zero, 10
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 12
    sub     $t1, $zero, $t1
    fbrect  $t0, $t1, $t2

    fbshow  $zero
