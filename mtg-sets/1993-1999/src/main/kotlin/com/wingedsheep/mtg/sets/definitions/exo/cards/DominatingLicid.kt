package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val DominatingLicid = card("Dominating Licid") {
    manaCost = "{1}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Licid"
    power = 1
    toughness = 1
    oracleText = "{1}{U}{U}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant " +
        "creature. Attach it to target creature. You may pay {U} to end this effect.\n" +
        "You control enchanted creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{1}{U}{U}")
        )
    }

    staticAbility {
        ability = ControlEnchantedPermanent
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "30"
        artist = "Heather Hudson"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3e03323-43e8-4ddc-a874-211a97fd7648.jpg?1783946526"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
        ruling("2004-10-04", "It becomes an Enchantment - Aura and stops being all other permanent types.")
    }
}
