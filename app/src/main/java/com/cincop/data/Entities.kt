package com.cincop.data
import androidx.room.Entity; import androidx.room.PrimaryKey
@Entity(tableName="properties") data class Property(@PrimaryKey(autoGenerate=true) val id:Long=0, val title:String, val price:Double)
@Entity(tableName="leases") data class Lease(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val startEpochDay:Long, val monthlyRent:Double)
@Entity(tableName="payments") data class Payment(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val year:Int, val month:Int, val dateEpochDay:Long, val amount:Double)
@Entity(tableName="rent_changes") data class RentChange(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val year:Int, val month:Int, val newRent:Double)
@Entity(tableName="events") data class Event(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val year:Int, val month:Int, val dateEpochDay:Long?, val type:String, val amount:Double?, val note:String?, val refType:String?, val refId:Long?)
@Entity(tableName="tasks") data class Task(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val title:String, val epochMillis:Long, val repeatRule:String="NONE", val done:Boolean=false)
@Entity(tableName="expenses") data class Expense(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val dateEpochDay:Long, val amount:Double, val category:String, val note:String?)
@Entity(tableName="inventory") data class InventoryItem(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val name:String, val condition:String, val note:String?, val purchaseExpenseId:Long?)
@Entity(tableName="contacts") data class Contact(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val type:String, val name:String, val phone:String?, val dni:String?, val email:String?, val photoPath:String?)
@Entity(tableName="tenants") data class Tenant(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val name:String, val dni:String?, val phone:String?, val startEpochDay:Long, val endEpochDay:Long?)
@Entity(tableName="documents") data class Document(@PrimaryKey(autoGenerate=true) val id:Long=0, val propertyId:Long, val type:String, val title:String, val fileUri:String, val dateEpochDay:Long, val relatedEntityType:String?, val relatedEntityId:Long?)