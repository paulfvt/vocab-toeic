package com.paulfvt.vocabtoeic.grammar.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.paulfvt.vocabtoeic.grammar.data.GrammarRepository
import com.paulfvt.vocabtoeic.grammar.domain.GrammarTopic
import com.paulfvt.vocabtoeic.navigation.GrammarTopicRoute
import com.paulfvt.vocabtoeic.review.domain.ReviewState
import com.paulfvt.vocabtoeic.review.domain.WordStatus
import com.paulfvt.vocabtoeic.session.data.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class TopicProgress(val topic: GrammarTopic, val seen: Int, val mastered: Int) {
    val total: Int get() = topic.questions.size
}

private fun GrammarTopic.progress(states: Map<String, ReviewState>): TopicProgress {
    val topicStates = questions.mapNotNull { states[it.reviewId] }
    return TopicProgress(
        this,
        seen = topicStates.size,
        mastered = topicStates.count { WordStatus.of(it) == WordStatus.MASTERED }
    )
}

data class GrammarUiState(val loading: Boolean = true, val topics: List<TopicProgress> = emptyList())

@HiltViewModel
class GrammarViewModel @Inject constructor(grammar: GrammarRepository, sessions: SessionRepository) : ViewModel() {
    val uiState: StateFlow<GrammarUiState> = sessions.observeStates().map { states ->
        GrammarUiState(loading = false, topics = grammar.topics().map { it.progress(states) })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GrammarUiState())
}

data class GrammarTopicUiState(val loading: Boolean = true, val progress: TopicProgress? = null)

@HiltViewModel
class GrammarTopicViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    grammar: GrammarRepository,
    sessions: SessionRepository
) : ViewModel() {
    val topicId: String = savedStateHandle.toRoute<GrammarTopicRoute>().topicId

    val uiState: StateFlow<GrammarTopicUiState> = sessions.observeStates().map { states ->
        GrammarTopicUiState(
            loading = false,
            progress = grammar.topics().firstOrNull { it.id == topicId }?.progress(states)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GrammarTopicUiState())
}
