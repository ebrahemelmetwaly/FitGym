# FitGym release rules.
# The app uses no reflection-based serialization (backup JSON is built with org.json
# by explicit keys), so no broad keep rules are required. Keep the reminder receiver
# and ViewModel entry points explicit for safety.
-keep class com.example.fitgym.util.WorkoutReminderReceiver { *; }
-keep class com.example.fitgym.util.ReminderBootReceiver { *; }
-keep class com.example.fitgym.viewmodel.GymViewModel { *; }
