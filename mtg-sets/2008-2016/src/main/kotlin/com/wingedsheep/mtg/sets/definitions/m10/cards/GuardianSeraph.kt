package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Guardian Seraph — Magic 2010 #13
 * {2}{W}{W} · Creature — Angel · 3/4 · Rare
 *
 * Flying
 * If a source an opponent controls would deal damage to you, prevent 1 of that damage.
 *
 * Same prevention shape as Protection of the Hekma, on a flying body.
 */
val GuardianSeraph = card("Guardian Seraph") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Angel"
    power = 3
    toughness = 4
    oracleText = "Flying\nIf a source an opponent controls would deal damage to you, prevent 1 of that damage."

    keywords(Keyword.FLYING)

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.fixed(1),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Any.opponentControls(),
            ),
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Paul Bonner"
        flavorText = "Her gaze prevents the petty sins and her sword punishes the rest."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a84613ce-9b59-4ef6-8c76-5b208ff9de88.jpg?1783942402"
        ruling("2009-10-01", "This ability prevents 1 damage from each source an opponent controls each time that source would deal damage to you. It prevents 1 of any damage, not just combat damage.")
        ruling("2009-10-01", "Spells and permanents have controllers, but cards that aren't on the stack or the battlefield don't. If a source without a controller (such as a cycled Jund Sojourners, for example) would deal damage to you, 1 of that damage is prevented if an opponent owns that source.")
        ruling("2009-10-01", "The effects from multiple Guardian Seraphs are cumulative.")
    }
}
