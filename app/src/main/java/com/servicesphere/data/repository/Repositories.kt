package com.servicesphere.data.repository

import com.servicesphere.data.local.BusinessProfileDao
import com.servicesphere.data.local.BusinessProfileEntity
import com.servicesphere.data.local.ClientDao
import com.servicesphere.data.local.ClientEntity
import com.servicesphere.data.local.InvoiceDao
import com.servicesphere.data.local.InvoiceEntity
import com.servicesphere.data.local.JobDao
import com.servicesphere.data.local.JobEntity
import com.servicesphere.data.local.JobPhotoDao
import com.servicesphere.data.local.JobPhotoEntity
import com.servicesphere.data.local.JobChecklistDao
import com.servicesphere.data.local.JobChecklistItemEntity
import com.servicesphere.data.local.JobPhotoRequirementDao
import com.servicesphere.data.local.JobPhotoRequirementEntity
import com.servicesphere.data.local.CommonLineItemTemplateDao
import com.servicesphere.data.local.CommonLineItemTemplateEntity
import com.servicesphere.data.local.JobReminderDao
import com.servicesphere.data.local.JobReminderEntity
import com.servicesphere.data.local.LineItemDao
import com.servicesphere.data.local.LineItemEntity
import com.servicesphere.data.local.QuoteDao
import com.servicesphere.data.local.QuoteEntity
import com.servicesphere.data.local.SignatureDao
import com.servicesphere.data.local.SignatureEntity
import com.servicesphere.domain.model.InvoiceStatus
import com.servicesphere.domain.model.QuoteStatus
import kotlinx.coroutines.flow.Flow
import com.servicesphere.sync.*

class BusinessRepository(private val dao: BusinessProfileDao, private val outbox: SyncOutbox? = null) {
    fun observeBusinessProfile(): Flow<BusinessProfileEntity?> = dao.observeBusinessProfile()
    suspend fun getBusinessProfileOnce(): BusinessProfileEntity? = dao.getBusinessProfileOnce()
    suspend fun upsertBusinessProfile(profile: BusinessProfileEntity) { dao.upsertBusinessProfile(profile); outbox?.enqueue("business_profiles", profile.id, SyncOperationType.UPDATE, profile.syncPayload()) }
    suspend fun updateBusinessProfile(profile: BusinessProfileEntity) { dao.updateBusinessProfile(profile); outbox?.enqueue("business_profiles", profile.id, SyncOperationType.UPDATE, profile.syncPayload()) }
    suspend fun createDefaultBusinessProfileIfMissing(): BusinessProfileEntity {
        val existing = dao.getBusinessProfileOnce()
        if (existing != null) return existing
        val profile = BusinessProfileEntity(businessName = "ServiceSphere Business")
        dao.upsertBusinessProfile(profile)
        return profile
    }
}

class ClientRepository(private val dao: ClientDao, private val outbox: SyncOutbox? = null) {
    fun observeClients(): Flow<List<ClientEntity>> = dao.observeClients()
    fun observeClientById(id: String): Flow<ClientEntity?> = dao.observeClientById(id)
    fun searchClients(query: String): Flow<List<ClientEntity>> = dao.searchClients(query)
    suspend fun insertClient(client: ClientEntity) { dao.insertClient(client); outbox?.enqueue("clients", client.id, SyncOperationType.CREATE, client.syncPayload()) }
    suspend fun updateClient(client: ClientEntity) { dao.updateClient(client); outbox?.enqueue("clients", client.id, SyncOperationType.UPDATE, client.syncPayload()) }
    suspend fun deleteClient(client: ClientEntity) { dao.deleteClient(client); outbox?.enqueue("clients", client.id, SyncOperationType.DELETE) }
    suspend fun getClientByIdOnce(id: String): ClientEntity? = dao.getClientByIdOnce(id)
    fun observeClientCount(): Flow<Int> = dao.observeClientCount()
    suspend fun getClientCountOnce(): Int = dao.getClientCountOnce()
}

