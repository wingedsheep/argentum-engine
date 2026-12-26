package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SetonsDesire = card("Seton's Desire") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, all creatures able to " +
        "block enchanted creature do so."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2)
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = MustBeBlocked(quota = BlockerQuota.EVERY, filter = GroupFilter.attachedCreature()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "268"
        artist = "Ciruelo"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70d05b6a-5c7e-4e08-88d3-98f2b5b054bc.jpg?1783945212"
        ruling("2022-12-08", "If a creature the defending player controls can't block the enchanted creature for any reason (such as being tapped), then it doesn't block that creature. If there's a cost associated with having a creature block the enchanted creature, the defending player isn't forced to pay that cost, so it doesn't have to block in that case either.")
    }
}
