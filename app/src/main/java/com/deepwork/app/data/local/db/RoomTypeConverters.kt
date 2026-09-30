package com.deepwork.app.data.local.db

import androidx.room.TypeConverter
import com.deepwork.app.domain.model.DistractionBucket
import com.deepwork.app.domain.model.GoalOutcome
import com.deepwork.app.domain.model.HealthReason
import com.deepwork.app.domain.model.IntegrityState
import com.deepwork.app.domain.model.Mechanism
import com.deepwork.app.domain.model.OwnerType
import com.deepwork.app.domain.model.ProtectionHealth
import com.deepwork.app.domain.model.SessionStatus
import org.json.JSONArray

class RoomTypeConverters {
    @TypeConverter
    fun fromStringList(values: List<String>): String = JSONArray(values).toString()

    @TypeConverter
    fun toStringList(serializedValues: String): List<String> {
        val values = JSONArray(serializedValues)
        return List(values.length()) { index -> values.getString(index) }
    }

    @TypeConverter
    fun fromSessionStatus(value: SessionStatus?): String? = value?.name

    @TypeConverter
    fun toSessionStatus(value: String?): SessionStatus? = value?.let(SessionStatus::valueOf)

    @TypeConverter
    fun fromGoalOutcome(value: GoalOutcome?): String? = value?.name

    @TypeConverter
    fun toGoalOutcome(value: String?): GoalOutcome? = value?.let(GoalOutcome::valueOf)

    @TypeConverter
    fun fromDistractionBucket(value: DistractionBucket?): String? = value?.name

    @TypeConverter
    fun toDistractionBucket(value: String?): DistractionBucket? = value?.let(DistractionBucket::valueOf)

    @TypeConverter
    fun fromIntegrityState(value: IntegrityState?): String? = value?.name

    @TypeConverter
    fun toIntegrityState(value: String?): IntegrityState? = value?.let(IntegrityState::valueOf)

    @TypeConverter
    fun fromOwnerType(value: OwnerType?): String? = value?.name

    @TypeConverter
    fun toOwnerType(value: String?): OwnerType? = value?.let(OwnerType::valueOf)

    @TypeConverter
    fun fromMechanism(value: Mechanism?): String? = value?.name

    @TypeConverter
    fun toMechanism(value: String?): Mechanism? = value?.let(Mechanism::valueOf)

    @TypeConverter
    fun fromProtectionHealth(value: ProtectionHealth?): String? = value?.name

    @TypeConverter
    fun toProtectionHealth(value: String?): ProtectionHealth? = value?.let(ProtectionHealth::valueOf)

    @TypeConverter
    fun fromHealthReason(value: HealthReason?): String? = value?.name

    @TypeConverter
    fun toHealthReason(value: String?): HealthReason? = value?.let(HealthReason::valueOf)
}
