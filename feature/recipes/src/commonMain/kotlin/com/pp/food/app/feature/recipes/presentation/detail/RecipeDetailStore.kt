package com.pp.food.app.feature.recipes.presentation.detail

import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.SimpleBootstrapper
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.CoroutineExecutor
import com.pp.food.app.domain.recipe.RecipeDetail
import com.pp.food.app.domain.recipe.RecipeRepository
import kotlinx.coroutines.launch

interface RecipeDetailStore :
    Store<RecipeDetailStore.Intent, RecipeDetailStore.State, Nothing> {
    sealed interface Intent {
        data object Retry : Intent
    }

    data class State(
        val recipeId: Long,
        val isLoading: Boolean = true,
        val detail: RecipeDetail? = null,
        val error: String? = null,
    )
}

class RecipeDetailStoreFactory(
    private val storeFactory: StoreFactory,
    private val recipeRepository: RecipeRepository,
) {
    fun create(recipeId: Long): RecipeDetailStore =
        object :
            RecipeDetailStore,
            Store<RecipeDetailStore.Intent, RecipeDetailStore.State, Nothing> by storeFactory.create(
                name = "RecipeDetailStore",
                initialState = RecipeDetailStore.State(recipeId = recipeId),
                bootstrapper = SimpleBootstrapper(Action.Init),
                executorFactory = { ExecutorImpl(recipeId) },
                reducer = ReducerImpl,
            ) {}

    private sealed interface Action {
        data object Init : Action
    }

    private sealed interface Msg {
        data object Loading : Msg
        data class Loaded(val detail: RecipeDetail) : Msg
        data class Failed(val message: String) : Msg
    }

    private inner class ExecutorImpl(
        private val recipeId: Long,
    ) : CoroutineExecutor<RecipeDetailStore.Intent, Action, RecipeDetailStore.State, Msg, Nothing>() {
        override fun executeAction(action: Action) {
            when (action) {
                Action.Init -> onLoad()
            }
        }

        override fun executeIntent(intent: RecipeDetailStore.Intent) {
            when (intent) {
                RecipeDetailStore.Intent.Retry -> onLoad()
            }
        }

        private fun onLoad() {
            dispatch(Msg.Loading)
            scope.launch {
                val detail = recipeRepository.getDetail(recipeId)
                if (detail == null) {
                    dispatch(Msg.Failed("Рецепт не найден"))
                } else {
                    dispatch(Msg.Loaded(detail))
                }
            }
        }
    }

    private object ReducerImpl : Reducer<RecipeDetailStore.State, Msg> {
        override fun RecipeDetailStore.State.reduce(msg: Msg): RecipeDetailStore.State =
            when (msg) {
                Msg.Loading -> copy(isLoading = true, error = null)
                is Msg.Loaded -> copy(isLoading = false, detail = msg.detail, error = null)
                is Msg.Failed -> copy(isLoading = false, detail = null, error = msg.message)
            }
    }
}
