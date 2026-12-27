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

val GenjuOfTheCedars = card("Genju of the Cedars") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant Forest\n" +
        "{2}: Enchanted Forest becomes a 4/4 green Spirit creature until end of turn. It's still a land.\n" +
        "When enchanted Forest is put into a graveyard, you may return this card from your graveyard to your hand."

    auraTarget = TargetObject(filter = TargetFilter.Land.withSubtype("Forest"))

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.EnchantedPermanent,
            power = 4,
            toughness = 4,
            creatureTypes = setOf("Spirit"),
            colors = setOf("GREEN"),
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "126"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d621b82-c863-437b-b42c-31a0872be6d4.jpg?1783944184"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2009-10-01", "Activating the ability that turns it into a creature while it's already a creature will override any effects that set its power and/or toughness to a specific number. However, any effect that raises or lowers power and/or toughness (such as the effect created by Giant Growth, Glorious Anthem, or a +1/+1 counter) will continue to apply.")
    }
}
