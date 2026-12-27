package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GenjuOfTheFalls = card("Genju of the Falls") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant Island\n" +
        "{2}: Enchanted Island becomes a 3/2 blue Spirit creature with flying until end of turn. It's still a land.\n" +
        "When enchanted Island is put into a graveyard, you may return this card from your graveyard to your hand."

    auraTarget = TargetObject(filter = TargetFilter.Land.withSubtype("Island"))

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.EnchantedPermanent,
            power = 3,
            toughness = 2,
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.FLYING),
            colors = setOf("BLUE"),
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "35"
        artist = "Glen Angus"
        imageUri = "https://cards.scryfall.io/normal/front/f/7/f776f97c-bd9c-4c7b-be1c-93802ce6ff6a.jpg?1783944208"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2009-10-01", "Activating the ability that turns it into a creature while it's already a creature will override any effects that set its power and/or toughness to a specific number. However, any effect that raises or lowers power and/or toughness (such as the effect created by Giant Growth, Glorious Anthem, or a +1/+1 counter) will continue to apply.")
    }
}
