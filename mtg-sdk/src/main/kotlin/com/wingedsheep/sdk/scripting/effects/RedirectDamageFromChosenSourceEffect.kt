package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlinx.serialization.SerialName
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.Serializable

/**
 * Choose a damage source on resolution and redirect damage it would deal to the protected recipient(s).
 *
 * Without [amount], [scope] says how long the shield keeps taking the chosen source's damage to
 * [protectedTarget]: its next instance (Jade Monolith, Beacon of Destiny), or with
 * [RedirectScope.CONTINUOUS] all of it until [duration] ends (Kor Dirge). With [amount] it is a
 * capacity shield: the next [amount] damage the source would deal, spent across instances and split
 * by the protected player when it deals damage to several covered recipients at once (Harm's Way).
 * [protectedFilter] adds every permanent matching it — "you and/or permanents you control" is
 * `protectedTarget = Controller` plus `protectedFilter = Permanent.youControl()`, judged at damage
 * time with the shield's controller as "you".
 */
@Serializable
@SerialName("RedirectDamageFromChosenSource")
data class RedirectDamageFromChosenSourceEffect(
    val protectedTarget: EffectTarget?,
    val redirectTo: EffectTarget?,
    val duration: Duration = Duration.EndOfTurn,
    val amount: Int? = null,
    val protectedFilter: GameObjectFilter? = null,
    val scope: RedirectScope = RedirectScope.NEXT_INSTANCE,
    val dynamicAmount: DynamicAmount? = null,
) : Effect {
    init {
        require(amount == null || dynamicAmount == null)
        require((amount == null && dynamicAmount == null) || scope == RedirectScope.NEXT_INSTANCE) {
            "A capped redirection shield is used up by its amount, not its scope"
        }
        require(amount == null || amount > 0) { "A capped redirection shield needs a positive amount" }
    }

    override val description: String = buildString {
        val recipient = redirectTo?.description ?: "that source's controller"
        val recipients = (protectedTarget?.description ?: "any recipient") +
            (protectedFilter?.let { " and/or ${it.pluralPermanentDescription}" } ?: "")
        val window = if (duration == Duration.EndOfTurn) "this turn" else duration.description
        if (scope == RedirectScope.CONTINUOUS) {
            append("All damage that would be dealt $window to $recipients by a source of your choice ")
            append("is dealt to $recipient instead")
        } else if (amount == null && dynamicAmount == null) {
            append("The next time a source of your choice would deal damage to $recipients ${duration.description}, ")
            append("that source deals that damage to $recipient instead")
        } else {
            append("The next ${dynamicAmount?.description ?: amount} damage that a source of your choice would deal to $recipients ")
            append(window)
            append(" is dealt to $recipient instead")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newProtectedFilter = protectedFilter?.applyTextReplacement(replacer)
        return if (newProtectedFilter === protectedFilter) this else copy(protectedFilter = newProtectedFilter)
    }
}
