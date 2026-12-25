package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MaestrosConfluence = card("Maestros Confluence") {
    manaCost = "{3}{U}{B}{R}"
    colorIdentity = "UBR"
    typeLine = "Sorcery"
    oracleText = "Choose three. You may choose the same mode more than once.\n" +
        "• Return target monocolored instant or sorcery card from your graveyard to your hand.\n" +
        "• Target creature gets -3/-3 until end of turn.\n" +
        "• Goad each creature target player controls. (Until your next turn, those creatures attack each " +
        "combat if able and attack a player other than you if able.)"

    spell {
        modal(chooseCount = 3, allowRepeat = true) {
            mode("Return target monocolored instant or sorcery card from your graveyard to your hand") {
                val t = target(TargetFilter(GameObjectFilter.InstantOrSorcery.monocolored().ownedByYou(), zone = Zone.GRAVEYARD))
                effect = Effects.ReturnToHandFromGraveyard(t)
            }
            mode("Target creature gets -3/-3 until end of turn") {
                val t = target(TargetFilter.Creature)
                effect = Effects.ModifyStats(-3, -3, t)
            }
            mode("Goad each creature target player controls") {
                val t = target(Targets.Player)
                effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.targetPlayerControls(t)), Effects.Goad(EffectTarget.IterationEntity))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Leonardo Santanna"
        imageUri = "https://cards.scryfall.io/normal/front/c/8/c823c045-5331-4fe3-ba20-cdfef12c44e9.jpg?1783923348"
    }
}