class JobRepository(
    private val dao: JobDao,
    private val outbox: SyncOutbox? = null,
    private val checklistDao: JobChecklistDao? = null,
    private val photoRequirementDao: JobPhotoRequirementDao? = null
) {
    fun observeJobs(): Flow<List<JobEntity>> = dao.observeJobs()
    fun observeJobById(id: String): Flow<JobEntity?> = dao.observeJobById(id)
    fun observeJobsByClient(clientId: String): Flow<List<JobEntity>> = dao.observeJobsByClient(clientId)
    fun observeJobsByStatus(status: String): Flow<List<JobEntity>> = dao.observeJobsByStatus(status)
    fun searchJobs(query: String): Flow<List<JobEntity>> = dao.searchJobs(query)
    fun observeTodayJobs(startOfDay: Long, endOfDay: Long): Flow<List<JobEntity>> = dao.observeTodayJobs(startOfDay, endOfDay)
    suspend fun insertJob(job: JobEntity) { dao.insertJob(job); outbox?.enqueue("jobs", job.id, SyncOperationType.CREATE, job.syncPayload(), job.clientId) }
    suspend fun updateJob(job: JobEntity) { dao.updateJob(job); outbox?.enqueue("jobs", job.id, SyncOperationType.UPDATE, job.syncPayload(), job.clientId) }
    suspend fun deleteJob(job: JobEntity) {
        checklistDao?.deleteForJob(job.id)
        photoRequirementDao?.deleteForJob(job.id)
        dao.deleteJob(job)
        outbox?.enqueue("jobs", job.id, SyncOperationType.DELETE)
    }
    suspend fun getJobByIdOnce(id: String): JobEntity? = dao.getJobByIdOnce(id)
    suspend fun getJobBySourceQuoteIdOnce(quoteId: String): JobEntity? = dao.getJobBySourceQuoteIdOnce(quoteId)
    fun observeJobCount(): Flow<Int> = dao.observeJobCount()
}

class JobReminderRepository(private val dao: JobReminderDao, private val outbox: SyncOutbox? = null) {
    fun observeAllReminders(): Flow<List<JobReminderEntity>> = dao.observeAllReminders()
    fun observeRemindersForJob(jobId: String): Flow<List<JobReminderEntity>> = dao.observeRemindersForJob(jobId)
    fun observeUpcomingEnabledReminders(now: Long): Flow<List<JobReminderEntity>> = dao.observeUpcomingEnabledReminders(now)
    suspend fun getReminderByIdOnce(id: String): JobReminderEntity? = dao.getReminderByIdOnce(id)
    suspend fun getFirstReminderForJobOnce(jobId: String): JobReminderEntity? = dao.getFirstReminderForJobOnce(jobId)

    suspend fun createOrUpdateReminderForJob(jobId: String, type: String, scheduledAt: Long, customTimeMillis: Long? = null): JobReminderEntity {
        val reminderTime = com.servicesphere.reminders.ReminderTimeCalculator.calculate(scheduledAt, type, customTimeMillis)
        require(reminderTime >= System.currentTimeMillis()) { "Reminder time is in the past." }
        val now = System.currentTimeMillis()
        val existing = dao.getFirstReminderForJobOnce(jobId)
        val reminder = existing?.copy(
            reminderType = type,
            reminderTimeMillis = reminderTime,
            isEnabled = true,
            hasFired = false,
            updatedAt = now
        ) ?: JobReminderEntity(
            jobId = jobId,
            reminderType = type,
            reminderTimeMillis = reminderTime,
            createdAt = now,
            updatedAt = now
        )
        if (existing == null) dao.insertReminder(reminder) else dao.updateReminder(reminder)
        outbox?.enqueue("job_reminders", reminder.id, if (existing == null) SyncOperationType.CREATE else SyncOperationType.UPDATE, reminder.syncPayload(), reminder.jobId)
        return reminder
    }

    suspend fun updateReminder(reminder: JobReminderEntity) { dao.updateReminder(reminder); outbox?.enqueue("job_reminders", reminder.id, SyncOperationType.UPDATE, reminder.syncPayload(), reminder.jobId) }
    suspend fun deleteReminder(reminder: JobReminderEntity) { dao.deleteReminder(reminder); outbox?.enqueue("job_reminders", reminder.id, SyncOperationType.DELETE) }
    suspend fun deleteRemindersForJob(jobId: String) = dao.deleteRemindersForJob(jobId)
    suspend fun disableRemindersForJob(jobId: String) = dao.disableRemindersForJob(jobId, System.currentTimeMillis())
}

