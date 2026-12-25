package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IllustriousWanderglyph = card("Illustrious Wanderglyph") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Artifact Creature — Golem"
    power = 2
    toughness = 2
    oracleText = "Ascend (If you control ten or more permanents, you get the city's blessing for the rest of the " +
        "game.)\n" +
        "Other artifact creatures you control get +2/+2 as long as you have the city's blessing.\n" +
        "At the beginning of each upkeep, create a 1/1 colorless Gnome artifact creature token."

    keywords(Keyword.ASCEND)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter(GameObjectFilter.ArtifactCreature.youControl(), excludeSelf = true))
        condition = Conditions.YouHaveCitysBlessing
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Gnome"),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/6/d/6def709a-53b3-4520-9544-74ab6472d256.jpg?1783913604"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Erikas Perl"
        imageUri = "https://cards.scryfall.io/normal/front/3/0/30e02cc7-8ea9-468b-ba61-a1e00fefea22.jpg?1783913934"
        ruling("2023-11-10", "Once you have the city's blessing, you have it for the rest of the game, even if you lose control of some or all of your permanents. The city's blessing isn't a permanent itself and can't be removed by any effect.")
        ruling("2023-11-10", "If you cast a spell with ascend, you don't get the city's blessing until it resolves. Players may respond to that spell by trying to change whether you get the city's blessing.")
        ruling("2023-11-10", "If you control ten permanents but don't control a permanent or resolving spell with ascend, you don't get the city's blessing. For example, if you control ten permanents, lose control of two, then cast Illustrious Wanderglyph, you won't have the city's blessing.")
        ruling("2023-11-10", "If your tenth permanent enters the battlefield and then a permanent leaves the battlefield immediately afterwards (most likely due to the \"legend rule\" or due to being a creature with 0 toughness), you get the city's blessing before it leaves the battlefield.")
        ruling("2023-11-10", "Ascend on a permanent isn't a triggered ability and doesn't use the stack. Players can respond to a spell that will give you your tenth permanent, but they can't respond to you getting the city's blessing once you control that tenth permanent. This means that if your tenth permanent is a land you play, players can't respond before you get the city's blessing.")
        ruling("2023-11-10", "A permanent is any object on the battlefield, including tokens and lands. Spells and emblems aren't permanents.")
    }
}
