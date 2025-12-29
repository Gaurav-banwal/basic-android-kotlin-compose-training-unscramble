package com.example.unscramble.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.MAX_NO_OF_WORDS
import com.example.unscramble.data.SCORE_INCREASE
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel: ViewModel() {

    // Game UI state
    private val _uiState = MutableStateFlow(GameUiState())
    //The asStateFlow() makes this mutable state flow a read-only state flow.
    val uiState:StateFlow<GameUiState> = _uiState.asStateFlow()

      // currentWord of the type String to save the current scrambled word.
    private lateinit var currentWord: String

    //account for used words
    // Set of words used in the game
    private var usedWords: MutableSet<String> = mutableSetOf()

    var userGuess by mutableStateOf("")
        private set

    private fun pickRandomWordAndShuffle(): String {
        // Continue picking up a new random word until you get one that hasn't been used before
        currentWord = allWords.random()
        if (usedWords.contains(currentWord)) {
            return pickRandomWordAndShuffle()
        } else {
            usedWords.add(currentWord)
            return shuffleCurrentWord(currentWord)
        }
    }

    private fun shuffleCurrentWord(word: kotlin.String): kotlin.String {
        val temparray = word.toCharArray()

        temparray.shuffle()
          while (String(temparray).equals(word)){
              temparray.shuffle()
          }
        return String(temparray)
    }

    fun resetGame() {
        usedWords.clear()
        _uiState.value = GameUiState(currentScrambledWord = pickRandomWordAndShuffle())
    }

    fun updateUserGuess(guessedWord: String){
        userGuess = guessedWord
    }

    fun checkUserGuess(){

        if(userGuess.equals(currentWord,ignoreCase = true))
        {
            // User's guess is correct, increase the score
            //not updated yet just stored new score in updatedScore
            val updatedScore = _uiState.value.score.plus(SCORE_INCREASE)
            updateScore(updatedScore)
        }
        else{
            _uiState.update {
                currentState -> currentState.copy(isGuessedWordWrong = true)
            }
        }

        //Reset user guess to blank
        updateUserGuess("")

    }
    private fun updateScore(updatedScore: Int){

        if(usedWords.size>= MAX_NO_OF_WORDS ){
             _uiState.update { currentState->
                 currentState.copy(
                     isGameOver = true,
                     score = updatedScore,
                     isGuessedWordWrong = false
                 )
             }
        }
        else {
            _uiState.update { currentState ->
                currentState.copy(
                    isGuessedWordWrong = false,
                    currentScrambledWord = pickRandomWordAndShuffle(),
                    score = updatedScore,
                    currentWordCount = currentState.currentWordCount.inc()
                )
            }
        }

    }
    //in case of user skip the word
    fun skipWord() {
        updateScore(_uiState.value.score)
        // Reset user guess
        updateUserGuess("")
    }
    fun currword(): String{
        return currentWord
    }


    //the work of init is to
    init {
        resetGame()
    }


    }
