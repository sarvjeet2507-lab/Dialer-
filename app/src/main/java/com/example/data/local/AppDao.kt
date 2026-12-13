package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BlockedNumberEntity
import com.example.data.model.CallLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY firstName COLLATE NOCASE ASC, lastName COLLATE NOCASE ASC")
    fun observeAllContacts(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE isFavorite = 1 ORDER BY firstName COLLATE NOCASE ASC")
    fun observeFavorites(): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE id = :id LIMIT 1")
    suspend fun getContactById(id: Long): ContactEntity?

    @Query("SELECT COUNT(*) FROM contacts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: ContactEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(contacts: List<ContactEntity>): List<Long>

    @Update
    suspend fun update(contact: ContactEntity)

    @Delete
    suspend fun delete(contact: ContactEntity)

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun observeAllCalls(): Flow<List<CallLogEntity>>

    @Query("SELECT COUNT(*) FROM call_logs WHERE callType = 'MISSED' AND isRead = 0")
    fun observeUnreadMissedCount(): Flow<Int>

    @Query("UPDATE call_logs SET isRead = 1 WHERE callType = 'MISSED' AND isRead = 0")
    suspend fun markAllMissedRead()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(call: CallLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(calls: List<CallLogEntity>)

    @Query("UPDATE call_logs SET durationSeconds = :durationSeconds WHERE id = :id")
    suspend fun updateDuration(id: Long, durationSeconds: Int)

    @Query("UPDATE call_logs SET callType = :callType WHERE id = :id")
    suspend fun updateCallType(id: Long, callType: String)

    @Query("UPDATE call_logs SET recordingPath = :path, recordingDurationSeconds = :durationSec WHERE id = :id")
    suspend fun updateRecording(id: Long, path: String, durationSec: Int)

    @Query("DELETE FROM call_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM call_logs")
    suspend fun clearAll()
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun observeAllMessages(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE threadPhoneNumber = :phone ORDER BY timestamp ASC")
    fun observeMessagesForThread(phone: String): Flow<List<MessageEntity>>

    @Query("SELECT COUNT(*) FROM messages WHERE isFromMe = 0 AND isRead = 0")
    fun observeUnreadMessageCount(): Flow<Int>

    @Query("UPDATE messages SET isRead = 1 WHERE threadPhoneNumber = :phone AND isFromMe = 0 AND isRead = 0")
    suspend fun markThreadRead(phone: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(messages: List<MessageEntity>)

    @Query("UPDATE messages SET reaction = :reaction WHERE id = :id")
    suspend fun updateReaction(id: Long, reaction: String?)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM messages WHERE threadPhoneNumber = :phone")
    suspend fun deleteThread(phone: String)
}

@Dao
interface BlockedNumberDao {
    @Query("SELECT * FROM blocked_numbers ORDER BY blockedAt DESC")
    fun observeAllBlocked(): Flow<List<BlockedNumberEntity>>

    @Query("SELECT * FROM blocked_numbers WHERE normalizedNumber = :normalized LIMIT 1")
    suspend fun findByNormalized(normalized: String): BlockedNumberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(blocked: BlockedNumberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(blocked: List<BlockedNumberEntity>)

    @Query("UPDATE blocked_numbers SET blockedCount = blockedCount + 1 WHERE normalizedNumber = :normalized")
    suspend fun incrementBlockedCount(normalized: String)

    @Query("DELETE FROM blocked_numbers WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM blocked_numbers WHERE normalizedNumber = :normalized")
    suspend fun deleteByNormalized(normalized: String)
}
