package com.example.fitgym.data

import com.example.fitgym.R

/**
 * Maps an exercise id (see [GymData.exercises]) to its image in
 * `res/drawable-nodpi/ex_XX.png`.
 *
 * The images are realistic-style generated imagery (not real photographs):
 * one athlete performing each exercise with its correct equipment, in the
 * app's dark/golden gym look.
 */
object ExerciseImages {

    /** Drawable resource id for [exerciseId], or 0 if the id is unknown. */
    fun resId(exerciseId: Int): Int = when (exerciseId) {
        1 -> R.drawable.ex_01
        2 -> R.drawable.ex_02
        3 -> R.drawable.ex_03
        4 -> R.drawable.ex_04
        5 -> R.drawable.ex_05
        6 -> R.drawable.ex_06
        7 -> R.drawable.ex_07
        8 -> R.drawable.ex_08
        9 -> R.drawable.ex_09
        10 -> R.drawable.ex_10
        11 -> R.drawable.ex_11
        12 -> R.drawable.ex_12
        13 -> R.drawable.ex_13
        14 -> R.drawable.ex_14
        15 -> R.drawable.ex_15
        16 -> R.drawable.ex_16
        17 -> R.drawable.ex_17
        18 -> R.drawable.ex_18
        19 -> R.drawable.ex_19
        20 -> R.drawable.ex_20
        21 -> R.drawable.ex_21
        22 -> R.drawable.ex_22
        23 -> R.drawable.ex_23
        24 -> R.drawable.ex_24
        25 -> R.drawable.ex_25
        26 -> R.drawable.ex_26
        27 -> R.drawable.ex_27
        28 -> R.drawable.ex_28
        29 -> R.drawable.ex_29
        30 -> R.drawable.ex_30
        31 -> R.drawable.ex_31
        32 -> R.drawable.ex_32
        33 -> R.drawable.ex_33
        34 -> R.drawable.ex_34
        35 -> R.drawable.ex_35
        36 -> R.drawable.ex_36
        37 -> R.drawable.ex_37
        38 -> R.drawable.ex_38
        39 -> R.drawable.ex_39
        40 -> R.drawable.ex_40
        41 -> R.drawable.ex_41
        42 -> R.drawable.ex_42
        43 -> R.drawable.ex_43
        44 -> R.drawable.ex_44
        45 -> R.drawable.ex_45
        46 -> R.drawable.ex_46
        47 -> R.drawable.ex_47
        48 -> R.drawable.ex_48
        else -> 0
    }
}
