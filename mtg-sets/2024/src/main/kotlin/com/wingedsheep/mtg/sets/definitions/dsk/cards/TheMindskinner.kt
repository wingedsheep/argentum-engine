package com.wingedsheep.mtg.sets.definitions.dsk.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * The Mindskinner (DSK 66)
 * {U}{U}{U}
 * Legendary Enchantment Creature — Nightmare
 * 10/1
 *
 * The Mindskinner can't be blocked.
 * If a source you control would deal damage to an opponent, prevent that damage and each opponent
 * mills that many cards.
 *
 * The second ability is a prevention effect ([PreventDamage]) whose rest mills: it covers both
 * combat damage from the unblockable 10/1 and noncombat damage from any other source you control.
 * Each opponent mills "that many" — the damage itself ([DynamicAmounts.wouldBeDamage]), so damage
 * that can't be prevented is still dealt and still mills that many (ruling).
 */
val TheMindskinner = card("The Mindskinner") {
    manaCost = "{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Enchantment Creature — Nightmare"
    power = 10
    toughness = 1
    oracleText = "The Mindskinner can't be blocked.\n" +
        "If a source you control would deal damage to an opponent, prevent that damage and each " +
        "opponent mills that many cards."

    flags(AbilityFlag.CANT_BE_BLOCKED)

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Opponent,
                source = GameObjectFilter.Any.youControl(),
            ),
            onPrevented = Patterns.Library.mill(
                DynamicAmounts.wouldBeDamage(), EffectTarget.PlayerRef(Player.EachOpponent)
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "66"
        artist = "Abz J Harding"
        flavorText = "It slices away the most precious memories first, then the mundane, until all that remains is blank, formless fear."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7f1bb4c5-99be-46cc-ad54-7affb5f0144c.jpg?1726286101"
    }
}
