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
 * capacity shield: the next [amount] damage the source would deal (counted once, as the shield is
 * made), spent across instances and split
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
    val amount: DynamicAmount? = null,
    val protectedFilter: GameObjectFilter? = null,
    val scope: RedirectScope = RedirectScope.NEXT_INSTANCE,
) : Effect {
    init {
        require(amount == null || scope == RedirectScope.NEXT_INSTANCE) {
            "A capped redirection shield is used up by its amount, not its scope"
        }
        require(amount !is DynamicAmount.Fixed || amount.amount > 0) { "A capped redirection shield needs a positive amount" }
    }

    override val description: String = buildString {
        val recipient = redirectTo?.description ?: "that source's controller"
        val recipients = (protectedTarget?.description ?: "any recipient") +
            (protectedFilter?.let { " and/or ${it.pluralPermanentDescription}" } ?: "")
        val window = if (duration == Duration.EndOfTurn) "this turn" else duration.description
        if (scope == RedirectScope.CONTINUOUS) {
            append("All damage that would be dealt $window to $recipients by a source of your choice ")
            append("is dealt to $recipient instead")
        } else if (amount == null) {
            append("The next time a source of your choice would deal damage to $recipients ${duration.description}, ")
            append("that source deals that damage to $recipient instead")
        } else {
            append("The next ${amount.description} damage that a source of your choice would deal to $recipients ")
            append(window)
            append(" is dealt to $recipient instead")
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount?.applyTextReplacement(replacer)
        val newProtectedFilter = protectedFilter?.applyTextReplacement(replacer)
        return if (newAmount === amount && newProtectedFilter === protectedFilter) this
        else copy(amount = newAmount, protectedFilter = newProtectedFilter)
    }

    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        val capacity = amount ?: return description
        return resolver(capacity)?.let { description.replaceFirst(capacity.description, it.toString()) } ?: description
    }
}
