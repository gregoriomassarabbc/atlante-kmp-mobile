package com.gregorio.atlante.core.presentation

import kotlin.test.Test
import kotlin.test.assertEquals

class StateViewModelTest {
    @Test
    fun repeatedActionsUpdateLatestState() {
        val viewModel = CounterViewModel()

        viewModel.onAction(2)
        viewModel.onAction(3)

        assertEquals(CounterState(5), viewModel.state.value)
    }

    @Test
    fun stateUpdatesAreIsolatedBetweenInstances() {
        val first = CounterViewModel()
        val second = CounterViewModel()

        first.onAction(4)
        second.onAction(1)

        assertEquals(CounterState(4), first.state.value)
        assertEquals(CounterState(1), second.state.value)
    }

    private data class CounterState(val count: Int = 0)

    private class CounterViewModel : StateViewModel<CounterState, Int>(CounterState()) {
        override fun onAction(action: Int) {
            updateState { it.copy(count = it.count + action) }
        }
    }
}
