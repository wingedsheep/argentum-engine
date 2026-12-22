package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val KatabaticWinds = card("Katabatic Winds") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "Creatures with flying can't attack or block, and their activated abilities with {T} in their " +
        "costs can't be activated."

    keywords(Keyword.PHASING)

    val flyers = GameObjectFilter.Creature.withKeyword(Keyword.FLYING)
    staticAbility { ability = CantAttack(GroupFilter(flyers)) }
    staticAbility { ability = CantBlock(GroupFilter(flyers)) }
    staticAbility { ability = PreventActivatedAbilities(flyers, tapSymbolOnly = true) }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Gary Gianni"
        flavorText = "Wind will win, whatever we wish."
        imageUri = "https://cards.scryfall.io/normal/front/9/7/97b34ce8-1eb2-44eb-813a-09d0308e27a0.jpg?1783946982"
        ruling("2016-06-08", "Activated abilities contain a colon. They’re generally written “[Cost]: [Effect].” Some keywords are activated abilities and will have colons in their reminder text.")
    }
}
