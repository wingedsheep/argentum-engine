package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GenjuOfTheRealm = card("Genju of the Realm") {
    manaCost = "{W}{U}{B}{R}{G}"
    colorIdentity = "BGRUW"
    typeLine = "Legendary Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "{2}: Enchanted land becomes a legendary 8/12 Spirit creature with trample until end of turn. It's still a land.\n" +
        "When enchanted land is put into a graveyard, you may return Genju of the Realm from your graveyard to your hand."

    auraTarget = TargetObject(filter = TargetFilter.Land)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.BecomeCreature(
            target = EffectTarget.EnchantedPermanent,
            power = 8,
            toughness = 12,
            creatureTypes = setOf("Spirit"),
            keywords = setOf(Keyword.TRAMPLE),
        ) then Effects.GrantStaticAbility(
            GrantSupertype("LEGENDARY", GroupFilter.source()),
            EffectTarget.EnchantedPermanent,
            gainsAbility = false
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.May(Effects.Move(EffectTarget.Self, Zone.HAND, fromZone = Zone.GRAVEYARD))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "151"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/e/9/e9eb7b9b-5189-4d20-8dec-e9d3df63e26e.jpg?1783944179"
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn’t matter how long the permanent has been a creature.")
        ruling("2009-10-01", "Activating the ability that turns it into a creature while it’s already a creature will override any effects that set its power and/or toughness to a specific number. However, any effect that raises or lowers power and/or toughness (such as the effect created by Giant Growth, Glorious Anthem, or a +1/+1 counter) will continue to apply.")
    }
}
