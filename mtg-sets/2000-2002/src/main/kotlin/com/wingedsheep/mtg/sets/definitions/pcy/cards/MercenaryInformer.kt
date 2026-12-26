package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.UntargetableBy
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MercenaryInformer = card("Mercenary Informer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Rebel Mercenary"
    power = 2
    toughness = 1
    oracleText = "This creature can't be the target of black spells or abilities from black sources.\n" +
        "{2}{W}: Put target nontoken Mercenary on the bottom of its owner's library."

    staticAbility {
        ability = CantBeTargetedBy(UntargetableBy.SourcesOfColor(ProtectionScope.Color(Color.BLACK)))
    }

    activatedAbility {
        cost = Costs.Mana("{2}{W}")
        val t = target(TargetFilter.Permanent.nontoken().withSubtype("Mercenary"))
        effect = Effects.PutOnBottomOfLibrary(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Nelson DeCastro"
        flavorText = "The problem with rebels is that they so quickly reject authority."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98ee3f50-09d7-4960-8214-680a7299fa20.jpg?1783945797"
    }
}
