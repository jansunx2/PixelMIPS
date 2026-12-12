# PixelMIPS example: simple house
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

    # Dark-blue sky (palette color 14).
    addi    $t0, $zero, 14
    fbbackground $t0
    add     $t0, $zero, $zero
    fbclear $t0

    # Green house body (palette color 3).
    addi    $t0, $zero, 3
    fbcolor $t0
    addi    $t0, $zero, 36
    addi    $t1, $zero, 20
    fbsize  $t0, $t1
    addi    $t0, $zero, 18
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 14
    sub     $t1, $zero, $t1
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    
        # Two blue windows (palette color 4).
    addi    $t0, $zero, 4
    fbcolor $t0
    addi    $t0, $zero, 8
    addi    $t1, $zero, 8
    fbsize  $t0, $t1
    addi    $t0, $zero, 12
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 0
    fbrect  $t0, $t1, $t2
    addi    $t0, $zero, 4
    fbrect  $t0, $t1, $t2

    # Red stepped roof (palette color 2).
    addi    $t0, $zero, 2
    fbcolor $t0

    addi    $t0, $zero, 44
    addi    $t1, $zero, 4
    fbsize  $t0, $t1
    addi    $t0, $zero, 22
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 6
    fbrect  $t0, $t1, $t2

    addi    $t0, $zero, 36
    fbsize  $t0, $t1
    addi    $t0, $zero, 18
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 10
    fbrect  $t0, $t1, $t2

    addi    $t0, $zero, 28
    fbsize  $t0, $t1
    addi    $t0, $zero, 14
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 14
    fbrect  $t0, $t1, $t2

    # Brown door (palette color 12).
    addi    $t0, $zero, 12
    fbcolor $t0
    addi    $t0, $zero, 8
    addi    $t1, $zero, 12
    fbsize  $t0, $t1
    addi    $t0, $zero, 4
    sub     $t0, $zero, $t0
    addi    $t1, $zero, 14
    sub     $t1, $zero, $t1
    fbrect  $t0, $t1, $t2

    # Small yellow sun (palette color 5).
    addi    $t0, $zero, 5
    fbcolor $t0
    addi    $t0, $zero, 8
    addi    $t1, $zero, 8
    fbsize  $t0, $t1
    addi    $t0, $zero, 34
    addi    $t1, $zero, 18
    fbrect  $t0, $t1, $t2

    fbshow  $zero
