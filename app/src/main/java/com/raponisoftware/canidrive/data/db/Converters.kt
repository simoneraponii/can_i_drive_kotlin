package com.raponisoftware.canidrive.data.db

import androidx.room.TypeConverter
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    /** Serializza un [LocalDate] nella stringa `yyyy-MM-dd` per la persistenza su Room. */
    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.format(dateFormatter)

    /** Deserializza una stringa `yyyy-MM-dd` in un [LocalDate]. */
    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? =
        value?.let { LocalDate.parse(it, dateFormatter) }

    /** Serializza un [LocalDateTime] nella stringa `yyyy-MM-dd HH:mm:ss` per la persistenza su Room. */
    @TypeConverter
    fun fromLocalDateTime(dateTime: LocalDateTime?): String? =
        dateTime?.format(dateTimeFormatter)

    /** Deserializza una stringa `yyyy-MM-dd HH:mm:ss` in un [LocalDateTime]. */
    @TypeConverter
    fun toLocalDateTime(value: String?): LocalDateTime? =
        value?.let { LocalDateTime.parse(it, dateTimeFormatter) }
}
