package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The value each participant commits privately before all choices are revealed together.
 * Numeric choices generalize the former SecretBidEffect. Collection choices share its private
 * commitment/reveal interaction; SelectFromCollectionEffect alone selects for one chooser and
 * neither aggregates ballots nor keeps earlier participants' choices secret.
 */
@Serializable
sealed interface SecretChoice : TextReplaceable<SecretChoice> {
    /**
     * A bounded integer choice. Highest/lowest/tied branches run per qualifying participant with
     * controller = that participant and X = their number. [outcomeMinValue] limits the values
     * included in ranking, retaining the old bid behavior of excluding zero by default.
     * [tiedEffect] runs for every ranked participant iff all ranked values are equal.
     * Matched/unmatched branches compare ALL participants' numbers, including unranked values,
     * and run once in the original effect context. Empty participant groups run neither branch.
     */
    @SerialName("SecretNumberChoice")
    @Serializable
    data class Number(
        val minValue: Int = 0,
        val maxValue: DynamicAmount = DynamicAmount.Fixed(99),
        val outcomeMinValue: Int = 1,
        val highestEffect: Effect? = null,
        val lowestEffect: Effect? = null,
        val tiedEffect: Effect? = null,
        val matchedEffect: Effect? = null,
        val unmatchedEffect: Effect? = null,
        val aboveLowestEffect: Effect? = null,
        /** Controller chooses an unused number, another participant guesses it; X is the guess. */
        val guessUnusedNumber: Boolean = false,
        /** Capture all tied high bidders so the controller can choose one after the reveal. */
        val storeHighestPlayers: String? = null,
        /** Applies to every ranked chooser before any highest or lowest result, with X set to their number. */
        val eachEffect: Effect? = null,
    ) : SecretChoice {
        override fun applyTextReplacement(replacer: TextReplacer): SecretChoice {
            val newMaxValue = maxValue.applyTextReplacement(replacer)
            val newEachEffect = eachEffect?.applyTextReplacement(replacer)
            val newHighestEffect = highestEffect?.applyTextReplacement(replacer)
            val newLowestEffect = lowestEffect?.applyTextReplacement(replacer)
            val newTiedEffect = tiedEffect?.applyTextReplacement(replacer)
            val newMatchedEffect = matchedEffect?.applyTextReplacement(replacer)
            val newUnmatchedEffect = unmatchedEffect?.applyTextReplacement(replacer)
            val newAboveLowestEffect = aboveLowestEffect?.applyTextReplacement(replacer)
            return if (newMaxValue !== maxValue || newEachEffect !== eachEffect || newHighestEffect !== highestEffect ||
                newLowestEffect !== lowestEffect || newTiedEffect !== tiedEffect ||
                newMatchedEffect !== matchedEffect || newUnmatchedEffect !== unmatchedEffect ||
                newAboveLowestEffect !== aboveLowestEffect)
                copy(maxValue = newMaxValue, eachEffect = newEachEffect, highestEffect = newHighestEffect, lowestEffect = newLowestEffect,
                    tiedEffect = newTiedEffect, matchedEffect = newMatchedEffect,
                    unmatchedEffect = newUnmatchedEffect, aboveLowestEffect = newAboveLowestEffect) else this
        }
    }

    /**
     * Each participant chooses one entity from [from], or abstains when [optional] is true.
     * [storeChosen] receives the outcome: each distinct entity with the greatest positive ballot
     * count, including every tied winner, or with [onePerControlGroup] every distinct entity chosen.
     * It is empty when everyone abstains or the pool is empty.
     * This is a choice, not targeting. The outer follow-up consumes the resulting collection
     * under the original context, permitting simultaneous movement of all winning entities.
     */
    @SerialName("SecretEntityChoice")
    @Serializable
    data class Entity(
        val from: String,
        val optional: Boolean = true,
        @SerialName("storeMostChosen")
        val storeChosen: String,
        /** Each participant chooses one they control and one they don't, and nothing is tallied (Call to the Void). */
        val onePerControlGroup: Boolean = false,
    ) : SecretChoice

    /**
     * Each participant chooses one of [choices], words the card connects to different outcomes
     * ("each opponent secretly chooses silence or snitch", Prisoner's Dilemma). [storeChoosers] maps
     * a pipeline collection name to the word whose choosers it holds after the reveal; a word nobody
     * chose leaves its collection empty. This is a choice, not a vote (CR 701.38): voting abilities
     * don't trigger and nobody gets an additional one, so [VoteEffect] can't express it.
     */
    @SerialName("SecretWordChoice")
    @Serializable
    data class Word(
        val choices: List<String>,
        val storeChoosers: Map<String, String> = emptyMap(),
    ) : SecretChoice {
        init {
            require(choices.size >= 2 && choices.none { it.isBlank() } && choices.toSet().size == choices.size) {
                "Choose between at least two distinct words"
            }
            require(storeChoosers.values.all { it in choices }) { "Choosers must be stored for one of the choices" }
        }
    }
}

/**
 * Collect private choices in APNAP order, reveal them simultaneously, then execute outcomes.
 * Replaces SecretBidEffect rather than introducing a parallel private-choice interaction.
 * ChooseNumberThenEffect selects a single public number and cannot compare private commitments;
 * SelectFromCollectionEffect selects for one player and cannot tally multiple secret ballots.
 * Participant references are unioned, deduplicated, and ordered by APNAP; all branches and [then]
 * retain the original targets, stored collections, and object references.
 */
@SerialName("SecretChoice")
@Serializable
data class SecretChoiceEffect(
    val participants: List<Player> = listOf(Player.Each),
    val choice: SecretChoice,
    val then: Effect? = null,
) : Effect {
    override val description: String = buildString {
        val players = participants.joinToString(" and ") { it.description }
        when (val spec = choice) {
            is SecretChoice.Number -> {
                append("$players secretly choose a number. Then those numbers are revealed.")
                spec.eachEffect?.let { append(" Each player ${it.description}.") }
                spec.highestEffect?.let { append(" Each player with the highest number ${it.description}.") }
                spec.lowestEffect?.let { append(" Each player with the lowest number ${it.description}.") }
                spec.tiedEffect?.let { append(" If there is a tie, each tied player ${it.description}.") }
                spec.matchedEffect?.let { append(" If the numbers match, ${it.description}.") }
                spec.unmatchedEffect?.let { append(" Otherwise, ${it.description}.") }
                spec.aboveLowestEffect?.let { append(" Each player above the lowest number ${it.description}.") }
            }
            is SecretChoice.Entity -> {
                val count = if (spec.optional) "up to one" else "one"
                if (spec.onePerControlGroup) {
                    append("$players secretly choose an object they control and one they don't control. Then reveal those choices.")
                } else append("$players secretly choose $count object. Then those choices are revealed.")
            }
            is SecretChoice.Word -> {
                val words = if (spec.choices.size == 2) spec.choices.joinToString(" or ")
                else spec.choices.dropLast(1).joinToString(", ") + ", or " + spec.choices.last()
                append("$players secretly choose $words. Then those choices are revealed.")
            }
        }
        then?.let { append(" ${it.description}") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newChoice = choice.applyTextReplacement(replacer)
        val newThen = then?.applyTextReplacement(replacer)
        return if (newChoice !== choice || newThen !== then) copy(choice = newChoice, then = newThen) else this
    }
}
