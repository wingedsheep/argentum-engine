package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Sparkspitter
 * {2}{R}
 * Creature — Elemental Spellshaper
 * 1/3
 * {R}, {T}, Discard a card: Create a 3/1 red Elemental creature token named Spark Elemental. It has
 * trample, haste, and "At the beginning of the end step, sacrifice this token."
 *
 * The Cloudseeder spellshaper shape. The end-step sacrifice is an ability the *token* has (a
 * triggered ability on the token, as Kindle the Inner Flame grants its copy), not a delayed trigger
 * set up by Sparkspitter — so it fires at every end step the token sees, under whoever controls it.
 * The token copies only what the text says, not the printed Spark Elemental card, so it has no mana
 * cost. Future Sight has no token set on Scryfall; the token uses its Ultimate Masters (`tuma`) art.
 */
val Sparkspitter = card("Sparkspitter") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental Spellshaper"
    power = 1
    toughness = 3
    oracleText = "{R}, {T}, Discard a card: Create a 3/1 red Elemental creature token named Spark Elemental. " +
        "It has trample, haste, and \"At the beginning of the end step, sacrifice this token.\""

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap, Costs.DiscardCard)
        effect = Effects.CreateToken(
            power = 3,
            toughness = 1,
            colors = setOf(Color.RED),
            creatureTypes = setOf("Elemental"),
            keywords = setOf(Keyword.TRAMPLE, Keyword.HASTE),
            name = "Spark Elemental",
            triggeredAbilities = listOf(
                TriggeredAbility.create(
                    trigger = Triggers.anyPlayer.beginningOf(Step.END),
                    effect = Effects.SacrificeTarget(EffectTarget.Self),
                ),
            ),
            imageUri = "https://cards.scryfall.io/normal/front/b/1/b1270173-72fc-489a-beef-85e2d8096bd7.jpg?1783933880",
        )
        description = "{R}, {T}, Discard a card: Create a 3/1 red Elemental creature token named Spark Elemental. " +
            "It has trample, haste, and \"At the beginning of the end step, sacrifice this token.\""
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "109"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91431126-05b3-4c2e-aff7-41c2866265f6.jpg?1783943105"
    }
}
