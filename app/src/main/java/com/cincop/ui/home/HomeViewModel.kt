package com.cincop.ui.home
import androidx.lifecycle.ViewModel; import androidx.lifecycle.viewModelScope
import com.cincop.data.Property; import com.cincop.repo.Repo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*; import javax.inject.Inject
import java.time.YearMonth; import java.time.LocalDate; import kotlinx.coroutines.launch
data class HomeItem(val property:Property, val monthStatus:String, val arrears: List<YearMonth>)
@HiltViewModel
class HomeViewModel @Inject constructor(private val repo: Repo): ViewModel(){
  val ui: StateFlow<List<HomeItem>> = repo.properties.flatMapLatest { list -> flow {
    val ym = YearMonth.now()
    val items = list.map { p ->
      val pending = repo.monthlyPending(p.id, ym)
      HomeItem(p, if(pending<=0.0001) "Pagado" else "Impago/Pendiente", (1..11).map{ ym.minusMonths(it.toLong()) }.filter{ repo.monthlyPending(p.id, it) > 0.0001 })
    }
    emit(items)
  } }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
  fun addDemo() = viewModelScope.launch { repo.addProperty("Piso demo", 650.0) }
  fun pay(pid:Long, ym:YearMonth, amount:Double, date:LocalDate) = viewModelScope.launch { repo.addPayment(pid, ym, amount, date) }
}