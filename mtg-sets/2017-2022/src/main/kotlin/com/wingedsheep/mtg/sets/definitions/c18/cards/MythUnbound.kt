package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val MythUnbound = card("Myth Unbound") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Your commander costs {1} less to cast for each time it's been cast from the command zone this game.\n" +
        "Whenever your commander is put into the command zone from anywhere, draw a card."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            modification = CostModification.ReduceGenericBy(CostReductionSource.CommanderSpellCasts),
        )
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Any.commander().ownedByYou()).changesZone(to = Zone.COMMAND)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Alexander Forssberg"
        flavorText = "There are precious few names that echo throughout the Multiverse."
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b88ca71b-de1f-497c-b094-8fe954cf8223.jpg?1783934333"
        ruling("2018-07-13", "Myth Unbound’s cost reduction applies after you apply the commander tax. In effect, this reduces the commander tax to {1}.")
        ruling("2018-07-13", "Myth Unbound’s cost reduction applies even if you’re casting your commander from a zone other than the command zone.")
        ruling("2018-07-13", "If Myth Unbound leaves the battlefield at the same time as your commander is put into the command zone, its last ability won’t trigger.")
        ruling("2018-12-07", "If another player is somehow able to cast your commander, Myth Unbound’s first ability applies to that player’s spell.")
    }
}
