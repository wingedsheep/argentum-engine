package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Choose a damage source on resolution and redirect damage it would deal to the protected recipient(s).
 *
 * Without [amount] the shield takes the chosen source's next damage instance to [protectedTarget]
 * (Jade Monolith, Beacon of Destiny). With [amount] it is a capacity shield: the next [amount] damage
 * the source would deal, spent across instances and split by the protected player when it deals
 * damage to several covered recipients at once (Harm's Way). [protectedFilter] adds every permanent
 * matching it — "you and/or permanents you control" is `protectedTarget = Controller` plus
 * `protectedFilter = Permanent.youControl()`, judged at damage time with the shield's controller as "you".
 */
@Serializable
@SerialName("RedirectDamageFromChosenSource")
data class RedirectDamageFromChosenSourceEffect(
    val protectedTarget: EffectTarget,
    val redirectTo: EffectTarget,
    val duration: Duration = Duration.EndOfTurn,
    val amount: Int? = null,
    val protectedFilter: GameObjectFilter? = null,
) : Effect {
    init {
        require(amount == null || amount > 0) { "A capped redirection shield needs a positive amount" }
    }

    override val description: String = buildString {
        val recipients = protectedTarget.description +
            (protectedFilter?.let { " and/or ${it.pluralPermanentDescription}" } ?: "")
        if (amount == null) {
            append("The next time a source of your choice would deal damage to $recipients ${duration.description}, ")
            append("that source deals that damage to ${redirectTo.description} instead")
        } else {
            append("The next $amount damage that a source of your choice would deal to $recipients ")
            append(if (duration == Duration.EndOfTurn) "this turn" else duration.description)
            append(" is dealt to ${redirectTo.description} instead")
        }
    }
}
