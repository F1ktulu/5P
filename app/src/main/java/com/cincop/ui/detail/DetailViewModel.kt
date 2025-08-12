package com.cincop.ui.detail
import androidx.lifecycle.ViewModel; import androidx.lifecycle.viewModelScope
import com.cincop.repo.Repo; import dagger.hilt.android.lifecycle.HiltViewModel; import javax.inject.Inject; import kotlinx.coroutines.launch; import java.time.LocalDate
@HiltViewModel
class DetailViewModel @Inject constructor(private val repo: Repo): ViewModel(){
  var currentPropertyId: Long = 0
  fun setProperty(id: Long){ currentPropertyId = id }
  fun addDocument(type:String, title:String, uri:String, date:String, relType:String?, relId:Long?){
    val epochDay = LocalDate.parse(date).toEpochDay()
    viewModelScope.launch { repo.addDocument(currentPropertyId, type, title, uri, epochDay, relType, relId) }
  }
}