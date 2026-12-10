package com.Subhana6.Palhem.presentation.almanac

import androidx.lifecycle.ViewModel
import com.Subhana6.Palhem.data.sample.SampleData
import com.Subhana6.Palhem.domain.model.Seedling
import com.Subhana6.Palhem.domain.model.TraitTriple
import com.Subhana6.Palhem.domain.model.Variety
import com.Subhana6.Palhem.domain.usecase.InheritTraitsUseCase
import com.Subhana6.Palhem.domain.usecase.SolvePlotUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AlmanacUiState(
    val varieties: List<Variety> = emptyList(),
    val exampleTraits: TraitTriple? = null,
    val exampleFirstName: Int = 0,
    val exampleSecondName: Int = 0,
    val candidateCount: Int = 0
)

class AlmanacViewModel(
    inheritTraits: InheritTraitsUseCase,
    solvePlot: SolvePlotUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AlmanacUiState())
    val state: StateFlow<AlmanacUiState> = _state.asStateFlow()

    init {
        val varieties = SampleData.almanacVarieties
        val first = varieties[SampleData.almanacPair.first]
        val second = varieties[SampleData.almanacPair.second]
        val child = inheritTraits(first, second)
        val pairs = solvePlot.allPairs(varieties)
        val matching = solvePlot.matchingPairs(
            varieties,
            pairs,
            Seedling(index = 0, traits = child)
        )
        _state.value = AlmanacUiState(
            varieties = varieties,
            exampleTraits = child,
            exampleFirstName = first.nameRes,
            exampleSecondName = second.nameRes,
            candidateCount = matching.size
        )
    }
}
