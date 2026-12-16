package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BarberDao {
    // Config
    @Query("SELECT * FROM configuracion_sistema WHERE id = 1")
    fun observeConfig(): Flow<SystemConfigEntity?>

    @Query("SELECT * FROM configuracion_sistema WHERE id = 1")
    suspend fun getConfigOnce(): SystemConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: SystemConfigEntity)

    // Services
    @Query("SELECT * FROM servicios ORDER BY id ASC")
    fun observeServices(): Flow<List<ServiceEntity>>

    @Query("SELECT * FROM servicios ORDER BY id ASC")
    suspend fun getServicesOnce(): List<ServiceEntity>

    @Query("SELECT COUNT(*) FROM servicios")
    suspend fun countServices(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: ServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<ServiceEntity>)

    @Update
    suspend fun updateService(service: ServiceEntity)

    @Query("DELETE FROM servicios WHERE id = :id")
    suspend fun deleteService(id: Long)

    @Query("SELECT * FROM servicios WHERE id = :id LIMIT 1")
    suspend fun getServiceById(id: Long): ServiceEntity?

    @Query("SELECT * FROM servicios WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findServiceByRemoteId(remoteId: Long): ServiceEntity?

    // Appointments
    @Query("SELECT * FROM citas ORDER BY fecha ASC, horaInicio ASC")
    fun observeAppointments(): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM citas ORDER BY fecha ASC, horaInicio ASC")
    suspend fun getAppointmentsOnce(): List<AppointmentEntity>

    @Query("SELECT COUNT(*) FROM citas")
    suspend fun countAppointments(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: AppointmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<AppointmentEntity>)

    @Update
    suspend fun updateAppointment(appointment: AppointmentEntity)

    @Query("DELETE FROM citas WHERE id = :id")
    suspend fun deleteAppointment(id: Long)

    @Query("SELECT * FROM citas WHERE tokenReprogramacion = :token LIMIT 1")
    suspend fun findByToken(token: String): AppointmentEntity?

    @Query("SELECT * FROM citas WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findAppointmentByRemoteId(remoteId: Long): AppointmentEntity?

    // Blocks
    @Query("SELECT * FROM bloqueos_agenda ORDER BY fecha ASC, horaInicio ASC")
    fun observeBlocks(): Flow<List<AgendaBlockEntity>>

    @Query("SELECT * FROM bloqueos_agenda ORDER BY fecha ASC, horaInicio ASC")
    suspend fun getBlocksOnce(): List<AgendaBlockEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: AgendaBlockEntity): Long

    @Update
    suspend fun updateBlock(block: AgendaBlockEntity)

    @Query("SELECT * FROM bloqueos_agenda WHERE id = :id LIMIT 1")
    suspend fun getBlockById(id: Long): AgendaBlockEntity?

    @Query("SELECT * FROM bloqueos_agenda WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findBlockByRemoteId(remoteId: Long): AgendaBlockEntity?

    @Query("DELETE FROM bloqueos_agenda WHERE id = :id")
    suspend fun deleteBlock(id: Long)

    // Testimonials
    @Query("SELECT * FROM testimonios ORDER BY id DESC")
    fun observeTestimonials(): Flow<List<TestimonialEntity>>

    @Query("SELECT * FROM testimonios ORDER BY id DESC")
    suspend fun getTestimonialsOnce(): List<TestimonialEntity>

    @Query("SELECT COUNT(*) FROM testimonios")
    suspend fun countTestimonials(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestimonial(testimonial: TestimonialEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTestimonials(testimonials: List<TestimonialEntity>)

    @Query("SELECT * FROM testimonios WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findTestimonialByRemoteId(remoteId: Long): TestimonialEntity?

    // Gallery
    @Query("SELECT * FROM galeria_cortes ORDER BY createdAtEpoch DESC, id DESC")
    fun observeGallery(): Flow<List<GalleryItemEntity>>

    @Query("SELECT * FROM galeria_cortes ORDER BY createdAtEpoch DESC, id DESC")
    suspend fun getGalleryOnce(): List<GalleryItemEntity>

    @Query("SELECT COUNT(*) FROM galeria_cortes")
    suspend fun countGallery(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGalleryItem(item: GalleryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGalleryItems(items: List<GalleryItemEntity>)

    @Query("SELECT * FROM galeria_cortes WHERE id = :id LIMIT 1")
    suspend fun getGalleryById(id: Long): GalleryItemEntity?

    @Query("SELECT * FROM galeria_cortes WHERE remoteId = :remoteId LIMIT 1")
    suspend fun findGalleryByRemoteId(remoteId: Long): GalleryItemEntity?

    @Query("DELETE FROM galeria_cortes WHERE id = :id")
    suspend fun deleteGalleryItem(id: Long)
}
