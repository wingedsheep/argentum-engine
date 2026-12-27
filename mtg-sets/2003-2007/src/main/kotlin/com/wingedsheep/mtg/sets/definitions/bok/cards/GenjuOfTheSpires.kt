package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GenjuOfTheSpires = card("Genju of the Spires") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant Mountain\n" +
        "{2}: Enchanted Mountain becomes a 6/1 red Spirit creature until end of turn. It's still a land.\n" +
        "When enchanted Mountain is put into a graveyard, you may return this card from your graveyard to your hand."

    auraTarget = TargetObject(filter = TargetFilter.Land.withSubtype("Mountain"))

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.EnchantedPermanent,
            power = 6,
            toughness = 1,
            creatureTypes = setOf("Spirit"),
            colors = setOf("RED"),
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "105"
        artist = "Joel Thomas"
        imageUri = "https://cards.scryfall.io/normal/front/c/4/c4302b20-d445-4ef4-a6b7-6db311aa24a2.jpg?1783944190"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
    }
}
