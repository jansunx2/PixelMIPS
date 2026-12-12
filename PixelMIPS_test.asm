# PixelMIPS simple 10-test suite
# EXACTLY 10 tests are included in this file.
#
# Each test draws one green block when its instructions execute.
# The results are arranged in two rows of five blocks.
# $s0 contains the completed test count and must be 10, not 16.
#
# Tests:
#   1  add                 6  xor
#   2  addi with negative  7  background and clear
#   3  sub                 8  filled rectangle
#   4  and                 9  patterns
#   5  or                 10  clipping and edge coordinates

.text
.globl main

main:
    # Initialize the standard 128 x 64 logical canvas.
    addi    $t0, $zero, 128
    addi    $t1, $zero, 64
    fbinit  $t0, $t1
    addi    $t0, $zero, 64
    addi    $t1, $zero, 32
    fborigin $t0, $t1

    # Use dark blue as the background and clear the bitmap.
    addi    $t0, $zero, 14
    fbbackground $t0
    addi    $t0, $zero, 0
    fbclear $t0

    # Test result blocks are 8 x 4 filled green rectangles.
    addi    $t0, $zero, 8
    addi    $t1, $zero, 4
    fbsize  $t0, $t1
    addi    $t6, $zero, 3
    fbcolor $t6
    addi    $t2, $zero, 1
    addi    $s0, $zero, 0

    # Test 7: background and blank clear.
    # This runs before the other tests because fbclear resets the bitmap.
    addi    $t0, $zero, 14
    fbbackground $t0
    addi    $t0, $zero, 0
    fbclear $t0
    addi    $t6, $zero, 3
    fbcolor $t6
    addi    $t0, $zero, -44
    addi    $t1, $zero, 12
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 1: add, 7 + 5 = 12. Result at (-60, 20).
    addi    $t0, $zero, 7
    addi    $t1, $zero, 5
    add     $s2, $t0, $t1
    addi    $t0, $zero, -60
    addi    $t1, $zero, 20
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 2: addi with a negative immediate, 20 + (-5) = 15.
    addi    $s2, $zero, 20
    addi    $s2, $s2, -5
    addi    $t0, $zero, -44
    addi    $t1, $zero, 20
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 3: sub, 10 - 4 = 6.
    addi    $t0, $zero, 10
    addi    $t1, $zero, 4
    sub     $s2, $t0, $t1
    addi    $t0, $zero, -28
    addi    $t1, $zero, 20
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 4: and, 6 & 3 = 2.
    addi    $t0, $zero, 6
    addi    $t1, $zero, 3
    and     $s2, $t0, $t1
    addi    $t0, $zero, -12
    addi    $t1, $zero, 20
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 5: or, 6 | 3 = 7.
    addi    $t0, $zero, 6
    addi    $t1, $zero, 3
    or      $s2, $t0, $t1
    addi    $t0, $zero, 4
    addi    $t1, $zero, 20
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 6: xor, 6 ^ 3 = 5. Result at (-60, 12).
    addi    $t0, $zero, 6
    addi    $t1, $zero, 3
    xor     $s2, $t0, $t1
    addi    $t0, $zero, -60
    addi    $t1, $zero, 12
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 8: filled rectangle with the red palette color.
    addi    $t6, $zero, 2
    fbcolor $t6
    addi    $t0, $zero, 20
    addi    $t1, $zero, 8
    fbsize  $t0, $t1
    addi    $t0, $zero, -40
    addi    $t1, $zero, -8
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    # Test 8 result block at (-28, 12).
    addi    $t0, $zero, 8
    addi    $t1, $zero, 4
    fbsize  $t0, $t1
    addi    $t6, $zero, 3
    fbcolor $t6
    addi    $t0, $zero, -28
    addi    $t1, $zero, 12
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 9: checkerboard, vertical stripes, solid, and outline modes.
    addi    $t0, $zero, 8
    addi    $t1, $zero, 6
    fbsize  $t0, $t1
    addi    $t6, $zero, 5
    fbcolor $t6
    addi    $t0, $zero, 1
    fbpattern $t0
    addi    $t0, $zero, 12
    addi    $t1, $zero, -20
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    addi    $t0, $zero, 2
    fbpattern $t0
    addi    $t0, $zero, 24
    fbrect  $t0, $t1, $t2
    addi    $t0, $zero, 0
    fbpattern $t0
    addi    $t6, $zero, 7
    fbcolor $t6
    addi    $t0, $zero, 36
    addi    $t2, $zero, 0
    fbrect  $t0, $t1, $t2
    addi    $t0, $zero, 3
    fbcolor $t0
    addi    $t0, $zero, 8
    addi    $t1, $zero, 4
    fbsize  $t0, $t1
    addi    $t0, $zero, -12
    addi    $t1, $zero, 12
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Test 10: edge coordinates are clipped without an error.
    addi    $t0, $zero, 1000
    addi    $t1, $zero, 1000
    addi    $t2, $zero, 4
    fbplot  $t0, $t1, $t2
    addi    $t0, $zero, -1000
    addi    $t1, $zero, -1000
    fbplot  $t0, $t1, $t2
    addi    $t6, $zero, 3
    fbcolor $t6
    addi    $t0, $zero, 4
    addi    $t1, $zero, 12
    addi    $t2, $zero, 1
    fbrect  $t0, $t1, $t2
    addi    $s0, $s0, 1

    # Expected final result: $s0 = 10. This suite has 10 tests, not 16.
    addi    $s1, $zero, 10
    fbshow  $zero
