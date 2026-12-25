package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TransmogrifyingLicid = card("Transmogrifying Licid") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Licid"
    power = 2
    toughness = 2
    oracleText = "{1}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant creature. " +
        "Attach it to target creature. You may pay {1} to end this effect.\n" +
        "Enchanted creature gets +1/+1 and is an artifact in addition to its other types."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{1}")
        )
    }

    staticAbility {
        ability = ModifyStats(1, 1)
    }

    staticAbility {
        ability = GrantCardType("ARTIFACT", GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Jim Nelson"
        imageUri = "https://cards.scryfall.io/normal/front/1/a/1a115563-81da-42f6-95c4-22ae7bb51a0f.jpg?1783946497"
        ruling("2013-09-20", "When the activated ability resolves, Transmogrifying Licid becomes an Aura enchantment and ceases to be either a creature or an artifact. Since it is no longer a creature, it also loses the creature type Licid. When the effect is ended, it goes back to being an artifact creature with the creature type Licid and ceases to be an Aura enchantment.")
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
        ruling("2008-04-01", "The enchanted creature gains the artifact type in addition to any other card types it may already have.")
        ruling("2004-10-04", "If the permanent it is on was only a creature due to an effect, when that effect ends, the Licid will find itself enchanting something illegal and be put into the graveyard.")
    }
}
