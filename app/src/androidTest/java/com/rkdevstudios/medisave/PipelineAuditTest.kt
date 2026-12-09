package com.rkdevstudios.medisave

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.rkdevstudios.medisave.data.AppDatabase
import com.rkdevstudios.medisave.data.MedicineRepository
import com.rkdevstudios.medisave.model.Medicine
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PipelineAuditTest {

    @Test
    fun runPipelineAudit() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()
            val localDb = AppDatabase.getDatabase(context)
            val medRepo = MedicineRepository(context)

            val currentUser = auth.currentUser
            if (currentUser == null) {
                android.util.Log.e("PIPELINE_AUDIT", "No user logged in on the emulator! Cannot run audit.")
                return@runBlocking
            }
            val uid = currentUser.uid
            android.util.Log.i("PIPELINE_AUDIT", "Starting pipeline audit for user: $uid")

            // 1. Create a medicine reminder
            val medicine = Medicine(
                name = "AuditPill",
                dose = "1 Tablet",
                times = listOf("12:00"),
                instruction = "Take with water",
                statusMap = emptyMap(),
                pillsLeft = 10,
                totalStock = 10,
                doseQuantity = 1,
                refillAt = 2,
                repeatDays = listOf(1, 2, 3, 4, 5, 6, 7),
                startDate = java.time.LocalDate.now().toString(),
                gracePeriodMinutes = 30,
                caregiverAlertEnabled = true
            )

            // Add medicine to Firestore & Room
            val medId = medRepo.addMedicine(uid, medicine).getOrThrow()
            android.util.Log.i("PIPELINE_AUDIT", "Created medicine with ID: $medId")

            // 2. Mark as TAKEN
            val todayStr = java.time.LocalDate.now().toString()
            medRepo.updateMedicineStatus(uid, medId, todayStr, "12:00", "TAKEN").getOrThrow()
            android.util.Log.i("PIPELINE_AUDIT", "Marked AuditPill as TAKEN for 12:00 slot")

            // Force sync to Firestore immediately
            medRepo.syncPendingItems()
            android.util.Log.i("PIPELINE_AUDIT", "Force synced pending items to Firestore")

            // 3. Immediately verify users/{uid}/medicines/{medicineId}
            val medDoc = db.collection("users").document(uid)
                .collection("medicines").document(medId).get().await()

            android.util.Log.i("PIPELINE_AUDIT", "=== FIRESTORE MEDICINE DOCUMENT ===")
            android.util.Log.i("PIPELINE_AUDIT", "Path: users/$uid/medicines/$medId")
            android.util.Log.i("PIPELINE_AUDIT", "Name: ${medDoc.getString("name")}")
            android.util.Log.i("PIPELINE_AUDIT", "statusMap: ${medDoc.get("statusMap")}")

            // 4. Immediately verify doseLogs/{uid}/logs contents
            val logId = "${uid}_${medId}_${todayStr}_12:00"
            val logDoc = db.collection("doseLogs").document(uid)
                .collection("logs").document(logId).get().await()

            android.util.Log.i("PIPELINE_AUDIT", "=== FIRESTORE DOSE LOG DOCUMENT ===")
            android.util.Log.i("PIPELINE_AUDIT", "Path: doseLogs/$uid/logs/$logId")
            android.util.Log.i("PIPELINE_AUDIT", "Exists: ${logDoc.exists()}")
            if (logDoc.exists()) {
                android.util.Log.i("PIPELINE_AUDIT", "Data: ${logDoc.data}")
            }
        }
    }
}
