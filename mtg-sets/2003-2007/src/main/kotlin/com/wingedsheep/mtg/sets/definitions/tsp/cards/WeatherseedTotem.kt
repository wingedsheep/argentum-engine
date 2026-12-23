package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Weatherseed Totem
 * {3}
 * Artifact
 * {T}: Add {G}.
 * {2}{G}{G}{G}: This artifact becomes a 5/3 green Treefolk artifact creature with trample until
 * end of turn.
 * When this artifact is put into a graveyard from the battlefield, if it was a creature, return
 * this card to its owner's hand.
 *
 * "If it was a creature" is [Conditions.TriggeringEntityWas], which reads the last-known type line;
 * the card in the graveyard is a plain artifact again.
 */
val WeatherseedTotem = card("Weatherseed Totem") {
    manaCost = "{3}"
    colorIdentity = "G"
    typeLine = "Artifact"
    oracleText = "{T}: Add {G}.\n" +
        "{2}{G}{G}{G}: This artifact becomes a 5/3 green Treefolk artifact creature with trample until end of turn.\n" +
        "When this artifact is put into a graveyard from the battlefield, if it was a creature, return this card to its owner's hand."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}{G}{G}")
        effect = Effects.BecomeCreature(
            power = 5,
            toughness = 3,
            keywords = setOf(Keyword.TRAMPLE),
            creatureTypes = setOf("Treefolk"),
            addTypes = setOf("ARTIFACT"),
            colors = setOf(Color.GREEN.name),
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        interveningIf = Conditions.TriggeringEntityWas(GameObjectFilter.Creature)
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "268"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/3275df49-c3f1-4310-87dd-25e3e0ee7fca.jpg?1783943195"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2006-09-25", "Weatherseed Totem will be returned to its owner's hand if it was a creature at the time it was put into a graveyard from the battlefield.")
    }
}