class QuoteRepository(private val dao: QuoteDao, private val outbox: SyncOutbox? = null) {
    fun observeQuotes(): Flow<List<QuoteEntity>> = dao.observeQuotes()
    fun observeQuoteById(id: String): Flow<QuoteEntity?> = dao.observeQuoteById(id)
    fun observeQuotesByClient(clientId: String): Flow<List<QuoteEntity>> = dao.observeQuotesByClient(clientId)
    fun observeQuotesByJob(jobId: String): Flow<List<QuoteEntity>> = dao.observeQuotesByJob(jobId)
    fun observeQuotesByStatus(status: String): Flow<List<QuoteEntity>> = dao.observeQuotesByStatus(status)
    fun searchQuotes(query: String): Flow<List<QuoteEntity>> = dao.searchQuotes(query)
    suspend fun insertQuote(quote: QuoteEntity) { dao.insertQuote(quote); outbox?.enqueue("quotes", quote.id, SyncOperationType.CREATE, quote.syncPayload(), quote.clientId ?: quote.jobId) }
    suspend fun updateQuote(quote: QuoteEntity) { dao.updateQuote(quote); outbox?.enqueue("quotes", quote.id, SyncOperationType.UPDATE, quote.syncPayload(), quote.clientId ?: quote.jobId) }
    suspend fun deleteQuote(quote: QuoteEntity) { dao.deleteQuote(quote); outbox?.enqueue("quotes", quote.id, SyncOperationType.DELETE) }
    suspend fun getQuoteByIdOnce(id: String): QuoteEntity? = dao.getQuoteByIdOnce(id)
    fun observeDraftQuoteCount(): Flow<Int> = dao.observeQuoteCountByStatus(QuoteStatus.DRAFT)
}

class InvoiceRepository(private val dao: InvoiceDao, private val outbox: SyncOutbox? = null) {
    fun observeInvoices(): Flow<List<InvoiceEntity>> = dao.observeInvoices()
    fun observeInvoiceById(id: String): Flow<InvoiceEntity?> = dao.observeInvoiceById(id)
    fun observeInvoicesByClient(clientId: String): Flow<List<InvoiceEntity>> = dao.observeInvoicesByClient(clientId)
    fun observeInvoicesByJob(jobId: String): Flow<List<InvoiceEntity>> = dao.observeInvoicesByJob(jobId)
    fun observeInvoicesByStatus(status: String): Flow<List<InvoiceEntity>> = dao.observeInvoicesByStatus(status)
    fun searchInvoices(query: String): Flow<List<InvoiceEntity>> = dao.searchInvoices(query)
    fun observeUnpaidInvoices(): Flow<List<InvoiceEntity>> = dao.observeUnpaidInvoices()
    fun observeOverdueInvoices(now: Long): Flow<List<InvoiceEntity>> = dao.observeOverdueInvoices(now)
    suspend fun insertInvoice(invoice: InvoiceEntity) { dao.insertInvoice(invoice); outbox?.enqueue("invoices", invoice.id, SyncOperationType.CREATE, invoice.syncPayload(), invoice.clientId ?: invoice.jobId ?: invoice.quoteId) }
    suspend fun updateInvoice(invoice: InvoiceEntity) { dao.updateInvoice(invoice); outbox?.enqueue("invoices", invoice.id, SyncOperationType.UPDATE, invoice.syncPayload(), invoice.clientId ?: invoice.jobId ?: invoice.quoteId) }
    suspend fun deleteInvoice(invoice: InvoiceEntity) { dao.deleteInvoice(invoice); outbox?.enqueue("invoices", invoice.id, SyncOperationType.DELETE) }
    suspend fun getInvoiceByIdOnce(id: String): InvoiceEntity? = dao.getInvoiceByIdOnce(id)
    suspend fun getInvoiceBySourceJobIdOnce(jobId: String): InvoiceEntity? = dao.getInvoiceBySourceJobIdOnce(jobId)
    suspend fun getInvoiceBySourceQuoteIdOnce(quoteId: String): InvoiceEntity? = dao.getInvoiceBySourceQuoteIdOnce(quoteId)
    fun observeUnpaidInvoiceCount(): Flow<Int> = dao.observeUnpaidInvoiceCount()
}

class LineItemRepository(private val dao: LineItemDao, private val outbox: SyncOutbox? = null) {
    fun observeLineItems(parentId: String, parentType: String): Flow<List<LineItemEntity>> = dao.observeLineItems(parentId, parentType)
    suspend fun insertLineItem(item: LineItemEntity) { dao.insertLineItem(item); outbox?.enqueue("line_items", item.id, SyncOperationType.CREATE, item.syncPayload(), item.parentId) }
    suspend fun insertLineItems(items: List<LineItemEntity>) { dao.insertLineItems(items); items.forEach { outbox?.enqueue("line_items", it.id, SyncOperationType.CREATE, it.syncPayload(), it.parentId) } }
    suspend fun updateLineItem(item: LineItemEntity) { dao.updateLineItem(item); outbox?.enqueue("line_items", item.id, SyncOperationType.UPDATE, item.syncPayload(), item.parentId) }
    suspend fun deleteLineItem(item: LineItemEntity) { dao.deleteLineItem(item); outbox?.enqueue("line_items", item.id, SyncOperationType.DELETE) }
    suspend fun deleteLineItemsForParent(parentId: String, parentType: String) = dao.deleteLineItemsForParent(parentId, parentType)
}

