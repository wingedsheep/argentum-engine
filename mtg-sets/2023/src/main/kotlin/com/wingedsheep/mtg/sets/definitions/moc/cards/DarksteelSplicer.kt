package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DarksteelSplicer = card("Darksteel Splicer") {
    manaCost = "{6}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Phyrexian Artificer"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature or another nontoken Phyrexian you control enters, create X 3/3 colorless " +
        "Phyrexian Golem artifact creature tokens, where X is the number of opponents you have.\n" +
        "Golems you control have indestructible."

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.another(GameObjectFilter.Permanent.youControl().withSubtype("Phyrexian").nontoken()).enters())
        effect = Effects.CreateToken(
            power = 3, toughness = 3, count = DynamicAmounts.playerCount(),
            creatureTypes = setOf("Phyrexian", "Golem"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/a/7/a760c72c-2883-492e-8d38-548825efdd00.jpg?1783916641"
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter(GameObjectFilter.Permanent.youControl().withSubtype("Golem")))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "13"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/2/a/2a4f3d89-86dc-45df-9593-d8a7c336ebac.jpg?1783917292"
        ruling("2023-04-14", "Because damage remains marked on a creature until the damage is removed as the turn ends, nonlethal damage dealt to a Golem you control may become lethal if Darksteel Splicer leaves the battlefield during that turn.")
    }
}
