package com.cincop.repo
import android.content.Context
import com.cincop.data.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class Repo @Inject constructor(private val db: AppDb, @ApplicationContext private val ctx: Context){
  val properties: Flow<List<Property>> = db.propertyDao().observeAll()
  private fun range(ym:YearMonth)= ym.atDay(1).toEpochDay() to ym.atEndOfMonth().toEpochDay()
  suspend fun addProperty(title:String, price:Double): Long { val id = db.propertyDao().upsert(Property(title=title, price=price)); if (db.leaseDao().lastForProperty(id)==null) db.leaseDao().upsert(Lease(propertyId=id, startEpochDay=LocalDate.now().toEpochDay(), monthlyRent=price)); return id }
  suspend fun addPayment(pid:Long, ym:YearMonth, amount:Double, date:LocalDate){ db.paymentDao().insert(Payment(propertyId=pid, year=ym.year, month=ym.monthValue, dateEpochDay=date.toEpochDay(), amount=amount)); log(pid, ym, "PAYMENT", amount, null, null, null) }
  suspend fun monthlyPending(pid:Long, ym:YearMonth): Double { val lease = db.leaseDao().lastForProperty(pid)?:return 0.0; val paid = db.paymentDao().listForMonth(pid, ym.year, ym.monthValue).sumOf{ it.amount }; return (lease.monthlyRent - paid).coerceAtLeast(0.0) }
  suspend fun applyIPC(pid:Long, ym:YearMonth, newRent:Double, note:String?=null){ db.rentChangeDao().insert(RentChange(propertyId=pid, year=ym.year, month=ym.monthValue, newRent=newRent)); log(pid, ym, "RENT_INCREASE", newRent, note, null, null) }
  suspend fun addExpense(pid:Long, epochDay:Long, amount:Double, category:String, note:String?){ db.expenseDao().insert(Expense(propertyId=pid, dateEpochDay=epochDay, amount=amount, category=category, note=note)); val d=LocalDate.ofEpochDay(epochDay); log(pid, YearMonth.of(d.year,d.monthValue), if(category=="PURCHASE")"PURCHASE" else if(category=="REPAIR")"REPAIR" else "EXPENSE", amount, note, "Expense", null) }
  suspend fun addDocument(pid:Long, type:String, title:String, uri:String, epochDay:Long, rType:String?, rId:Long?){ db.documentDao().insert(Document(propertyId=pid, type=type, title=title, fileUri=uri, dateEpochDay=epochDay, relatedEntityType=rType, relatedEntityId=rId)); val d=LocalDate.ofEpochDay(epochDay); log(pid, YearMonth.of(d.year,d.monthValue), "DOCUMENT_ADDED", null, title, "Document", null) }
  fun yearEvents(pid:Long, year:Int) = db.eventDao().observeYear(pid, year)
  suspend fun monthFlags(pid:Long, ym:YearMonth) = db.eventDao().observeMonth(pid, ym.year, ym.monthValue).first().map{ it.type }.toSet()
  private suspend fun log(pid:Long, ym:YearMonth, type:String, amount:Double?, note:String?, refType:String?, refId:Long?){ db.eventDao().insert(Event(propertyId=pid, year=ym.year, month=ym.monthValue, dateEpochDay=LocalDate.now().toEpochDay(), type=type, amount=amount, note=note, refType=refType, refId=refId)) }
}