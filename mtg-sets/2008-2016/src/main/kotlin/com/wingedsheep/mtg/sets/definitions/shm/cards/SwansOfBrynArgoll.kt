package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Swans of Bryn Argoll
 * {2}{W/U}{W/U}
 * Creature — Bird Spirit
 * 4/3
 * Flying
 * If a source would deal damage to this creature, prevent that damage. The source's controller
 * draws cards equal to the damage prevented this way.
 *
 * A continuous [PreventDamage] whose rest ([PreventDamage.onPrevented]) names the prevented damage's
 * source: [EffectTarget.ControllerOfDamageSource] is that source's controller as the damage was
 * prevented, so the Swans' own controller draws when they damage it themselves. Damage that can't be
 * prevented is dealt normally and draws nothing (0 prevented).
 */
val SwansOfBrynArgoll = card("Swans of Bryn Argoll") {
    manaCost = "{2}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Creature — Bird Spirit"
    power = 4
    toughness = 3
    oracleText = "Flying\nIf a source would deal damage to this creature, prevent that damage. " +
        "The source's controller draws cards equal to the damage prevented this way."

    keywords(Keyword.FLYING)

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.Self),
            onPrevented = Effects.DrawCards(DynamicAmounts.preventedDamage(), EffectTarget.ControllerOfDamageSource)
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Eric Fortune"
        flavorText = "Any being that harms them quickly learns its lesson."
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cdf78b7-3c32-422a-a73f-d198e6f06290.jpg?1783942735"
    }
}