class JobPhotoRepository(private val dao: JobPhotoDao, private val outbox: SyncOutbox? = null) {
    fun observePhotosForJob(jobId: String): Flow<List<JobPhotoEntity>> = dao.observePhotosForJob(jobId)
    fun observeAllPhotos(): Flow<List<JobPhotoEntity>> = dao.observeAllPhotos()
    suspend fun insertPhoto(photo: JobPhotoEntity) { dao.insertPhoto(photo); outbox?.enqueue("job_photos", photo.id, SyncOperationType.ATTACHMENT_UPLOAD, photo.syncPayload(), photo.jobId) }
    suspend fun updatePhoto(photo: JobPhotoEntity) { dao.updatePhoto(photo); outbox?.enqueue("job_photos", photo.id, SyncOperationType.ATTACHMENT_UPLOAD, photo.syncPayload(), photo.jobId) }
    suspend fun deletePhoto(photo: JobPhotoEntity) { dao.deletePhoto(photo); outbox?.enqueue("job_photos", photo.id, SyncOperationType.ATTACHMENT_DELETE) }
    suspend fun getPhotoByIdOnce(photoId: String): JobPhotoEntity? = dao.getPhotoByIdOnce(photoId)
}

class SignatureRepository(private val dao: SignatureDao, private val outbox: SyncOutbox? = null) {
    fun observeSignaturesForJob(jobId: String): Flow<List<SignatureEntity>> = dao.observeSignaturesForJob(jobId)
    fun observeSignaturesForInvoice(invoiceId: String): Flow<List<SignatureEntity>> = dao.observeSignaturesForInvoice(invoiceId)
    fun observeAllSignatures(): Flow<List<SignatureEntity>> = dao.observeAllSignatures()
    suspend fun insertSignature(signature: SignatureEntity) { dao.insertSignature(signature); outbox?.enqueue("signatures", signature.id, SyncOperationType.ATTACHMENT_UPLOAD, signature.syncPayload(), signature.jobId ?: signature.invoiceId) }
    suspend fun updateSignature(signature: SignatureEntity) { dao.updateSignature(signature); outbox?.enqueue("signatures", signature.id, SyncOperationType.ATTACHMENT_UPLOAD, signature.syncPayload(), signature.jobId ?: signature.invoiceId) }
    suspend fun deleteSignature(signature: SignatureEntity) { dao.deleteSignature(signature); outbox?.enqueue("signatures", signature.id, SyncOperationType.ATTACHMENT_DELETE) }
    suspend fun getSignatureByIdOnce(signatureId: String): SignatureEntity? = dao.getSignatureByIdOnce(signatureId)
    fun observeSignaturesThisMonth(start: Long, end: Long): Flow<Int> = dao.observeSignaturesThisMonth(start, end)
    suspend fun getAllSignaturesOnce(): List<SignatureEntity> = dao.getAllSignaturesOnce()
}

class JobChecklistRepository(private val dao: JobChecklistDao) {
    fun observeForJob(jobId: String) = dao.observeForJob(jobId)
    suspend fun insertAll(items: List<JobChecklistItemEntity>) = dao.insertAll(items)
    suspend fun insert(item: JobChecklistItemEntity) = dao.insert(item)
    suspend fun update(item: JobChecklistItemEntity) = dao.update(item)
    suspend fun delete(item: JobChecklistItemEntity) = dao.delete(item)
    suspend fun deleteForJob(jobId: String) = dao.deleteForJob(jobId)
}

class JobPhotoRequirementRepository(private val dao: JobPhotoRequirementDao) {
    fun observeForJob(jobId: String) = dao.observeForJob(jobId)
    suspend fun insertAll(items: List<JobPhotoRequirementEntity>) = dao.insertAll(items)
    suspend fun insert(item: JobPhotoRequirementEntity) = dao.insert(item)
    suspend fun update(item: JobPhotoRequirementEntity) = dao.update(item)
    suspend fun delete(item: JobPhotoRequirementEntity) = dao.delete(item)
    suspend fun deleteForJob(jobId: String) = dao.deleteForJob(jobId)
}

class CommonLineItemTemplateRepository(private val dao: CommonLineItemTemplateDao) {
    fun observeForBusinessType(businessType: String) = dao.observeForBusinessType(businessType)
    suspend fun save(item: CommonLineItemTemplateEntity) = dao.upsert(item)
    suspend fun delete(item: CommonLineItemTemplateEntity) = dao.delete(item)
}
