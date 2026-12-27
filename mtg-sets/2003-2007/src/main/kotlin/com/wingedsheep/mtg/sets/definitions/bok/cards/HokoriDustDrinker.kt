package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player

val HokoriDustDrinker = card("Hokori, Dust Drinker") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Spirit"
    power = 2
    toughness = 2
    oracleText = "Lands don't untap during their controllers' untap steps.\n" +
        "At the beginning of each player's upkeep, that player untaps a land they control."

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name, GroupFilter.AllLands)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.UPKEEP)
        effect = Effects.ForEachPlayer(Player.TriggeringPlayer, Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land, player = Player.You)
            val chosen = chooseExactly(1, lands, prompt = "Choose a land to untap", useTargetingUI = true)
            run(Effects.Untap(chosen.asTarget))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a03f5d5-d5c3-4a7d-8d44-e60b498b4ed5.jpg?1783944216"
        ruling("2005-02-01", "If there are two Hokori on the battlefield (for example, if Mirror Gallery is on the battlefield), each player untaps two lands they control at the beginning of their upkeep.")
    }
}
