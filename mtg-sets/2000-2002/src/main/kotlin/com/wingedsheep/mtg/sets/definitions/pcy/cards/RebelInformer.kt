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

val RebelInformer = card("Rebel Informer") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Mercenary Rebel"
    power = 1
    toughness = 2
    oracleText = "This creature can't be the target of white spells or abilities from white sources.\n" +
        "{3}: Put target nontoken Rebel on the bottom of its owner's library."

    staticAbility {
        ability = CantBeTargetedBy(UntargetableBy.SourcesOfColor(ProtectionScope.Color(Color.WHITE)))
    }

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.Permanent.nontoken().withSubtype("Rebel"))
        effect = Effects.PutOnBottomOfLibrary(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Scott M. Fischer"
        flavorText = "The problem with mercenaries is that if you can buy their loyalty, others can too."
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c98a71a8-291f-4d94-ada0-5f50f354cca7.jpg?1783945781"
    }
}
