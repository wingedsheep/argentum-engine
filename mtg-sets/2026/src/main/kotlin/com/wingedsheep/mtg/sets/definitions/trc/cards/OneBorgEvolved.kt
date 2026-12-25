package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OneBorgEvolved = card("One, Borg Evolved") {
    manaCost = "{4}{W}{U}{B}"
    colorIdentity = "WUB"
    typeLine = "Legendary Artifact Creature — Borg Artificer"
    power = 3
    toughness = 3
    oracleText = "Artifact creatures you control have flying, double strike, vigilance, menace, lifelink, and ward " +
        "{2}."

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DOUBLE_STRIKE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.VIGILANCE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.MENACE, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    staticAbility {
        ability = GrantWard(WardCost.Mana("{2}"), GroupFilter(GameObjectFilter.ArtifactCreature.youControl()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Lixin Yin"
        flavorText = "The accidental assimilation of 29th-century technology created a unique drone, a collective of one."
        imageUri = "https://cards.scryfall.io/normal/front/8/5/85b7aef6-33fd-45ff-bbe7-1e943e43bb19.jpg?1793021021"
    }
}
