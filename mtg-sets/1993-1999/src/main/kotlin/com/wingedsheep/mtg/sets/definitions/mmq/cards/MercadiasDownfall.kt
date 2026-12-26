package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MercadiasDownfall = card("Mercadia's Downfall") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Each attacking creature gets +1/+0 until end of turn for each nonbasic land defending player " +
        "controls."

    spell {
        effect = Effects.Pipeline {
            forEachPlayer(Player.EachDefendingPlayer) {
                val defender = storePlayer()
                val nonbasics = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Land.nonbasic()).count()
                run(
                    Effects.ForEachInGroup(
                        GroupFilter(GameObjectFilter.Creature.attackingDefenderOf(defender.asTarget, includeTeammates = false)),
                        Effects.ModifyStats(nonbasics, DynamicAmounts.fixed(0), EffectTarget.IterationEntity)
                    )
                )
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "205"
        artist = "Pete Venters"
        flavorText = "With an explosion that shook the foundation of the city, the *Weatherlight* burst from the underground hangar."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14507fe6-80a9-4ed4-bf3e-4656f3d377c0.jpg?1783945935"
        ruling("2004-10-04", "The creatures that are attacking is determined when this resolves and is not changed later, even if you have another combat phase.")
    }
}
