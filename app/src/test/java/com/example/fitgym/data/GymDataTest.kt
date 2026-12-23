package com.example.fitgym.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GymDataTest {

    @Test
    fun library_has48Exercises_eightPerMuscle() {
        assertEquals(48, GymData.exercises.size)
        assertEquals(48, GymData.exercises.map { it.id }.distinct().size)
        GymData.muscles.forEach { muscle ->
            assertEquals(muscle.id, 8, GymData.exerciseCount(muscle.id))
        }
    }

    @Test
    fun library_hasSixMuscles_andCompleteExerciseData() {
        assertEquals(
            listOf("chest", "back", "legs", "shoulders", "arms", "core"),
            GymData.muscles.map { it.id }
        )
        val muscleIds = GymData.muscles.map { it.id }.toSet()
        GymData.exercises.forEach { exercise ->
            assertTrue("exercise ${exercise.id} muscle", exercise.muscleId in muscleIds)
            assertTrue("exercise ${exercise.id} name", exercise.name.isNotBlank())
            assertTrue("exercise ${exercise.id} nameEn", exercise.nameEn.isNotBlank())
            assertTrue("exercise ${exercise.id} equipment", exercise.equipment.isNotBlank())
            assertTrue("exercise ${exercise.id} level", exercise.level.isNotBlank())
            assertTrue("exercise ${exercise.id} setCount", exercise.setCount > 0)
            assertTrue("exercise ${exercise.id} steps", exercise.steps.isNotEmpty())
            assertTrue("exercise ${exercise.id} mistakes", exercise.mistakes.isNotEmpty())
            assertTrue("exercise ${exercise.id} tip", exercise.tip.isNotBlank())
        }
    }

    @Test
    fun everyExercise_hasAnImage_andUnknownIdHasNone() {
        GymData.exercises.forEach { exercise ->
            assertTrue(
                "exercise ${exercise.id} image",
                ExerciseImages.resId(exercise.id) != 0
            )
        }
        assertEquals(0, ExerciseImages.resId(0))
        assertEquals(0, ExerciseImages.resId(999))
    }

    @Test
    fun plans_areTheFiveV3Plans_withTheirTrainingDays() {
        assertEquals(
            listOf("full", "ppl", "arnold", "bro", "ul"),
            GymData.plans.map { it.id }
        )
        // Day templates per plan (PPL/Arnold templates repeat twice a week,
        // which is why daysPerWeek can exceed the template count).
        assertEquals(
            mapOf("full" to 3, "ppl" to 3, "arnold" to 3, "bro" to 5, "ul" to 4),
            GymData.plans.associate { it.id to it.days.size }
        )
        assertEquals(
            listOf("يوم الدفع", "يوم السحب", "يوم الرجل"),
            GymData.planById("ppl")!!.days.map { it.name }
        )
        assertEquals(
            listOf("يوم الصدر", "يوم الظهر", "يوم الكتف", "يوم الذراع", "يوم الرجل"),
            GymData.planById("bro")!!.days.map { it.name }
        )
        assertEquals("ppl", GymData.DEFAULT_PLAN_ID)
    }

    @Test
    fun everyPlanDay_referencesRealExercises() {
        GymData.plans.forEach { plan ->
            assertTrue(plan.days.isNotEmpty())
            plan.days.forEach { day ->
                assertTrue(day.exerciseIds.isNotEmpty())
                day.exerciseIds.forEach { exerciseId ->
                    assertTrue(
                        "plan ${plan.id} day ${day.name} exercise $exerciseId",
                        GymData.exerciseById(exerciseId) != null
                    )
                }
            }
        }
    }

    @Test
    fun planDays_areGenuinelyDifferentWorkouts() {
        GymData.plans.forEach { plan ->
            val dayExerciseSets = plan.days.map { it.exerciseIds.toSet() }
            assertEquals(
                "plan ${plan.id} repeats a day",
                dayExerciseSets.size,
                dayExerciseSets.distinct().size
            )
        }
        // Push day vs pull day of the default plan share no exercise.
        val push = GymData.workoutSetsFor("ppl", 0).map { it.exerciseId }.toSet()
        val pull = GymData.workoutSetsFor("ppl", 1).map { it.exerciseId }.toSet()
        assertTrue(push.intersect(pull).isEmpty())
        // Different plans produce different workouts too.
        assertNotEquals(
            GymData.workoutSetsFor("ppl", 0).map { it.exerciseId },
            GymData.workoutSetsFor("full", 0).map { it.exerciseId }
        )
    }

    @Test
    fun workoutSetsFor_buildsNumberedSetsWithActualEqualToTarget() {
        val sets = GymData.workoutSetsFor(GymData.DEFAULT_PLAN_ID, 0)
        assertTrue(sets.isNotEmpty())
        assertEquals(sets.size, sets.map { it.id }.distinct().size)
        sets.forEach { set ->
            assertEquals(set.targetReps, set.actualReps)
            assertTrue(set.targetReps > 0)
            assertTrue(set.weight >= 0f)
            assertTrue(!set.done)
            assertEquals(GymData.exerciseById(set.exerciseId)?.name, set.exerciseName)
        }
        // Set numbers run 1..n inside each exercise, matching its setCount.
        sets.groupBy { it.exerciseId }.forEach { (exerciseId, exerciseSets) ->
            assertEquals(
                (1..exerciseSets.size).toList(),
                exerciseSets.map { it.setNumber }
            )
            assertEquals(GymData.exerciseById(exerciseId)?.setCount, exerciseSets.size)
        }
    }

    @Test
    fun workoutSetsFor_unknownPlanIsEmpty_andDayIndexClamps() {
        assertTrue(GymData.workoutSetsFor("no-such-plan", 0).isEmpty())
        assertEquals(
            GymData.workoutSetsFor("ppl", 2).map { it.exerciseId },
            GymData.workoutSetsFor("ppl", 99).map { it.exerciseId }
        )
        assertEquals(
            GymData.workoutSetsFor("ppl", 0).map { it.exerciseId },
            GymData.workoutSetsFor("ppl", -1).map { it.exerciseId }
        )
    }
}
